package com.resgistros.medicos.cie10.service;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.resgistros.medicos.cie10.dto.Cie10Response;
import com.resgistros.medicos.cie10.model.Cie10;
import com.resgistros.medicos.cie10.repositories.BusquedaCie10;
import com.resgistros.medicos.cie10.repositories.Cie10Repositorie;
import com.resgistros.medicos.shared.pagination.PaginationResult;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class Cie10ServiceImp implements Cie10Service {

    private static final int MAX_PAGE_SIZE = 100;

    private final Cie10Repositorie cie10Repositorie;
    private final ModelMapper modelMapper;

    @Override
    public PaginationResult<Cie10Response> buscar(String search, Integer pageNumber, Integer pageSize) {

        int numero = pageNumber == null || pageNumber < 1 ? 1 : pageNumber;
        int size = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(numero - 1, size, Sort.by("clave"));

        Page<Cie10> page = search == null || search.isBlank()
                ? cie10Repositorie.findAll(pageable)
                : cie10Repositorie.findAll(BusquedaCie10.contiene(search), pageable);

        PaginationResult<Cie10Response> response = new PaginationResult<>();
        response.setPageNumber(numero);
        response.setPageSize(size);
        response.setTotalNumberOfRecords(page.getTotalElements());
        response.setTotalNumberOfPages(page.getTotalPages());
        response.setData(page.getContent().stream().map(c -> modelMapper.map(c, Cie10Response.class)).toList());
        return response;
    }

}
