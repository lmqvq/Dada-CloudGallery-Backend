package com.mq.picturebackend.model.dto.space;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * ClassName：SpaceLevel
 * Package:com.mq.picturebackend.model.dto.space
 * Description: 空间级别
 * Author：MQQQ
 *
 * @Create:2025/4/13 - 1:58
 * @Version:v1.0
 */
@Data
@AllArgsConstructor
public class SpaceLevel {

    /**
     * 值
     */
    private int value;

    /**
     * 中文
     */
    private String text;

    /**
     * 最大数量
     */
    private long maxCount;

    /**
     * 最大容量
     */
    private long maxSize;
}
