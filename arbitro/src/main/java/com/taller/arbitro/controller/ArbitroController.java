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
 * Controlador principal para la gestión de Árbitros.
 * Maneja todas las peticiones HTTP relacionadas con el CRUD de árbitros.
 */
@Controller
@RequestMapping("/arbitros")
public class ArbitroController {
    
    private static final Logger logger = LoggerFactory.getLogger(ArbitroController.class);
    
    private final ArbitroService arbitroService;
    
    /**
     * Constructor con inyección de dependencias
     * @param arbitroService el servicio de árbitros
     */
    @Autowired
    public ArbitroController(ArbitroService arbitroService) {
        this.arbitroService = arbitroService;
    }
    
    /**
     * Actividad 1 - Vista inicial del sistema
     * Página principal con enlaces a las funcionalidades
     * @param model el modelo de la vista
     * @return nombre de la plantilla de inicio
     */
    @GetMapping("/")
    public String home(Model model) {
        logger.info("Accediendo a la página principal de árbitros");
        return "index";
    }
    
    /**
     * Actividad 2 - Mostrar formulario de creación
     * @param model el modelo de la vista
     * @return nombre de la plantilla del formulario
     */
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        logger.info("Mostrando formulario de creación de árbitro");
        
        model.addAttribute("arbitro", new Arbitro());
        model.addAttribute("title", "Crear Nuevo Árbitro");
        model.addAttribute("action", "/arbitros/save");
        model.addAttribute("submitText", "Crear Árbitro");
        
        return "create";
    }
    
    /**
     * Actividad 3 - Procesar creación de árbitro
     * @param arbitro el árbitro a crear
     * @param result resultado de la validación
     * @param model el modelo de la vista
     * @param redirectAttributes atributos para redirección
     * @return redirección o vista con errores
     */
    @PostMapping("/save")
    public String saveArbitro(@Valid @ModelAttribute("arbitro") Arbitro arbitro,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        logger.info("Procesando creación de árbitro: {}", arbitro.getNombreCompleto());
        
        if (result.hasErrors()) {
            logger.warn("Errores de validación en el formulario: {}", result.getAllErrors());
            model.addAttribute("title", "Crear Nuevo Árbitro");
            model.addAttribute("action", "/arbitros/save");
            model.addAttribute("submitText", "Crear Árbitro");
            return "create";
        }
        
        try {
            Arbitro savedArbitro = arbitroService.save(arbitro);
            logger.info("Árbitro creado exitosamente: {}", savedArbitro.getNombreCompleto());
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Elemento creado satisfactoriamente: " + savedArbitro.getNombreCompleto());
            
            return "redirect:/arbitros/list";
            
        } catch (Exception e) {
            logger.error("Error al crear árbitro: {}", e.getMessage());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("title", "Crear Nuevo Árbitro");
            model.addAttribute("action", "/arbitros/save");
            model.addAttribute("submitText", "Crear Árbitro");
            return "create";
        }
    }
    
    /**
     * Actividad 4 - Mostrar listado de árbitros
     * @param model el modelo de la vista
     * @param search término de búsqueda opcional
     * @param categoria filtro por categoría
     * @param activo filtro por estado
     * @return nombre de la plantilla del listado
     */
    @GetMapping("/list")
    public String listArbitros(Model model,
                              @RequestParam(value = "search", required = false) String search,
                              @RequestParam(value = "categoria", required = false) String categoria,
                              @RequestParam(value = "activo", required = false) Boolean activo) {
        logger.info("Mostrando listado de árbitros - Búsqueda: {}, Categoría: {}, Activo: {}", 
                   search, categoria, activo);
        
        try {
            List<Arbitro> arbitros;
            
            // Aplicar filtros según los parámetros
            if (search != null && !search.trim().isEmpty()) {
                arbitros = arbitroService.searchByNameOrLastName(search.trim());
                model.addAttribute("searchTerm", search);
            } else if (categoria != null && !categoria.trim().isEmpty()) {
                arbitros = arbitroService.findByCategoria(categoria);
                model.addAttribute("selectedCategoria", categoria);
            } else if (activo != null) {
                arbitros = activo ? arbitroService.findActive() : arbitroService.findInactive();
                model.addAttribute("selectedActivo", activo);
            } else {
                arbitros = arbitroService.findAll();
            }
            
            model.addAttribute("arbitros", arbitros);
            model.addAttribute("totalArbitros", arbitros.size());
            
            logger.info("Se encontraron {} árbitros", arbitros.size());
            
        } catch (Exception e) {
            logger.error("Error al obtener listado de árbitros: {}", e.getMessage());
            model.addAttribute("errorMessage", "Error al cargar el listado de árbitros");
            model.addAttribute("arbitros", List.of());
        }
        
        return "list";
    }
    
    /**
     * Actividad 5 - Mostrar vista detallada de un árbitro
     * @param id ID del árbitro a mostrar
     * @param model el modelo de la vista
     * @return nombre de la plantilla de vista detallada
     */
    @GetMapping("/view/{id}")
    public String viewArbitro(@PathVariable("id") Long id, Model model) {
        logger.info("Mostrando vista detallada del árbitro con ID: {}", id);
        
        try {
            Optional<Arbitro> arbitroOpt = arbitroService.findById(id);
            
            if (arbitroOpt.isEmpty()) {
                logger.warn("No se encontró árbitro con ID: {}", id);
                model.addAttribute("errorMessage", "No se encontró el árbitro solicitado");
                return "redirect:/arbitros/list";
            }
            
            Arbitro arbitro = arbitroOpt.get();
            model.addAttribute("arbitro", arbitro);
            
            logger.info("Vista detallada cargada para: {}", arbitro.getNombreCompleto());
            
        } catch (Exception e) {
            logger.error("Error al cargar vista detallada del árbitro con ID {}: {}", id, e.getMessage());
            model.addAttribute("errorMessage", "Error al cargar los detalles del árbitro");
            return "redirect:/arbitros/list";
        }
        
        return "view";
    }
    
    /**
     * Mostrar formulario de edición
     * @param id ID del árbitro a editar
     * @param model el modelo de la vista
     * @return nombre de la plantilla del formulario
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        logger.info("Mostrando formulario de edición para árbitro con ID: {}", id);
        
        try {
            Optional<Arbitro> arbitroOpt = arbitroService.findById(id);
            
            if (arbitroOpt.isEmpty()) {
                logger.warn("No se encontró árbitro con ID para editar: {}", id);
                model.addAttribute("errorMessage", "No se encontró el árbitro a editar");
                return "redirect:/arbitros/list";
            }
            
            model.addAttribute("arbitro", arbitroOpt.get());
            model.addAttribute("title", "Editar Árbitro");
            model.addAttribute("action", "/arbitros/update/" + id);
            model.addAttribute("submitText", "Actualizar Árbitro");
            
        } catch (Exception e) {
            logger.error("Error al cargar formulario de edición: {}", e.getMessage());
            model.addAttribute("errorMessage", "Error al cargar el formulario de edición");
            return "redirect:/arbitros/list";
        }
        
        return "create"; // Reutiliza el mismo formulario
    }
    
    /**
     * Procesar actualización de árbitro
     * @param id ID del árbitro a actualizar
     * @param arbitro datos actualizados
     * @param result resultado de la validación
     * @param model el modelo de la vista
     * @param redirectAttributes atributos para redirección
     * @return redirección o vista con errores
     */
    @PostMapping("/update/{id}")
    public String updateArbitro(@PathVariable("id") Long id,
                               @Valid @ModelAttribute("arbitro") Arbitro arbitro,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        logger.info("Procesando actualización de árbitro con ID: {}", id);
        
        if (result.hasErrors()) {
            logger.warn("Errores de validación en actualización: {}", result.getAllErrors());
            model.addAttribute("title", "Editar Árbitro");
            model.addAttribute("action", "/arbitros/update/" + id);
            model.addAttribute("submitText", "Actualizar Árbitro");
            return "create";
        }
        
        try {
            Arbitro updatedArbitro = arbitroService.update(id, arbitro);
            logger.info("Árbitro actualizado exitosamente: {}", updatedArbitro.getNombreCompleto());
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Árbitro actualizado exitosamente: " + updatedArbitro.getNombreCompleto());
            
            return "redirect:/arbitros/view/" + id;
            
        } catch (Exception e) {
            logger.error("Error al actualizar árbitro: {}", e.getMessage());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("title", "Editar Árbitro");
            model.addAttribute("action", "/arbitros/update/" + id);
            model.addAttribute("submitText", "Actualizar Árbitro");
            return "create";
        }
    }
    
    /**
     * Actividad 6 - Eliminar árbitro
     * @param id ID del árbitro a eliminar
     * @param redirectAttributes atributos para redirección
     * @return redirección al listado
     */
    @PostMapping("/delete/{id}")
    public String deleteArbitro(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        logger.info("Procesando eliminación de árbitro con ID: {}", id);
        
        try {
            Optional<Arbitro> arbitroOpt = arbitroService.findById(id);
            
            if (arbitroOpt.isEmpty()) {
                logger.warn("Intento de eliminar árbitro inexistente con ID: {}", id);
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "No se encontró el árbitro a eliminar");
                return "redirect:/arbitros/list";
            }
            
            String nombreCompleto = arbitroOpt.get().getNombreCompleto();
            arbitroService.deleteById(id);
            
            logger.info("Árbitro eliminado exitosamente: {}", nombreCompleto);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Árbitro eliminado exitosamente: " + nombreCompleto);
            
        } catch (Exception e) {
            logger.error("Error al eliminar árbitro con ID {}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error al eliminar el árbitro: " + e.getMessage());
        }
        
        return "redirect:/arbitros/list";
    }
    
    /**
     * Activar/Desactivar árbitro
     * @param id ID del árbitro
     * @param action acción a realizar (activate/deactivate)
     * @param redirectAttributes atributos para redirección
     * @return redirección a la vista detallada
     */
    @PostMapping("/{action}/{id}")
    public String toggleArbitroStatus(@PathVariable("id") Long id,
                                     @PathVariable("action") String action,
                                     RedirectAttributes redirectAttributes) {
        logger.info("Procesando {} para árbitro con ID: {}", action, id);
        
        try {
            Arbitro arbitro;
            String message;
            
            if ("activate".equals(action)) {
                arbitro = arbitroService.activate(id);
                message = "Árbitro activado exitosamente: " + arbitro.getNombreCompleto();
            } else if ("deactivate".equals(action)) {
                arbitro = arbitroService.deactivate(id);
                message = "Árbitro desactivado exitosamente: " + arbitro.getNombreCompleto();
            } else {
                throw new IllegalArgumentException("Acción no válida: " + action);
            }
            
            redirectAttributes.addFlashAttribute("successMessage", message);
            logger.info("Acción {} completada para: {}", action, arbitro.getNombreCompleto());
            
        } catch (Exception e) {
            logger.error("Error al procesar {} para árbitro con ID {}: {}", action, id, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error al procesar la operación: " + e.getMessage());
        }
        
        return "redirect:/arbitros/view/" + id;
    }
    
    /**
     * Manejo global de errores para este controlador
     * @param ex la excepción capturada
     * @param model el modelo de la vista
     * @return vista de error
     */
    @ExceptionHandler(Exception.class)
    public String handleException(Exception ex, Model model) {
        logger.error("Error no manejado en ArbitroController: {}", ex.getMessage(), ex);
        model.addAttribute("errorMessage", "Ha ocurrido un error inesperado: " + ex.getMessage());
        return "redirect:/arbitros/list";
    }
}
