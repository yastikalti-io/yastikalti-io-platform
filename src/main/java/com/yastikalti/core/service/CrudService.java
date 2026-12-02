package com.yastikalti.core.service;

import com.yastikalti.core.dto.PagedRequest;
import com.yastikalti.core.dto.PagedResponse;
import java.util.List;

public interface CrudService<ID, D, CreateReq, UpdateReq> {

    D findById(ID id);

    List<D> findAll();

    PagedResponse<D> findPaged(PagedRequest request);

    D create(CreateReq request);

    D update(ID id, UpdateReq request);

    void deleteById(ID id);
}