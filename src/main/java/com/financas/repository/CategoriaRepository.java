package com.financas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.financas.model.Categoria;


public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
   boolean existsByNomeIgnoreCase(String nome);
}