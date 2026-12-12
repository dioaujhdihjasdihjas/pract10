package com.example.flowershop.repository;

import com.example.flowershop.model.Identifiable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseRepository<T extends Identifiable> extends JpaRepository<T, Long> {}
