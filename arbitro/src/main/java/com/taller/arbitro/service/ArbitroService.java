package com.taller.arbitro.service;

import com.taller.arbitro.model.Arbitro;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz del servicio para la gestión de Árbitros.
 * Define los métodos de negocio para las operaciones CRUD y
 * funcionalidades adicionales.
 * 
 * @author Taller Spring Boot
 * @version 1.0
 */
public interface ArbitroService {
    
    /**
     * Obtiene todos los árbitros del sistema
     * @return lista de todos los árbitros
     */
    List<Arbitro> findAll();
    
    /**
     * Busca un árbitro por su ID
     * @param id el ID del árbitro
     * @return Optional con el árbitro si existe
     */
    Optional<Arbitro> findById(Long id);
    
    /**
     * Guarda un nuevo árbitro o actualiza uno existente
     * @param arbitro el árbitro a guardar
     * @return el árbitro guardado
     */
    Arbitro save(Arbitro arbitro);
    
    /**
     * Actualiza un árbitro existente
     * @param id el ID del árbitro a actualizar
     * @param arbitro los datos actualizados
     * @return el árbitro actualizado
     * @throws RuntimeException si el árbitro no existe
     */
    Arbitro update(Long id, Arbitro arbitro);
    
    /**
     * Elimina un árbitro por su ID
     * @param id el ID del árbitro a eliminar
     * @throws RuntimeException si el árbitro no existe
     */
    void deleteById(Long id);
    
    /**
     * Busca un árbitro por documento
     * @param documento el documento a buscar
     * @return Optional con el árbitro si existe
     */
    Optional<Arbitro> findByDocumento(String documento);
    
    /**
     * Busca un árbitro por email
     * @param email el email a buscar
     * @return Optional con el árbitro si existe
     */
    Optional<Arbitro> findByEmail(String email);
    
    /**
     * Busca árbitros por categoría
     * @param categoria la categoría a buscar
     * @return lista de árbitros de la categoría
     */
    List<Arbitro> findByCategoria(String categoria);
    
    /**
     * Busca árbitros activos
     * @return lista de árbitros activos
     */
    List<Arbitro> findActive();
    
    /**
     * Busca árbitros inactivos
     * @return lista de árbitros inactivos
     */
    List<Arbitro> findInactive();
    
    /**
     * Busca árbitros por años de experiencia mínima
     * @param anosExperiencia años mínimos de experiencia
     * @return lista de árbitros con la experiencia mínima
     */
    List<Arbitro> findByMinimumExperience(Integer anosExperiencia);
    
    /**
     * Busca árbitros por nombre o apellido
     * @param searchTerm término de búsqueda
     * @return lista de árbitros que coincidan
     */
    List<Arbitro> searchByNameOrLastName(String searchTerm);
    
    /**
     * Obtiene árbitros activos ordenados por experiencia
     * @return lista de árbitros activos ordenados por experiencia descendente
     */
    List<Arbitro> findActiveOrderByExperience();
    
    /**
     * Cuenta árbitros por categoría
     * @param categoria la categoría a contar
     * @return número de árbitros en la categoría
     */
    Long countByCategory(String categoria);
    
    /**
     * Verifica si existe un documento
     * @param documento el documento a verificar
     * @return true si existe, false en caso contrario
     */
    Boolean existsByDocumento(String documento);
    
    /**
     * Verifica si existe un email
     * @param email el email a verificar
     * @return true si existe, false en caso contrario
     */
    Boolean existsByEmail(String email);
    
    /**
     * Activa un árbitro
     * @param id el ID del árbitro
     * @return el árbitro activado
     */
    Arbitro activate(Long id);
    
    /**
     * Desactiva un árbitro
     * @param id el ID del árbitro
     * @return el árbitro desactivado
     */
    Arbitro deactivate(Long id);
}
