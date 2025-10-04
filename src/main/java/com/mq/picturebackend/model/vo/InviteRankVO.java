package com.mq.picturebackend.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * ClassName：InviteRankVO
 * Package:com.mq.picturebackend.model.vo
 * Description: 邀请排行榜视图对象
 * Author：MQQQ
 *
 * @Create:2025/3/30 - 11:00
 * @Version:v1.0
 */
@Data
public class InviteRankVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 邀请人数
     */
    private Integer inviteCount;

    /**
     * 排名
     */
    private Long rank;

    /**
     * 邀请码
     */
    private String inviteCode;
}
