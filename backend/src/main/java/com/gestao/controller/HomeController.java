package com.gestao.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class HomeController {
    
    @GetMapping
    public Map<String, Object> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "🚀 API de Gestão de Compras e Fornecedores");
        response.put("version", "1.0.0");
        response.put("status", "online");
        response.put("timestamp", LocalDateTime.now());
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("Fornecedores", "/api/fornecedores");
        endpoints.put("Produtos", "/api/produtos");
        endpoints.put("Requisições", "/api/requisicoes");
        endpoints.put("Orçamentos", "/api/orcamentos");
        endpoints.put("Pedidos", "/api/pedidos");
        endpoints.put("API Externa (CEP)", "/api/externa/cep/{cep}");
        
        response.put("endpoints", endpoints);
        
        Map<String, String> database = new HashMap<>();
        database.put("type", "SQLite");
        database.put("file", "gestao_compras.db");
        database.put("status", "conectado");
        
        response.put("database", database);
        
        return response;
    }
    
    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", LocalDateTime.now());
        return response;
    }
}



