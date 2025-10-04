package com.mq.picturebackend.model.dto.user;

import lombok.Data;

import java.io.Serializable;

/**
 * ClassName：UserInviteInfoDTO
 * Package:com.mq.picturebackend.model.dto.user
 * Description: 用户邀请信息DTO
 * Author：MQQQ
 *
 * @Create:2025/3/30 - 11:05
 * @Version:v1.0
 */
@Data
public class UserInviteInfoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 我的邀请码
     */
    private String myInviteCode;

    /**
     * 我的邀请人数
     */
    private Integer myInviteCount;

    /**
     * 我的排名
     */
    private Long myRank;

    /**
     * 邀请人信息
     */
    private InviterInfo inviterInfo;

    /**
     * 邀请人信息内部类
     */
    @Data
    public static class InviterInfo implements Serializable {
        /**
         * 邀请人ID
         */
        private Long userId;

        /**
         * 邀请人昵称
         */
        private String userName;

        /**
         * 邀请人头像
         */
        private String userAvatar;
    }
}
