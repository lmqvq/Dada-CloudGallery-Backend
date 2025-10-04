package com.mq.picturebackend.constant;

/**
 * ClassName：InviteConstant
 * Package:com.mq.picturebackend.constant
 * Description: 邀请系统常量
 * Author：MQQQ
 *
 * @Create:2025/3/30 - 20:15
 * @Version:v1.0
 */
public interface InviteConstant {

    /**
     * 邀请一人获得的分数
     */
    int INVITE_SCORE_PER_USER = 100;

    /**
     * 邀请码长度
     */
    int INVITE_CODE_LENGTH = 6;

    /**
     * Redis 排行榜 Key
     */
    String INVITE_RANK_KEY = "inviteRank";
}
