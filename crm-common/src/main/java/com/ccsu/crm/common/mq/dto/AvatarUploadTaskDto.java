/**
 * @author hellowolrd  2026/06/25 14:30
 * @description: 头像上传任务消息DTO
 */
package com.ccsu.crm.common.mq.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvatarUploadTaskDto implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 临时文件路径
     */
    private String tempFilePath;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 内容类型
     */
    private String contentType;
}
