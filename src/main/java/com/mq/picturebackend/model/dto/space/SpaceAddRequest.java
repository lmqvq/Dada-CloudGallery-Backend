package com.mq.picturebackend.model.dto.space;

import lombok.Data;

import java.io.Serializable;

/**
 * ClassName：SpaceAddRequest
 * Package:com.mq.picturebackend.model.dto.space
 * Description: 创建空间请求
 * Author：MQQQ
 *
 * @Create:2025/3/24 - 18:39
 * @Version:v1.0
 */
@Data
public class SpaceAddRequest implements Serializable {

    /**
     * 空间名称
     */
    private String spaceName;

    /**
     * 空间级别：0-普通版 1-专业版 2-旗舰版
     */
    private Integer spaceLevel;

    private static final long serialVersionUID = 1L;
}
