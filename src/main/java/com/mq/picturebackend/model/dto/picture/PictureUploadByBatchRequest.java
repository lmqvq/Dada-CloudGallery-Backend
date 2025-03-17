package com.mq.picturebackend.model.dto.picture;

import lombok.Data;

/**
 * ClassName：PictureUploadByBatchRequest
 * Package:com.mq.picturebackend.model.dto.picture
 * Description: 批量导入图片请求
 * Author：MQQQ
 *
 * @Create:2025/3/17 - 19:08
 * @Version:v1.0
 */
@Data
public class PictureUploadByBatchRequest {

    /**
     * 搜索词
     */
    private String searchText;

    /**
     * 抓取数量
     */
    private Integer count = 10;

    /**
     * 名称前缀
     */
    private String namePrefix;

}
