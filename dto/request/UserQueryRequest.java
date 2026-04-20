package com.law.education.dto.request;

import com.law.education.dto.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserQueryRequest extends BasePageQuery {

    private String keyword;
    private Integer status;
}
