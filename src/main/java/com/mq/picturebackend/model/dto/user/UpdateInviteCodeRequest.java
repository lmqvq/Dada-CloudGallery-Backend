package com.mq.picturebackend.model.dto.user;

import lombok.Data;

import java.io.Serializable;

/**
 * ClassName：UpdateInviteCodeRequest
 * Package:com.mq.picturebackend.model.dto.user
 * Description: 更新邀请码请求
 * Author：MQQQ
 *
 * @Create:2025/3/30 - 11:10
 * @Version:v1.0
 */
@Data
public class UpdateInviteCodeRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 新的邀请码
     */
    private String newInviteCode;
}
