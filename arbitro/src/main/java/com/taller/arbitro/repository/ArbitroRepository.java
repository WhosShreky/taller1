package com.taller.arbitro.repository;

import com.taller.arbitro.model.Arbitro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Arbitro.
 * Extiende JpaRepository para obtener operaciones CRUD básicas y
 * define consultas personalizadas adicionales.
 * 
 * @author Taller Spring Boot
 * @version 1.0
 */
@Repository
public interface ArbitroRepository extends JpaRepository<Arbitro, Long> {
    
    /**
     * Busca un árbitro por su documento de identidad
     * @param documento el documento a buscar
     * @return Optional con el árbitro si existe
     */
    Optional<Arbitro> findByDocumento(String documento);
    
    /**
     * Busca un árbitro por su email
     * @param email el email a buscar
     * @return Optional con el árbitro si existe
     */
    Optional<Arbitro> findByEmail(String email);
    
    /**
     * Busca árbitros por categoría
     * @param categoria la categoría a buscar
     * @return lista de árbitros de la categoría especificada
     */
    List<Arbitro> findByCategoria(String categoria);
    
    /**
     * Busca árbitros por estado activo
     * @param activo true para buscar activos, false para inactivos
     * @return lista de árbitros según el estado
     */
    List<Arbitro> findByActivo(Boolean activo);
    
    /**
     * Busca árbitros por años de experiencia mayor o igual al especificado
     * @param anosExperiencia años mínimos de experiencia
     * @return lista de árbitros con la experiencia especificada o mayor
     */
    List<Arbitro> findByAnosExperienciaGreaterThanEqual(Integer anosExperiencia);
    
    /**
     * Busca árbitros por nombre o apellido (búsqueda parcial)
     * @param nombre término de búsqueda para nombre
     * @param apellido término de búsqueda para apellido
     * @return lista de árbitros que coincidan
     */
    @Query("SELECT a FROM Arbitro a WHERE " +
           "LOWER(a.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')) OR " +
           "LOWER(a.apellido) LIKE LOWER(CONCAT('%', :apellido, '%'))")
    List<Arbitro> findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
        @Param("nombre") String nombre, 
        @Param("apellido") String apellido);
    
    /**
     * Busca árbitros activos ordenados por años de experiencia descendente
     * @return lista de árbitros activos ordenados por experiencia
     */
    @Query("SELECT a FROM Arbitro a WHERE a.activo = true ORDER BY a.anosExperiencia DESC")
    List<Arbitro> findActivosOrderByExperienciaDesc();
    
    /**
     * Cuenta el número de árbitros por categoría
     * @param categoria la categoría a contar
     * @return número de árbitros en la categoría
     */
    Long countByCategoria(String categoria);
    
    /**
     * Verifica si existe un árbitro con el documento especificado
     * @param documento el documento a verificar
     * @return true si existe, false en caso contrario
     */
    Boolean existsByDocumento(String documento);
    
    /**
     * Verifica si existe un árbitro con el email especificado
     * @param email el email a verificar
     * @return true si existe, false en caso contrario
     */
    Boolean existsByEmail(String email);
}
