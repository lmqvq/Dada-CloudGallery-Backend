package com.mq.picturebackend.service;

import com.mq.picturebackend.constant.InviteConstant;

import java.util.Set;

/**
 * ClassName：InviteRankService
 * Package:com.mq.picturebackend.service
 * Description: 邀请排行榜服务
 * Author：MQQQ
 *
 * @Create:2025/3/30 - 10:10
 * @Version:v1.0
 */
public interface InviteRankService {

    /**
     * Redis ZSET 排行榜 Key
     */
    String INVITE_RANK_KEY = InviteConstant.INVITE_RANK_KEY;

    /**
     * 增加用户邀请分数
     *
     * @param userId 用户ID
     * @param score  增加分数
     */
    void incrementInviteCount(Long userId, int score);

    /**
     * 更新排名（多维度排序：优先按分数，分数相同按上榜时间）
     *
     * @param userId 用户ID
     */
    void updateInviteRank(Long userId);

    /**
     * 获取用户当前邀请排名（从1开始）
     *
     * @param userId 用户ID
     * @return 排名，未上榜返回null
     */
    Long getUserRank(Long userId);

    /**
     * 获取用户邀请分数
     *
     * @param userId 用户ID
     * @return 邀请分数
     */
    Integer getUserInviteCount(Long userId);

    /**
     * 获取 Top N 排行榜
     *
     * @param topN 前N名
     * @return 用户ID集合（按分数降序）
     */
    Set<String> getTopNRank(int topN);

    /**
     * 获取用户周围的排名（前后各N名）
     *
     * @param userId 用户ID
     * @param range  前后范围
     * @return 用户ID集合
     */
    Set<String> getRankAround(Long userId, int range);

    /**
     * 重置用户邀请分数到 Redis
     *
     * @param userId      用户ID
     * @param inviteScore 邀请分数
     */
    void resetUserInviteCount(Long userId, int inviteScore);

    /**
     * 从数据库同步所有用户邀请分数到 Redis
     */
    void syncAllUserInviteCount();
}
