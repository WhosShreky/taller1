package com.taller.arbitro.service.impl;

import com.taller.arbitro.model.Arbitro;
import com.taller.arbitro.repository.ArbitroRepository;
import com.taller.arbitro.service.ArbitroService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio para la gestión de Árbitros.
 * Contiene la lógica de negocio y manejo de transacciones.
 * 
 * @author Taller Spring Boot
 * @version 1.0
 */
@Service
@Transactional
public class ArbitroServiceImpl implements ArbitroService {
    
    private static final Logger logger = LoggerFactory.getLogger(ArbitroServiceImpl.class);
    
    private final ArbitroRepository arbitroRepository;
    
    /**
     * Constructor con inyección de dependencias
     * @param arbitroRepository el repositorio de árbitros
     */
    @Autowired
    public ArbitroServiceImpl(ArbitroRepository arbitroRepository) {
        this.arbitroRepository = arbitroRepository;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Arbitro> findAll() {
        logger.info("Buscando todos los árbitros");
        try {
            List<Arbitro> arbitros = arbitroRepository.findAll();
            logger.info("Se encontraron {} árbitros", arbitros.size());
            return arbitros;
        } catch (Exception e) {
            logger.error("Error al buscar todos los árbitros: {}", e.getMessage());
            throw new RuntimeException("Error al obtener la lista de árbitros", e);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Arbitro> findById(Long id) {
        logger.info("Buscando árbitro con ID: {}", id);
        try {
            if (id == null) {
                logger.warn("El ID proporcionado es nulo");
                return Optional.empty();
            }
            
            Optional<Arbitro> arbitro = arbitroRepository.findById(id);
            if (arbitro.isPresent()) {
                logger.info("Árbitro encontrado: {}", arbitro.get().getNombreCompleto());
            } else {
                logger.warn("No se encontró árbitro con ID: {}", id);
            }
            return arbitro;
        } catch (Exception e) {
            logger.error("Error al buscar árbitro con ID {}: {}", id, e.getMessage());
            throw new RuntimeException("Error al buscar el árbitro", e);
        }
    }
    
    @Override
    public Arbitro save(Arbitro arbitro) {
        logger.info("Guardando árbitro: {}", arbitro.getNombreCompleto());
        try {
            validateArbitro(arbitro);
            
            // Verificar duplicados antes de guardar
            if (arbitro.getId() == null) {
                if (existsByDocumento(arbitro.getDocumento())) {
                    throw new RuntimeException("Ya existe un árbitro con el documento: " + arbitro.getDocumento());
                }
                if (existsByEmail(arbitro.getEmail())) {
                    throw new RuntimeException("Ya existe un árbitro con el email: " + arbitro.getEmail());
                }
            }
            
            Arbitro savedArbitro = arbitroRepository.save(arbitro);
            logger.info("Árbitro guardado exitosamente con ID: {}", savedArbitro.getId());
            return savedArbitro;
        } catch (Exception e) {
            logger.error("Error al guardar árbitro: {}", e.getMessage());
            throw new RuntimeException("Error al guardar el árbitro: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Arbitro update(Long id, Arbitro arbitro) {
        logger.info("Actualizando árbitro con ID: {}", id);
        try {
            Optional<Arbitro> existingArbitro = findById(id);
            if (existingArbitro.isEmpty()) {
                throw new RuntimeException("No se encontró el árbitro con ID: " + id);
            }
            
            validateArbitro(arbitro);
            arbitro.setId(id);
            
            // Verificar duplicados excluyendo el registro actual
            Optional<Arbitro> duplicateDoc = findByDocumento(arbitro.getDocumento());
            if (duplicateDoc.isPresent() && !duplicateDoc.get().getId().equals(id)) {
                throw new RuntimeException("Ya existe otro árbitro con el documento: " + arbitro.getDocumento());
            }
            
            Optional<Arbitro> duplicateEmail = findByEmail(arbitro.getEmail());
            if (duplicateEmail.isPresent() && !duplicateEmail.get().getId().equals(id)) {
                throw new RuntimeException("Ya existe otro árbitro con el email: " + arbitro.getEmail());
            }
            
            Arbitro updatedArbitro = arbitroRepository.save(arbitro);
            logger.info("Árbitro actualizado exitosamente: {}", updatedArbitro.getNombreCompleto());
            return updatedArbitro;
        } catch (Exception e) {
            logger.error("Error al actualizar árbitro con ID {}: {}", id, e.getMessage());
            throw new RuntimeException("Error al actualizar el árbitro: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void deleteById(Long id) {
        logger.info("Eliminando árbitro con ID: {}", id);
        try {
            Optional<Arbitro> arbitro = findById(id);
            if (arbitro.isEmpty()) {
                throw new RuntimeException("No se encontró el árbitro con ID: " + id);
            }
            
            arbitroRepository.deleteById(id);
            logger.info("Árbitro eliminado exitosamente: {}", arbitro.get().getNombreCompleto());
        } catch (Exception e) {
            logger.error("Error al eliminar árbitro con ID {}: {}", id, e.getMessage());
            throw new RuntimeException("Error al eliminar el árbitro: " + e.getMessage(), e);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Arbitro> findByDocumento(String documento) {
        logger.info("Buscando árbitro por documento: {}", documento);
        return arbitroRepository.findByDocumento(documento);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Arbitro> findByEmail(String email) {
        logger.info("Buscando árbitro por email: {}", email);
        return arbitroRepository.findByEmail(email);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Arbitro> findByCategoria(String categoria) {
        logger.info("Buscando árbitros por categoría: {}", categoria);
        return arbitroRepository.findByCategoria(categoria);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Arbitro> findActive() {
        logger.info("Buscando árbitros activos");
        return arbitroRepository.findByActivo(true);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Arbitro> findInactive() {
        logger.info("Buscando árbitros inactivos");
        return arbitroRepository.findByActivo(false);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Arbitro> findByMinimumExperience(Integer anosExperiencia) {
        logger.info("Buscando árbitros con experiencia mínima de {} años", anosExperiencia);
        return arbitroRepository.findByAnosExperienciaGreaterThanEqual(anosExperiencia);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Arbitro> searchByNameOrLastName(String searchTerm) {
        logger.info("Buscando árbitros por término: {}", searchTerm);
        return arbitroRepository.findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(
                searchTerm, searchTerm);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Arbitro> findActiveOrderByExperience() {
        logger.info("Buscando árbitros activos ordenados por experiencia");
        return arbitroRepository.findActivosOrderByExperienciaDesc();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Long countByCategory(String categoria) {
        logger.info("Contando árbitros por categoría: {}", categoria);
        return arbitroRepository.countByCategoria(categoria);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Boolean existsByDocumento(String documento) {
        return arbitroRepository.existsByDocumento(documento);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Boolean existsByEmail(String email) {
        return arbitroRepository.existsByEmail(email);
    }
    
    @Override
    public Arbitro activate(Long id) {
        logger.info("Activando árbitro con ID: {}", id);
        Optional<Arbitro> arbitroOpt = findById(id);
        if (arbitroOpt.isEmpty()) {
            throw new RuntimeException("No se encontró el árbitro con ID: " + id);
        }
        
        Arbitro arbitro = arbitroOpt.get();
        arbitro.setActivo(true);
        return arbitroRepository.save(arbitro);
    }
    
    @Override
    public Arbitro deactivate(Long id) {
        logger.info("Desactivando árbitro con ID: {}", id);
        Optional<Arbitro> arbitroOpt = findById(id);
        if (arbitroOpt.isEmpty()) {
            throw new RuntimeException("No se encontró el árbitro con ID: " + id);
        }
        
        Arbitro arbitro = arbitroOpt.get();
        arbitro.setActivo(false);
        return arbitroRepository.save(arbitro);
    }
    
    /**
     * Método privado para validar un árbitro antes de guardarlo
     * @param arbitro el árbitro a validar
     */
    private void validateArbitro(Arbitro arbitro) {
        if (arbitro == null) {
            throw new IllegalArgumentException("El árbitro no puede ser nulo");
        }
        
        if (arbitro.getNombre() == null || arbitro.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        
        if (arbitro.getApellido() == null || arbitro.getApellido().trim().isEmpty()) {
            throw new IllegalArgumentException("El apellido es obligatorio");
        }
        
        if (arbitro.getDocumento() == null || arbitro.getDocumento().trim().isEmpty()) {
            throw new IllegalArgumentException("El documento es obligatorio");
        }
        
        if (arbitro.getEmail() == null || arbitro.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("El email es obligatorio");
        }
        
        if (arbitro.getCategoria() == null || arbitro.getCategoria().trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría es obligatoria");
        }
        
        if (arbitro.getSalarioPartido() == null || arbitro.getSalarioPartido().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El salario por partido debe ser mayor a 0");
        }
        
        if (arbitro.getAnosExperiencia() == null || arbitro.getAnosExperiencia() < 0) {
            throw new IllegalArgumentException("Los años de experiencia no pueden ser negativos");
        }
    }
}
