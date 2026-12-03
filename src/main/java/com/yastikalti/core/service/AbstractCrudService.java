package com.yastikalti.core.service;

import com.yastikalti.core.dto.PagedRequest;
import com.yastikalti.core.dto.PagedResponse;
import com.yastikalti.core.exception.ResourceNotFoundException;
import com.yastikalti.core.mapper.BaseMapper;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public abstract class AbstractCrudService<E, ID, D, CreateReq, UpdateReq>
        implements CrudService<ID, D, CreateReq, UpdateReq> {

    protected final JpaRepository<E, ID> repository;
    protected final BaseMapper<E, D> mapper;

    protected AbstractCrudService(JpaRepository<E, ID> repository, BaseMapper<E, D> mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    protected abstract String resourceName();

    protected abstract E toEntityFromCreate(CreateReq request);

    protected abstract void applyUpdate(UpdateReq request, E entity);

    @Override
    public D findById(ID id) {
        E entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(resourceName(), id));
        return mapper.toDto(entity);
    }

    @Override
    public List<D> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Override
    public PagedResponse<D> findPaged(PagedRequest request) {
        return PagedResponse.from(
                repository.findAll(request.toPageable()).map(mapper::toDto)
        );
    }

    @Override
    @Transactional
    public D create(CreateReq request) {
        E saved = repository.save(toEntityFromCreate(request));
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public D update(ID id, UpdateReq request) {
        E entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(resourceName(), id));
        applyUpdate(request, entity);
        E saved = repository.save(entity);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deleteById(ID id) {
        E entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(resourceName(), id));
        repository.delete(entity);
    }
}