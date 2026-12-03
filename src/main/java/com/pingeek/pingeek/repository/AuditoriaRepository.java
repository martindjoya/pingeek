package com.pingeek.pingeek.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import com.pingeek.pingeek.model.Auditoria;

/** Solo expone guardar y consultar: la auditoría no se edita ni se borra. */
public interface AuditoriaRepository extends Repository<Auditoria, Long> {

    Auditoria save(Auditoria registro);

    @Query("select a from Auditoria a "
         + "where lower(a.usuario) like lower(concat('%', :usuario, '%')) "
         + "and (:accion = '' or a.accion = :accion) "
         + "and a.fecha >= :desde and a.fecha < :hasta "
         + "order by a.fecha desc, a.id desc")
    Page<Auditoria> filtrar(@Param("usuario") String usuario,
                            @Param("accion") String accion,
                            @Param("desde") LocalDateTime desde,
                            @Param("hasta") LocalDateTime hasta,
                            Pageable pageable);

    @Query("select distinct a.accion from Auditoria a order by a.accion")
    List<String> acciones();
}