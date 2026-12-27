package com.resgistros.medicos.shared.pagination;

import java.util.List;

import lombok.Data;

@Data
public class PaginationResult<T> {

    private int pageNumber;

    private int pageSize;

    private long totalNumberOfRecords;

    private int totalNumberOfPages;

    private List<T> data;

}
