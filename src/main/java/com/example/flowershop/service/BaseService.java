package com.example.flowershop.service;

import com.example.flowershop.exception.ResourceNotFoundException;
import com.example.flowershop.model.Identifiable;
import com.example.flowershop.repository.BaseRepository;
import java.util.List;

public abstract class BaseService<T extends Identifiable> {
    protected final BaseRepository<T> repository;
    protected BaseService(BaseRepository<T> repository){this.repository=repository;}
    public List<T> findAll(){return repository.findAll();}
    public T findById(Long id){return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Запись с ID "+id+" не найдена"));}
    public T save(T entity){return repository.save(entity);}
    public void delete(Long id){repository.delete(findById(id));}
}
