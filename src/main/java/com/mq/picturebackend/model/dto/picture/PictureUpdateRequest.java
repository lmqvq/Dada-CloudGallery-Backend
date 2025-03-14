package com.mq.picturebackend.model.dto.picture;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * ClassName：PictureUpdateRequest
 * Package:com.mq.picturebackend.model.dto.picture
 * Description: 图片更新请求（管理员）
 * Author：MQQQ
 *
 * @Create:2025/3/12 - 23:20
 * @Version:v1.0
 */
@Data
public class PictureUpdateRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 图片名称
     */
    private String name;

    /**
     * 简介
     */
    private String introduction;

    /**
     * 分类
     */
    private String category;

    /**
     * 标签
     */
    private List<String> tags;

    private static final long serialVersionUID = 1L;
}
