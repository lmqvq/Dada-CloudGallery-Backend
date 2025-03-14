package com.mq.picturebackend.model.vo;

import lombok.Data;

import java.util.List;

/**
 * ClassName：PictureTagCategory
 * Package:com.mq.picturebackend.model.vo
 * Description: 图片标签列表视图
 * Author：MQQQ
 *
 * @Create:2025/3/13 - 23:29
 * @Version:v1.0
 */
@Data
public class PictureTagCategory {

    /**
     * 标签列表
     */
    private List<String> tagList;

    /**
     * 分类列表
     */
    private List<String> categoryList;
}
