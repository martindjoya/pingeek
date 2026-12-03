package com.pingeek.pingeek.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pingeek.pingeek.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}