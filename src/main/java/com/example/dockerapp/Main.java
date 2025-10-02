package com.example.dockerapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicação Spring Boot
 * IMPORTÂNCIA: 
 * - @SpringBootApplication combina @Configuration, @EnableAutoConfiguration, @ComponentScan
 * - Auto-configuração: Spring detecta dependências e configura automaticamente
 * - ComponentScan: Busca por @Controller, @Service, @Repository nas subpastas
 * - SpringApplication.run(): Inicia servidor Tomcat embutido na porta 8080
 */
@SpringBootApplication
public class Main {
    
    /**
     * Método main - ponto de entrada da aplicação
     * FUNCIONAMENTO:
     * 1. SpringApplication.run() carrega contexto Spring
     * 2. Inicializa servidor Tomcat embutido
     * 3. Registra todos os Controllers encontrados
     * 4. Aplicação fica rodando até ser parada
     */
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}