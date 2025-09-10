package com.taller.arbitro.controller;

import com.taller.arbitro.model.Arbitro;
import com.taller.arbitro.service.ArbitroService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

/**
 * Controlador simplificado para la gestión de Árbitros.
 */
@Controller
@RequestMapping("/arbitros")
public class ArbitroController {
    
    private static final Logger logger = LoggerFactory.getLogger(ArbitroController.class);
    
    private final ArbitroService arbitroService;
    
    @Autowired
    public ArbitroController(ArbitroService arbitroService) {
        this.arbitroService = arbitroService;
    }
    
    /**
     * Actividad 1 - Vista inicial del sistema
     */
    @GetMapping("/")
    public String home(Model model) {
        logger.info("Accediendo a la página principal de árbitros");
        return "index";
    }
    
    /**
     * Actividad 2 - Mostrar formulario de creación
     */
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        logger.info("Mostrando formulario de creación de árbitro");
        model.addAttribute("arbitro", new Arbitro());
        model.addAttribute("title", "Crear Nuevo Árbitro");
        model.addAttribute("action", "/arbitros/save");
        return "create";
    }
    
    /**
     * Actividad 3 - Procesar creación/actualización de árbitro
     */
    @PostMapping("/save")
    public String saveArbitro(@Valid @ModelAttribute("arbitro") Arbitro arbitro,
                             BindingResult result,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        
        logger.info("Procesando guardado de árbitro: {}", arbitro.getNombre());
        
        if (result.hasErrors()) {
            logger.warn("Errores de validación al guardar árbitro: {}", result.getAllErrors());
            model.addAttribute("title", arbitro.getId() == null ? "Crear Nuevo Árbitro" : "Editar Árbitro");
            model.addAttribute("action", "/arbitros/save");
            return "create";
        }
        
        try {
            Arbitro savedArbitro = arbitroService.save(arbitro);
            String action = arbitro.getId() == null ? "creado" : "actualizado";
            redirectAttributes.addFlashAttribute("successMessage", 
                "Árbitro " + action + " exitosamente: " + savedArbitro.getNombre());
            logger.info("Árbitro {} exitosamente con ID: {}", action, savedArbitro.getId());
            return "redirect:/arbitros/list";
            
        } catch (Exception e) {
            logger.error("Error al guardar árbitro: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Error al guardar: " + e.getMessage());
            model.addAttribute("title", arbitro.getId() == null ? "Crear Nuevo Árbitro" : "Editar Árbitro");
            model.addAttribute("action", "/arbitros/save");
            return "create";
        }
    }
    
    /**
     * Actividad 4 - Lista de árbitros con filtros básicos
     */
    @GetMapping("/list")
    public String listArbitros(@RequestParam(value = "search", required = false) String search,
                              @RequestParam(value = "escalafon", required = false) String escalafon,
                              @RequestParam(value = "especialidad", required = false) String especialidad,
                              Model model) {
        
        logger.info("Accediendo a lista de árbitros - search: {}, escalafon: {}, especialidad: {}", 
                   search, escalafon, especialidad);
        
        try {
            List<Arbitro> arbitros;
            
            if (search != null && !search.trim().isEmpty()) {
                arbitros = arbitroService.findByNombreContaining(search.trim());
            } else if (escalafon != null && !escalafon.isEmpty()) {
                arbitros = arbitroService.findByEscalafon(escalafon);
            } else if (especialidad != null && !especialidad.isEmpty()) {
                arbitros = arbitroService.findByEspecialidad(especialidad);
            } else {
                arbitros = arbitroService.findAll();
            }
            
            model.addAttribute("arbitros", arbitros);
            model.addAttribute("totalArbitros", arbitros.size());
            model.addAttribute("searchTerm", search);
            model.addAttribute("selectedEscalafon", escalafon);
            model.addAttribute("selectedEspecialidad", especialidad);
            
            logger.info("Lista cargada con {} árbitros", arbitros.size());
            
        } catch (Exception e) {
            logger.error("Error al cargar lista de árbitros: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Error al cargar la lista: " + e.getMessage());
            model.addAttribute("arbitros", List.of());
            model.addAttribute("totalArbitros", 0);
        }
        
        return "list";
    }
    
    /**
     * Actividad 5 - Ver detalles de un árbitro
     */
    @GetMapping("/view/{id}")
    public String viewArbitro(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        
        logger.info("Viendo detalles del árbitro con ID: {}", id);
        
        try {
            Optional<Arbitro> arbitroOpt = arbitroService.findById(id);
            
            if (arbitroOpt.isEmpty()) {
                logger.warn("Árbitro no encontrado con ID: {}", id);
                redirectAttributes.addFlashAttribute("errorMessage", "Árbitro no encontrado");
                return "redirect:/arbitros/list";
            }
            
            Arbitro arbitro = arbitroOpt.get();
            model.addAttribute("arbitro", arbitro);
            logger.info("Detalles cargados para árbitro: {}", arbitro.getNombre());
            
        } catch (Exception e) {
            logger.error("Error al cargar detalles del árbitro ID {}: {}", id, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Error al cargar detalles: " + e.getMessage());
            return "redirect:/arbitros/list";
        }
        
        return "view";
    }
    
    /**
     * Mostrar formulario de edición
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        
        logger.info("Mostrando formulario de edición para árbitro ID: {}", id);
        
        try {
            Optional<Arbitro> arbitroOpt = arbitroService.findById(id);
            
            if (arbitroOpt.isEmpty()) {
                logger.warn("Árbitro no encontrado para edición con ID: {}", id);
                redirectAttributes.addFlashAttribute("errorMessage", "Árbitro no encontrado");
                return "redirect:/arbitros/list";
            }
            
            model.addAttribute("arbitro", arbitroOpt.get());
            model.addAttribute("title", "Editar Árbitro");
            model.addAttribute("action", "/arbitros/save");
            
        } catch (Exception e) {
            logger.error("Error al cargar árbitro para edición ID {}: {}", id, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Error al cargar datos: " + e.getMessage());
            return "redirect:/arbitros/list";
        }
        
        return "create";
    }
    
    /**
     * Actividad 6 - Eliminar árbitro
     */
    @PostMapping("/delete/{id}")
    public String deleteArbitro(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        
        logger.info("Eliminando árbitro con ID: {}", id);
        
        try {
            Optional<Arbitro> arbitroOpt = arbitroService.findById(id);
            
            if (arbitroOpt.isEmpty()) {
                logger.warn("Árbitro no encontrado para eliminar con ID: {}", id);
                redirectAttributes.addFlashAttribute("errorMessage", "Árbitro no encontrado");
                return "redirect:/arbitros/list";
            }
            
            String nombreArbitro = arbitroOpt.get().getNombre();
            arbitroService.deleteById(id);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Árbitro eliminado exitosamente: " + nombreArbitro);
            logger.info("Árbitro eliminado exitosamente: {}", nombreArbitro);
            
        } catch (Exception e) {
            logger.error("Error al eliminar árbitro ID {}: {}", id, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Error al eliminar: " + e.getMessage());
        }
        
        return "redirect:/arbitros/list";
    }
}