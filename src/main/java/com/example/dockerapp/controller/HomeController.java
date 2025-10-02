package com.example.dockerapp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller para páginas HTML (não REST)
 * IMPORTÂNCIA:
 * - @Controller (sem @ResponseBody) retorna nomes de templates HTML
 * - Spring Boot + Thymeleaf renderizaria templates, mas estamos usando resposta simples
 * - Demonstra diferença entre @Controller e @RestController
 */
@Controller
public class HomeController {

    /**
     * Endpoint: GET /
     * FUNCIONAMENTO:
     * - Página inicial da aplicação
     * - Retorna HTML simples explicando como usar a API
     * - Em produção real usaria template engine (Thymeleaf, JSP, etc.)
     */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("title", "Docker Java Web App");
        return "index"; // Procura por templates/index.html
    }
}