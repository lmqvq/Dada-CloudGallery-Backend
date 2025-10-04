package com.mq.picturebackend.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mq.picturebackend.model.entity.User;
import com.mq.picturebackend.service.InviteRankService;
import com.mq.picturebackend.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * ClassName：InviteRankServiceImpl
 * Package:com.mq.picturebackend.service.impl
 * Description: 邀请排行榜服务实现
 * Author：MQQQ
 *
 * @Create:2025/3/30 - 10:15
 * @Version:v1.0
 */
@Slf4j
@Service
public class InviteRankServiceImpl implements InviteRankService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private UserService userService;

    @Override
    public void incrementInviteCount(Long userId, int score) {
        if (userId == null || score <= 0) {
            return;
        }
        stringRedisTemplate.opsForZSet().incrementScore(INVITE_RANK_KEY, userId.toString(), score);
    }

    @Override
    public void updateInviteRank(Long userId) {
        if (userId == null) {
            return;
        }

        // 1. 从数据库获取当前用户的积分
        User user = userService.getById(userId);
        if (user == null || user.getInviteCount() == null) {
            return;
        }

        // 2. 检查 Redis 中是否已存在该用户的分数
        Double existingScore = stringRedisTemplate.opsForZSet().score(INVITE_RANK_KEY, userId.toString());
        // 3. 如果用户已经在排行榜中，保留原有的时间戳部分（小数部分），只更新分数（整数部分）
        double timePartScore;
        if (existingScore != null) {
            // 提取原有的时间戳小数部分
            timePartScore = existingScore - existingScore.intValue();
        } else {
            // 新用户首次上榜，使用当前时间戳
            long currentTimeStamp = System.currentTimeMillis();
            // 时间戳越小（上榜越早），小数部分越大，排名越靠前
            timePartScore = 1 - (double) currentTimeStamp / 10000000000000L;
        }
        // 4. 计算最终分数：整数部分是邀请分数，小数部分是上榜时间
        // 例如：500.9999999 表示 500 分，上榜时间很早
        //      500.9999998 表示 500 分，上榜时间稍晚
        double finalScore = user.getInviteCount() + timePartScore;
        // 5. 更新到 Redis
        stringRedisTemplate.opsForZSet().add(INVITE_RANK_KEY, userId.toString(), finalScore);
    }

    @Override
    public Long getUserRank(Long userId) {
        if (userId == null) {
            return null;
        }
        // reverseRank 返回的排名是从0开始的，需要+1
        Long rank = stringRedisTemplate.opsForZSet().reverseRank(INVITE_RANK_KEY, userId.toString());
        return rank == null ? null : rank + 1;
    }

    @Override
    public Integer getUserInviteCount(Long userId) {
        if (userId == null) {
            return 0;
        }
        Double score = stringRedisTemplate.opsForZSet().score(INVITE_RANK_KEY, userId.toString());
        return score == null ? 0 : score.intValue();
    }

    @Override
    public Set<String> getTopNRank(int topN) {
        if (topN <= 0) {
            topN = 100;
        }
        // reverseRange 降序获取，索引从0开始
        return stringRedisTemplate.opsForZSet().reverseRange(INVITE_RANK_KEY, 0, topN - 1);
    }

    @Override
    public Set<String> getRankAround(Long userId, int range) {
        if (userId == null) {
            return null;
        }
        // 获取用户排名
        Long rank = stringRedisTemplate.opsForZSet().reverseRank(INVITE_RANK_KEY, userId.toString());
        if (rank == null) {
            return null;
        }
        // 计算范围
        long start = Math.max(0, rank - range);
        long end = rank + range;
        return stringRedisTemplate.opsForZSet().reverseRange(INVITE_RANK_KEY, start, end);
    }

    @Override
    public void resetUserInviteCount(Long userId, int inviteScore) {
        if (userId == null) {
            return;
        }
        if (inviteScore <= 0) {
            // 移除排行榜
            stringRedisTemplate.opsForZSet().remove(INVITE_RANK_KEY, userId.toString());
        } else {
            // 设置分数
            stringRedisTemplate.opsForZSet().add(INVITE_RANK_KEY, userId.toString(), inviteScore);
        }
    }

    @Override
    public void syncAllUserInviteCount() {
        log.info("开始同步用户邀请分数到 Redis");
        try {
            // 查询所有有邀请分数的用户
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.isNotNull("inviteCount");
            queryWrapper.gt("inviteCount", 0);
            queryWrapper.select("id", "inviteCount");
            List<User> userList = userService.list(queryWrapper);
            if (CollUtil.isEmpty(userList)) {
                log.info("没有需要同步的用户数据");
                return;
            }
            // 批量写入 Redis（使用多维度排序）
            ZSetOperations<String, String> zSetOps = stringRedisTemplate.opsForZSet();
            for (User user : userList) {
                if (user.getInviteCount() != null && user.getInviteCount() > 0) {
                    // 检查 Redis 中是否已存在该用户的分数
                    Double existingScore = zSetOps.score(INVITE_RANK_KEY, user.getId().toString());
                    double timePartScore;
                    if (existingScore != null) {
                        // 保留原有的时间戳小数部分
                        timePartScore = existingScore - existingScore.intValue();
                    } else {
                        // 新用户，使用当前时间戳（注意：同步时所有新用户会有相同时间戳）
                        long currentTimeStamp = System.currentTimeMillis();
                        timePartScore = 1 - (double) currentTimeStamp / 10000000000000L;
                    }
                    double finalScore = user.getInviteCount() + timePartScore;
                    zSetOps.add(INVITE_RANK_KEY, user.getId().toString(), finalScore);
                }
            }
            log.info("同步完成，共同步 {} 条用户邀请分数数据", userList.size());
        } catch (Exception e) {
            log.error("同步用户邀请分数失败", e);
        }
    }
}
