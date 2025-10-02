package com.example.dockerapp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Controller REST para manipulação de dados
 * IMPORTÂNCIA:
 * - Demonstra CRUD básico (Create, Read, Update, Delete)
 * - @PostMapping, @PutMapping, @DeleteMapping para diferentes verbos HTTP
 * - @PathVariable extrai parâmetros da URL (ex: /api/data/{id})
 * - @RequestBody converte JSON do request em Object Java automaticamente
 */
@RestController
@RequestMapping("/api/data")
public class DataController {
    
    // Simulação de "banco de dados" em memória
    // IMPORTÂNCIA: Em produção seria JPA/Hibernate + PostgreSQL/MySQL
    private static final List<Map<String, Object>> dataStore = new ArrayList<>();
    private static int nextId = 1;
    
    static {
        // Dados iniciais para demonstração
        dataStore.add(Map.of("id", 1, "nome", "Docker", "tipo", "Container", "ativo", true));
        dataStore.add(Map.of("id", 2, "nome", "Java", "tipo", "Linguagem", "ativo", true));
        dataStore.add(Map.of("id", 3, "nome", "Spring Boot", "tipo", "Framework", "ativo", true));
        nextId = 4;
    }

    /**
     * Endpoint: GET /api/data
     * FUNCIONAMENTO:
     * - Lista todos os dados armazenados
     * - Retorna array JSON com todos os registros
     * - Suporta filtro opcional por tipo via query param
     */
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllData(
            @RequestParam(required = false) String tipo) {
        
        List<Map<String, Object>> result = dataStore;
        
        // Filtro opcional por tipo
        if (tipo != null && !tipo.isEmpty()) {
            result = dataStore.stream()
                .filter(item -> tipo.equals(item.get("tipo")))
                .toList();
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * Endpoint: GET /api/data/{id}
     * FUNCIONAMENTO:
     * - @PathVariable extrai {id} da URL
     * - Busca registro específico por ID
     * - Retorna 404 se não encontrar
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getDataById(@PathVariable Integer id) {
        Optional<Map<String, Object>> item = dataStore.stream()
            .filter(data -> Objects.equals(data.get("id"), id))
            .findFirst();
            
        if (item.isPresent()) {
            return ResponseEntity.ok(item.get());
        } else {
            return ResponseEntity.notFound().build(); // HTTP 404
        }
    }

    /**
     * Endpoint: POST /api/data
     * FUNCIONAMENTO:
     * - @RequestBody converte JSON do POST em Map
     * - Adiciona novo registro com ID auto-incrementado
     * - Retorna HTTP 201 (Created) com o objeto criado
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createData(@RequestBody Map<String, Object> newData) {
        // Criar novo item com ID único
        Map<String, Object> item = new HashMap<>(newData);
        item.put("id", nextId++);
        item.put("ativo", true); // Default
        
        dataStore.add(item);
        
        return ResponseEntity.status(201).body(item); // HTTP 201 Created
    }

    /**
     * Endpoint: PUT /api/data/{id}
     * FUNCIONAMENTO:
     * - Atualiza registro existente
     * - Combina @PathVariable (ID) + @RequestBody (novos dados)
     * - Retorna 404 se não encontrar o registro
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateData(
            @PathVariable Integer id, 
            @RequestBody Map<String, Object> updatedData) {
        
        for (int i = 0; i < dataStore.size(); i++) {
            Map<String, Object> item = dataStore.get(i);
            if (Objects.equals(item.get("id"), id)) {
                // Manter o ID original
                updatedData.put("id", id);
                dataStore.set(i, updatedData);
                return ResponseEntity.ok(updatedData);
            }
        }
        
        return ResponseEntity.notFound().build(); // HTTP 404
    }

    /**
     * Endpoint: DELETE /api/data/{id}
     * FUNCIONAMENTO:
     * - Remove registro por ID
     * - Retorna HTTP 204 (No Content) se sucesso
     * - Retorna HTTP 404 se não encontrar
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteData(@PathVariable Integer id) {
        boolean removed = dataStore.removeIf(item -> Objects.equals(item.get("id"), id));
        
        if (removed) {
            return ResponseEntity.noContent().build(); // HTTP 204 No Content
        } else {
            return ResponseEntity.notFound().build(); // HTTP 404
        }
    }

    /**
     * Endpoint: GET /api/data/stats
     * FUNCIONAMENTO:
     * - Endpoint customizado para estatísticas
     * - Mostra contadores por tipo de dado
     * - Demonstra lógica de negócio mais complexa
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Contar total de registros
        stats.put("total", dataStore.size());
        
        // Contar por tipo
        Map<String, Long> countByType = new HashMap<>();
        for (Map<String, Object> item : dataStore) {
            String tipo = (String) item.get("tipo");
            countByType.put(tipo, countByType.getOrDefault(tipo, 0L) + 1);
        }
        stats.put("byType", countByType);
        
        // Contar ativos vs inativos
        long ativos = dataStore.stream()
            .mapToLong(item -> Boolean.TRUE.equals(item.get("ativo")) ? 1 : 0)
            .sum();
        stats.put("ativos", ativos);
        stats.put("inativos", dataStore.size() - ativos);
        
        return ResponseEntity.ok(stats);
    }
}