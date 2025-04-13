package com.mq.picturebackend.model.dto.space;

import com.mq.picturebackend.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * ClassName：SpaceQueryRequest
 * Package:com.mq.picturebackend.model.dto.space
 * Description: 查询空间请求
 * Author：MQQQ
 *
 * @Create:2025/3/24 - 18:41
 * @Version:v1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SpaceQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 用户 id
     */
    private Long userId;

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