package com.law.education.dto.request;

import com.law.education.dto.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CategoryQueryRequest extends BasePageQuery {

    private String keyword;
    private Integer type;
    private Integer enabled;
    private Long parentId;
}
