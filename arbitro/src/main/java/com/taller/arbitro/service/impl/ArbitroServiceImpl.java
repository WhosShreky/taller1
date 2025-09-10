package com.taller.arbitro.service.impl;

import com.taller.arbitro.model.Arbitro;
import com.taller.arbitro.repository.ArbitroRepository;
import com.taller.arbitro.service.ArbitroService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio simplificado para la gestión de Árbitros.
 */
@Service
@Transactional
public class ArbitroServiceImpl implements ArbitroService {
    
    private static final Logger logger = LoggerFactory.getLogger(ArbitroServiceImpl.class);
    
    private final ArbitroRepository arbitroRepository;
    
    @Autowired
    public ArbitroServiceImpl(ArbitroRepository arbitroRepository) {
        this.arbitroRepository = arbitroRepository;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Arbitro> findAll() {
        logger.info("Obteniendo lista completa de árbitros");
        List<Arbitro> arbitros = arbitroRepository.findAll();
        logger.info("Encontrados {} árbitros en total", arbitros.size());
        return arbitros;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Arbitro> findById(Long id) {
        logger.info("Buscando árbitro con ID: {}", id);
        Optional<Arbitro> arbitro = arbitroRepository.findById(id);
        if (arbitro.isPresent()) {
            logger.info("Árbitro encontrado: {}", arbitro.get().getNombre());
        } else {
            logger.warn("No se encontró árbitro con ID: {}", id);
        }
        return arbitro;
    }
    
    @Override
    public Arbitro save(Arbitro arbitro) {
        logger.info("Guardando árbitro: {}", arbitro.getNombre());
        
        // Validar email único
        if (arbitro.getId() == null || !arbitroRepository.findById(arbitro.getId()).isPresent()) {
            if (existsByEmail(arbitro.getEmail())) {
                logger.error("Ya existe un árbitro con el email: {}", arbitro.getEmail());
                throw new RuntimeException("Ya existe un árbitro con ese email");
            }
        }
        
        Arbitro savedArbitro = arbitroRepository.save(arbitro);
        logger.info("Árbitro guardado exitosamente con ID: {}", savedArbitro.getId());
        return savedArbitro;
    }
    
    @Override
    public void deleteById(Long id) {
        logger.info("Eliminando árbitro con ID: {}", id);
        Optional<Arbitro> arbitro = findById(id);
        if (arbitro.isPresent()) {
            arbitroRepository.deleteById(id);
            logger.info("Árbitro eliminado exitosamente: {}", arbitro.get().getNombre());
        } else {
            logger.error("No se puede eliminar. No existe árbitro con ID: {}", id);
            throw new RuntimeException("Árbitro no encontrado");
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return arbitroRepository.existsById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        // Implementación básica para verificar email único
        List<Arbitro> arbitros = arbitroRepository.findAll();
        return arbitros.stream().anyMatch(a -> a.getEmail().equalsIgnoreCase(email));
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Arbitro> findByNombreContaining(String nombre) {
        logger.info("Buscando árbitros por nombre que contenga: {}", nombre);
        List<Arbitro> arbitros = arbitroRepository.findAll()
                .stream()
                .filter(a -> a.getNombre().toLowerCase().contains(nombre.toLowerCase()))
                .toList();
        logger.info("Encontrados {} árbitros con nombre que contiene: {}", arbitros.size(), nombre);
        return arbitros;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Arbitro> findByEscalafon(String escalafon) {
        logger.info("Buscando árbitros por escalafón: {}", escalafon);
        List<Arbitro> arbitros = arbitroRepository.findAll()
                .stream()
                .filter(a -> a.getEscalafon().equalsIgnoreCase(escalafon))
                .toList();
        logger.info("Encontrados {} árbitros con escalafón: {}", arbitros.size(), escalafon);
        return arbitros;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Arbitro> findByEspecialidad(String especialidad) {
        logger.info("Buscando árbitros por especialidad: {}", especialidad);
        List<Arbitro> arbitros = arbitroRepository.findAll()
                .stream()
                .filter(a -> a.getEspecialidad().equalsIgnoreCase(especialidad))
                .toList();
        logger.info("Encontrados {} árbitros con especialidad: {}", arbitros.size(), especialidad);
        return arbitros;
    }
}