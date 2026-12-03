package com.pingeek.pingeek.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.pingeek.pingeek.model.MovimientoStock;

public interface MovimientoStockRepository extends JpaRepository<MovimientoStock, Long> {
    List<MovimientoStock> findTop10ByOrderByIdDesc();
}