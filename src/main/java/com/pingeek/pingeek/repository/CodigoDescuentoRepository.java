package com.pingeek.pingeek.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.pingeek.pingeek.model.CodigoDescuento;

public interface CodigoDescuentoRepository extends JpaRepository<CodigoDescuento, Long> {
    Optional<CodigoDescuento> findByCodigoIgnoreCase(String codigo);
}