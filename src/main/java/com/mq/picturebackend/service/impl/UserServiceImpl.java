package com.mq.picturebackend.service.impl;

import static com.mq.picturebackend.constant.UserConstant.USER_LOGIN_STATE;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mq.picturebackend.exception.BusinessException;
import com.mq.picturebackend.exception.ThrowUtils;
import com.mq.picturebackend.manager.upload.FilePictureUpload;
import com.mq.picturebackend.model.dto.file.UploadPictureResult;
import com.mq.picturebackend.service.InviteRankService;
import com.mq.picturebackend.service.UserService;
import com.mq.picturebackend.common.ErrorCode;
import com.mq.picturebackend.constant.CommonConstant;
import com.mq.picturebackend.constant.InviteConstant;
import com.mq.picturebackend.mapper.UserMapper;
import com.mq.picturebackend.model.dto.user.UserQueryRequest;
import com.mq.picturebackend.model.entity.User;
import com.mq.picturebackend.model.enums.UserRoleEnum;
import com.mq.picturebackend.model.vo.LoginUserVO;
import com.mq.picturebackend.model.vo.UserVO;
import com.mq.picturebackend.utils.InviteCodeUtils;
import com.mq.picturebackend.utils.SqlUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户服务实现
 *
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Resource
    private FilePictureUpload filePictureUpload;

    @Resource
    @Lazy
    private InviteRankService inviteRankService;

    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword) {
        return userRegister(userAccount, userPassword, checkPassword, null);
    }
    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword, String inviteCode) {
        // 1. 校验
        if (StringUtils.isAnyBlank(userAccount, userPassword, checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userAccount.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户账号过短");
        }
        if (userPassword.length() < 8 || checkPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户密码过短");
        }
        if (!userPassword.equals(checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "两次输入的密码不一致");
        }

        // 2. 校验邀请码（如果填写了）
        User inviter = null;
        if (StringUtils.isNotBlank(inviteCode)) {
            // 校验邀请码格式
            if (!InviteCodeUtils.isValidInviteCode(inviteCode)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "邀请码格式不正确");
            }
            // 查询邀请人
            QueryWrapper<User> inviterQueryWrapper = new QueryWrapper<>();
            inviterQueryWrapper.eq("inviteCode", inviteCode);
            inviter = this.baseMapper.selectOne(inviterQueryWrapper);
            if (inviter == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "邀请码不存在");
            }
        }

        synchronized (userAccount.intern()) {
            // 3. 账户不能重复
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("userAccount", userAccount);
            long count = this.baseMapper.selectCount(queryWrapper);
            if (count > 0) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号重复");
            }
            // 4. 加密
            String encryptPassword = getEncryptPassword(userPassword);
            // 5. 插入数据
            User user = new User();
            user.setUserAccount(userAccount);
            user.setUserPassword(encryptPassword);
            int[] numbers = NumberUtil.generateRandomNumber(1, 1000, 1);
            user.setUserName(StrUtil.format("user_{}", numbers[0]));
            user.setUserProfile("这位朋友幽默风趣");
            user.setUserAvatar("https://s2.loli.net/2025/03/30/lomyT1DdqspgBxN.jpg");
            user.setUserRole(UserRoleEnum.USER.getValue());
            // 初始化邀请人数为0
            user.setInviteCount(0);
            // 6. 设置邀请关系
            if (inviter != null) {
                user.setInviterId(inviter.getId());
            }
            boolean saveResult = this.save(user);
            if (!saveResult) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "注册失败，数据库错误");
            }
            // 7. 生成唯一邀请码（基于用户ID生成，确保唯一）
            String userInviteCode = InviteCodeUtils.generateInviteCodeByUserId(user.getId());
            // 检查邀请码是否已存在，如果存在则生成随机邀请码
            int retryCount = 0;
            while (retryCount < 10) {
                QueryWrapper<User> checkCodeWrapper = new QueryWrapper<>();
                checkCodeWrapper.eq("inviteCode", userInviteCode);
                long codeCount = this.baseMapper.selectCount(checkCodeWrapper);
                if (codeCount == 0) {
                    break;
                }
                // 如果邀请码已存在，生成新的随机邀请码
                userInviteCode = InviteCodeUtils.generateInviteCode();
                retryCount++;
            }
            user.setInviteCode(userInviteCode);
            this.updateById(user);
            // 8. 如果有邀请人，更新邀请人的邀请分数
            if (inviter != null) {
                // 更新数据库（每邀请一人获得固定分数）
                boolean updateResult = this.lambdaUpdate()
                        .eq(User::getId, inviter.getId())
                        .setSql("inviteCount = inviteCount + " + InviteConstant.INVITE_SCORE_PER_USER)
                        .update();
                if (updateResult) {
                    // 更新 Redis 排行榜
                    inviteRankService.incrementInviteCount(inviter.getId(), InviteConstant.INVITE_SCORE_PER_USER);
                }
            }
            return user.getId();
        }
    }

    @Override
    public LoginUserVO userLogin(String userAccount, String userPassword, HttpServletRequest request) {
        // 1. 校验
        if (StringUtils.isAnyBlank(userAccount, userPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userAccount.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号错误");
        }
        if (userPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码错误");
        }
        // 2. 加密
        String encryptPassword = getEncryptPassword(userPassword);
        // 查询用户是否存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount", userAccount);
        queryWrapper.eq("userPassword", encryptPassword);
        User user = this.baseMapper.selectOne(queryWrapper);
        // 用户不存在
        if (user == null) {
            log.info("user login failed, userAccount cannot match userPassword");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户不存在或密码错误");
        }
        // 3. 记录用户的登录态
        request.getSession().setAttribute(USER_LOGIN_STATE, user);
        return this.getLoginUserVO(user);
    }

    @Override
    public LoginUserVO userLoginByMpOpen(WxOAuth2UserInfo wxOAuth2UserInfo, HttpServletRequest request) {
        String unionId = wxOAuth2UserInfo.getUnionId();
        String mpOpenId = wxOAuth2UserInfo.getOpenid();
        // 单机锁
        synchronized (unionId.intern()) {
            // 查询用户是否已存在
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("unionId", unionId);
            User user = this.getOne(queryWrapper);
            // 被封号，禁止登录
            if (user != null && UserRoleEnum.BAN.getValue().equals(user.getUserRole())) {
                throw new BusinessException(ErrorCode.FORBIDDEN_ERROR, "该用户已被封，禁止登录");
            }
            // 用户不存在则创建
            if (user == null) {
                user = new User();
                user.setUnionId(unionId);
                user.setMpOpenId(mpOpenId);
                user.setUserAvatar(wxOAuth2UserInfo.getHeadImgUrl());
                user.setUserName(wxOAuth2UserInfo.getNickname());
                boolean result = this.save(user);
                if (!result) {
                    throw new BusinessException(ErrorCode.SYSTEM_ERROR, "登录失败");
                }
            }
            // 记录用户的登录态
            request.getSession().setAttribute(USER_LOGIN_STATE, user);
            return getLoginUserVO(user);
        }
    }

    /**
     * 获取当前登录用户
     *
     * @param request
     * @return
     */
    @Override
    public User getLoginUser(HttpServletRequest request) {
        // 先判断是否已登录
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User currentUser = (User) userObj;
        if (currentUser == null || currentUser.getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        // 从数据库查询（追求性能的话可以注释，直接走缓存）
        long userId = currentUser.getId();
        currentUser = this.getById(userId);
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        return currentUser;
    }

    /**
     * 获取当前登录用户（允许未登录）
     *
     * @param request
     * @return
     */
    @Override
    public User getLoginUserPermitNull(HttpServletRequest request) {
        // 先判断是否已登录
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User currentUser = (User) userObj;
        if (currentUser == null || currentUser.getId() == null) {
            return null;
        }
        // 从数据库查询（追求性能的话可以注释，直接走缓存）
        long userId = currentUser.getId();
        return this.getById(userId);
    }

    /**
     * 是否为管理员
     *
     * @param request
     * @return
     */
    @Override
    public boolean isAdmin(HttpServletRequest request) {
        // 仅管理员可查询
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User user = (User) userObj;
        return isAdmin(user);
    }

    @Override
    public boolean isAdmin(User user) {
        return user != null && UserRoleEnum.ADMIN.getValue().equals(user.getUserRole());
    }

    /**
     * 用户注销
     *
     * @param request
     */
    @Override
    public boolean userLogout(HttpServletRequest request) {
        if (request.getSession().getAttribute(USER_LOGIN_STATE) == null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "未登录");
        }
        // 移除登录态
        request.getSession().removeAttribute(USER_LOGIN_STATE);
        return true;
    }

    @Override
    public LoginUserVO getLoginUserVO(User user) {
        if (user == null) {
            return null;
        }
        LoginUserVO loginUserVO = new LoginUserVO();
        BeanUtils.copyProperties(user, loginUserVO);
        return loginUserVO;
    }

    @Override
    public UserVO getUserVO(User user) {
        if (user == null) {
            return null;
        }
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    public List<UserVO> getUserVO(List<User> userList) {
        if (CollUtil.isEmpty(userList)) {
            return new ArrayList<>();
        }
        return userList.stream().map(this::getUserVO).collect(Collectors.toList());
    }

    @Override
    public QueryWrapper<User> getQueryWrapper(UserQueryRequest userQueryRequest) {
        if (userQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        Long id = userQueryRequest.getId();
        String userAccount = userQueryRequest.getUserAccount();
        String unionId = userQueryRequest.getUnionId();
        String mpOpenId = userQueryRequest.getMpOpenId();
        String userName = userQueryRequest.getUserName();
        String userProfile = userQueryRequest.getUserProfile();
        String userRole = userQueryRequest.getUserRole();
        String sortField = userQueryRequest.getSortField();
        String sortOrder = userQueryRequest.getSortOrder();
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(id != null, "id", id);
        queryWrapper.eq(StringUtils.isNotBlank(unionId), "unionId", unionId);
        queryWrapper.eq(StringUtils.isNotBlank(mpOpenId), "mpOpenId", mpOpenId);
        queryWrapper.eq(StringUtils.isNotBlank(userRole), "userRole", userRole);
        queryWrapper.like(StringUtils.isNotBlank(userAccount), "userAccount", userAccount);
        queryWrapper.like(StringUtils.isNotBlank(userProfile), "userProfile", userProfile);
        queryWrapper.like(StringUtils.isNotBlank(userName), "userName", userName);
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        return queryWrapper;
    }

    @Override
    public String getEncryptPassword(String userPassword) {
        // 盐值，混淆密码
        final String SALT = "lmq";
        return DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
    }

    /**
     * 上传头像
     *
     * @param avatarFile 头像文件
     * @param request    HttpServletRequest
     * @param loginUser  登录的用户
     * @return 头像地址
     */
    @Override
    public String uploadAvatar(MultipartFile avatarFile, HttpServletRequest request, User loginUser) {
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NO_AUTH_ERROR);
        // 上传头像, 头像统一管理
        String uploadPathPrefix = String.format("avatar/%s", loginUser.getId());
        FilePictureUpload filePictureUpload1 = filePictureUpload;
        UploadPictureResult uploadPictureResult = filePictureUpload1.uploadPicture(avatarFile, uploadPathPrefix);
        String originUrl = uploadPictureResult.getUrl();
        if (StrUtil.isBlank(originUrl)) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "上传头像失败");
        }
        // 更新用户头像
        User user = new User();
        user.setId(loginUser.getId());
        user.setUserAvatar(originUrl);
        boolean updated = this.updateById(user);
        if (!updated) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "更新用户头像失败");
        }
        return originUrl;
    }
}
