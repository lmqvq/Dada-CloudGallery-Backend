package com.mq.picturebackend.model.dto.picture;

import lombok.Data;

import java.io.Serializable;

/**
 * ClassName：PictureReviewRequest
 * Package:com.mq.picturebackend.model.dto.picture
 * Description: 图片审核请求
 * Author：MQQQ
 *
 * @Create:2025/3/14 - 19:42
 * @Version:v1.0
 */
@Data
public class PictureReviewRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 状态：0-待审核, 1-通过, 2-拒绝
     */
    private Integer reviewStatus;

    /**
     * 审核信息
     */
    private String reviewMessage;


    private static final long serialVersionUID = 1L;
}