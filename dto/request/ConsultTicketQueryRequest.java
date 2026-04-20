package com.law.education.dto.request;

import com.law.education.dto.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ConsultTicketQueryRequest extends BasePageQuery {

    private Long userId;
    private Long handlerId;
    private Long categoryId;
    private Integer status;
    private String keyword;
}
