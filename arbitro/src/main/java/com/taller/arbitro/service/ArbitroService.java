package com.taller.arbitro.service;

import com.taller.arbitro.model.Arbitro;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz del servicio simplificado para la gestión de Árbitros.
 */
public interface ArbitroService {
    
    /**
     * Obtiene todos los árbitros del sistema
     */
    List<Arbitro> findAll();
    
    /**
     * Busca un árbitro por su ID
     */
    Optional<Arbitro> findById(Long id);
    
    /**
     * Guarda un árbitro (crear o actualizar)
     */
    Arbitro save(Arbitro arbitro);
    
    /**
     * Elimina un árbitro por su ID
     */
    void deleteById(Long id);
    
    /**
     * Verifica si existe un árbitro con el ID dado
     */
    boolean existsById(Long id);
    
    /**
     * Verifica si existe un árbitro con el email dado
     */
    boolean existsByEmail(String email);
    
    /**
     * Busca árbitros por nombre (contiene)
     */
    List<Arbitro> findByNombreContaining(String nombre);
    
    /**
     * Busca árbitros por escalafón
     */
    List<Arbitro> findByEscalafon(String escalafon);
    
    /**
     * Busca árbitros por especialidad
     */
    List<Arbitro> findByEspecialidad(String especialidad);
}