package com.mq.picturebackend.model.dto.space;

import lombok.Data;

import java.io.Serializable;

/**
 * ClassName：SpaceEditRequest
 * Package:com.mq.picturebackend.model.dto.space
 * Description: 编辑空间请求
 * Author：MQQQ
 *
 * @Create:2025/3/24 - 18:40
 * @Version:v1.0
 */
@Data
public class SpaceEditRequest implements Serializable {

    /**
     * 空间 id
     */
    private Long id;

    /**
     * 空间名称
     */
    private String spaceName;

    private static final long serialVersionUID = 1L;
}
