package com.example.dockerapp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller REST para informações do sistema
 * IMPORTÂNCIA:
 * - @RestController: Combina @Controller + @ResponseBody - retorna JSON automaticamente
 * - @RequestMapping: Define prefixo "/api/system" para todas as rotas desta classe
 * - Cada método anotado com @GetMapping vira endpoint HTTP GET
 * - Spring converte Objects -> JSON automaticamente usando Jackson
 */
@RestController
@RequestMapping("/api/system")
public class SystemController {

    /**
     * Endpoint: GET /api/system/info
     * FUNCIONAMENTO:
     * - Coleta informações do sistema Java e Docker
     * - Retorna JSON com dados do ambiente de execução
     * - Útil para verificar se container está rodando corretamente
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getSystemInfo() {
        Map<String, Object> systemInfo = new HashMap<>();
        
        // Informações básicas do Java/JVM
        systemInfo.put("javaVersion", System.getProperty("java.version"));
        systemInfo.put("osName", System.getProperty("os.name"));
        systemInfo.put("osArch", System.getProperty("os.arch"));
        systemInfo.put("userDir", System.getProperty("user.dir"));
        
        // Timestamp atual
        systemInfo.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        
        // Informações específicas do Docker
        String containerHostname = System.getenv("HOSTNAME");
        String appName = System.getenv("APP_NAME");
        String javaOpts = System.getenv("JAVA_OPTS");
        
        Map<String, Object> dockerInfo = new HashMap<>();
        dockerInfo.put("containerHostname", containerHostname);
        dockerInfo.put("appName", appName);
        dockerInfo.put("javaOpts", javaOpts);
        dockerInfo.put("isRunningInDocker", containerHostname != null);
        
        systemInfo.put("docker", dockerInfo);
        systemInfo.put("status", "running");
        
        // ResponseEntity.ok() retorna HTTP 200 com o JSON
        return ResponseEntity.ok(systemInfo);
    }

    /**
     * Endpoint: GET /api/system/health
     * FUNCIONAMENTO:
     * - Endpoint básico de health check
     * - Retorna status da aplicação
     * - Docker pode usar este endpoint para verificar se container está saudável
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> getHealth() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        
        return ResponseEntity.ok(health);
    }
}