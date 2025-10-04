package com.mq.picturebackend.controller;

import cn.hutool.core.collection.CollUtil;
import com.mq.picturebackend.common.BaseResponse;
import com.mq.picturebackend.common.ErrorCode;
import com.mq.picturebackend.common.ResultUtils;
import com.mq.picturebackend.exception.BusinessException;
import com.mq.picturebackend.exception.ThrowUtils;
import com.mq.picturebackend.model.dto.user.UpdateInviteCodeRequest;
import com.mq.picturebackend.model.dto.user.UserInviteInfoDTO;
import com.mq.picturebackend.model.entity.User;
import com.mq.picturebackend.model.vo.InviteRankVO;
import com.mq.picturebackend.service.InviteRankService;
import com.mq.picturebackend.service.UserService;
import com.mq.picturebackend.utils.InviteCodeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * ClassName：InviteController
 * Package:com.mq.picturebackend.controller
 * Description: 邀请排行榜接口
 * Author：MQQQ
 *
 * @Create:2025/3/30 - 11:15
 * @Version:v1.0
 */
@Slf4j
@RestController
@RequestMapping("/invite")
public class InviteController {

    @Resource
    private UserService userService;

    @Resource
    private InviteRankService inviteRankService;

    /**
     * 获取 Top N 邀请排行榜
     *
     * @param topN 前N名，默认100
     * @return 排行榜列表
     */
    @GetMapping("/rank/top")
    public BaseResponse<List<InviteRankVO>> getTopInviteRank(
            @RequestParam(value = "topN", defaultValue = "100") int topN) {
        // 限制最大查询数量
        if (topN > 100) {
            topN = 100;
        }
        if (topN <= 0) {
            topN = 10;
        }
        // 从 Redis 获取 Top N 用户ID
        Set<String> topUserIds = inviteRankService.getTopNRank(topN);
        if (CollUtil.isEmpty(topUserIds)) {
            return ResultUtils.success(new ArrayList<>());
        }
        // 查询用户信息
        List<Long> userIdList = topUserIds.stream()
                .map(Long::valueOf)
                .collect(Collectors.toList());
        List<User> userList = userService.listByIds(userIdList);
        // 构建排行榜 VO
        Map<Long, User> userMap = userList.stream()
                .collect(Collectors.toMap(User::getId, user -> user));
        List<InviteRankVO> rankList = new ArrayList<>();
        long rank = 1;
        for (String userIdStr : topUserIds) {
            Long userId = Long.valueOf(userIdStr);
            User user = userMap.get(userId);
            if (user == null) {
                continue;
            }
            InviteRankVO rankVO = new InviteRankVO();
            rankVO.setUserId(userId);
            rankVO.setUserName(user.getUserName());
            rankVO.setUserAvatar(user.getUserAvatar());
            rankVO.setInviteCode(user.getInviteCode());
            // 从 Redis 获取最新的邀请人数
            rankVO.setInviteCount(inviteRankService.getUserInviteCount(userId));
            rankVO.setRank(rank++);
            rankList.add(rankVO);
        }
        return ResultUtils.success(rankList);
    }

    /**
     * 获取用户周围的排名
     *
     * @param range   前后范围，默认5
     * @param request HttpServletRequest
     * @return 排行榜列表
     */
    @GetMapping("/rank/around")
    public BaseResponse<List<InviteRankVO>> getRankAround(
            @RequestParam(value = "range", defaultValue = "5") int range,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        // 限制范围
        if (range > 50) {
            range = 50;
        }
        if (range <= 0) {
            range = 5;
        }
        // 从 Redis 获取周围用户ID
        Set<String> aroundUserIds = inviteRankService.getRankAround(loginUser.getId(), range);
        if (CollUtil.isEmpty(aroundUserIds)) {
            return ResultUtils.success(new ArrayList<>());
        }
        // 查询用户信息
        List<Long> userIdList = aroundUserIds.stream()
                .map(Long::valueOf)
                .collect(Collectors.toList());
        List<User> userList = userService.listByIds(userIdList);
        // 构建排行榜 VO
        Map<Long, User> userMap = userList.stream()
                .collect(Collectors.toMap(User::getId, user -> user));
        List<InviteRankVO> rankList = new ArrayList<>();
        for (String userIdStr : aroundUserIds) {
            Long userId = Long.valueOf(userIdStr);
            User user = userMap.get(userId);
            if (user == null) {
                continue;
            }
            InviteRankVO rankVO = new InviteRankVO();
            rankVO.setUserId(userId);
            rankVO.setUserName(user.getUserName());
            rankVO.setUserAvatar(user.getUserAvatar());
            rankVO.setInviteCode(user.getInviteCode());
            rankVO.setInviteCount(inviteRankService.getUserInviteCount(userId));
            rankVO.setRank(inviteRankService.getUserRank(userId));
            rankList.add(rankVO);
        }
        // 按排名排序
        rankList.sort((a, b) -> {
            if (a.getRank() == null) return 1;
            if (b.getRank() == null) return -1;
            return a.getRank().compareTo(b.getRank());
        });
        return ResultUtils.success(rankList);
    }

    /**
     * 获取我的邀请信息
     *
     * @param request HttpServletRequest
     * @return 邀请信息
     */
    @GetMapping("/my/info")
    public BaseResponse<UserInviteInfoDTO> getMyInviteInfo(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        UserInviteInfoDTO inviteInfo = new UserInviteInfoDTO();
        inviteInfo.setMyInviteCode(loginUser.getInviteCode());
        inviteInfo.setMyInviteCount(inviteRankService.getUserInviteCount(loginUser.getId()));
        inviteInfo.setMyRank(inviteRankService.getUserRank(loginUser.getId()));
        // 查询邀请人信息
        if (loginUser.getInviterId() != null) {
            User inviter = userService.getById(loginUser.getInviterId());
            if (inviter != null) {
                UserInviteInfoDTO.InviterInfo inviterInfo = new UserInviteInfoDTO.InviterInfo();
                inviterInfo.setUserId(inviter.getId());
                inviterInfo.setUserName(inviter.getUserName());
                inviterInfo.setUserAvatar(inviter.getUserAvatar());
                inviteInfo.setInviterInfo(inviterInfo);
            }
        }
        return ResultUtils.success(inviteInfo);
    }

    /**
     * 更新我的邀请码（自定义邀请码）
     *
     * @param updateRequest 更新请求
     * @param request       HttpServletRequest
     * @return 是否成功
     */
    @PostMapping("/my/code/update")
    public BaseResponse<Boolean> updateMyInviteCode(
            @RequestBody UpdateInviteCodeRequest updateRequest,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        String newInviteCode = updateRequest.getNewInviteCode();
        // 校验邀请码
        if (StringUtils.isBlank(newInviteCode)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "邀请码不能为空");
        }
        if (!InviteCodeUtils.isValidInviteCode(newInviteCode)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "邀请码格式不正确（6位大写字母或数字）");
        }
        // 检查邀请码是否已被使用
        long count = userService.lambdaQuery()
                .eq(User::getInviteCode, newInviteCode)
                .ne(User::getId, loginUser.getId())
                .count();
        if (count > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "邀请码已被使用");
        }
        // 更新邀请码
        boolean result = userService.lambdaUpdate()
                .eq(User::getId, loginUser.getId())
                .set(User::getInviteCode, newInviteCode)
                .update();
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR, "更新邀请码失败");
        return ResultUtils.success(true);
    }

    /**
     * 同步所有用户邀请数据到 Redis（仅管理员）
     *
     * @param request HttpServletRequest
     * @return 是否成功
     */
    @PostMapping("/rank/sync")
    public BaseResponse<Boolean> syncInviteRank(HttpServletRequest request) {
        // 校验管理员权限
        if (!userService.isAdmin(request)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        inviteRankService.syncAllUserInviteCount();
        return ResultUtils.success(true);
    }
}
