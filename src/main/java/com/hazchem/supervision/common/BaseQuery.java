package com.hazchem.supervision.common;

import lombok.Data;

import java.io.Serializable;

@Data
public class BaseQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long pageNum = 1L;

    private Long pageSize = 10L;

    private String orderByColumn;

    private String isAsc = "desc";
}
