package com.law.education.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConsultReplyRequest {

    @NotNull(message = "工单ID不能为空")
    private Long ticketId;
    @NotNull(message = "发送人类型不能为空")
    private Integer senderType;
    @NotNull(message = "发送人不能为空")
    private Long senderId;
    @NotBlank(message = "内容不能为空")
    private String content;
}

