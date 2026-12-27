package com.resgistros.medicos.shared.pagination;

import lombok.Data;

@Data 
public class PaginationRequest {

    private Integer pageNumber;

    private Integer pageSize;

    private String orderBy;

    private Boolean orderAsc;

    private String search;

}
