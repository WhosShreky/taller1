package com.taller.arbitro.repository;

import com.taller.arbitro.model.Arbitro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio simplificado para la entidad Arbitro.
 */
@Repository
public interface ArbitroRepository extends JpaRepository<Arbitro, Long> {
    
    // JpaRepository ya proporciona todos los métodos básicos que necesitamos:
    // save(), findAll(), findById(), deleteById(), existsById(), etc.
    
}