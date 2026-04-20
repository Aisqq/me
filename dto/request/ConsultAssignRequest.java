package com.law.education.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConsultAssignRequest {

    @NotNull(message = "工单ID不能为空")
    private Long ticketId;
    @NotNull(message = "处理人不能为空")
    private Long handlerId;
}

