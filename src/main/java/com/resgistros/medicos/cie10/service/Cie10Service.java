package com.resgistros.medicos.cie10.service;

import com.resgistros.medicos.cie10.dto.Cie10Response;
import com.resgistros.medicos.shared.pagination.PaginationResult;

public interface Cie10Service {

    PaginationResult<Cie10Response> buscar(String search, Integer pageNumber, Integer pageSize);

}
