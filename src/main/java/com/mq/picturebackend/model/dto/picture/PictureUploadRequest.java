package com.mq.picturebackend.model.dto.picture;

import lombok.Data;

import java.io.Serializable;

/**
 * ClassName：PictureUploadRequest
 * Package:com.mq.picturebackend.model.dto.picture
 * Description: 图片上传请求参数
 * Author：MQQQ
 *
 * @Create:2025/3/12 - 19:45
 * @Version:v1.0
 */
@Data
public class PictureUploadRequest implements Serializable {

    /**
     * 图片 id（用于修改）
     */
    private Long id;

    /**
     * 文件地址
     */
    private String fileUrl;

    /**
     * 图片名称
     */
    private String picName;

    /**
     * 空间 id
     */
    private Long spaceId;

    private static final long serialVersionUID = 1L;
}
