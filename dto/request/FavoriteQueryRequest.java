package com.law.education.dto.request;

import com.law.education.dto.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class FavoriteQueryRequest extends BasePageQuery {

    private Long userId;
    private Integer targetType;
}
