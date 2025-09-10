package com.taller.arbitro.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador principal que maneja la navegación inicial del sistema.
 * Redirige desde la raíz hacia el módulo de árbitros.
 * 
 * @author Taller Spring Boot
 * @version 1.0
 */
@Controller
public class HomeController {
    
    private static final Logger logger = LoggerFactory.getLogger(HomeController.class);
    
    /**
     * Página raíz del sistema - redirige al módulo de árbitros
     * @return redirección al home de árbitros
     */
    @GetMapping("/")
    public String root() {
        logger.info("Acceso a raíz del sistema - redirigiendo a árbitros");
        return "redirect:/arbitros/";
    }
    
    /**
     * Ruta alternativa para el home
     * @return redirección al home de árbitros
     */
    @GetMapping("/home")
    public String home() {
        logger.info("Acceso a /home - redirigiendo a árbitros");
        return "redirect:/arbitros/";
    }
}
