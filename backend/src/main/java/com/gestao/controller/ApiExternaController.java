package com.gestao.controller;

import com.gestao.model.Fornecedor;
import com.gestao.service.ApiExternaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/externa")
@CrossOrigin(origins = "*")
public class ApiExternaController {
    
    @Autowired
    private ApiExternaService apiExternaService;
    
    /**
     * Endpoint para consultar CEP usando API externa (ViaCEP)
     * Exemplo: GET /api/externa/cep/01310100
     */
    @GetMapping("/cep/{cep}")
    public Mono<ResponseEntity<Map<String, Object>>> consultarCep(@PathVariable String cep) {
        return apiExternaService.consultarCep(cep)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
    
    /**
     * Endpoint para atualizar endereço de fornecedor usando CEP
     * Exemplo: POST /api/externa/fornecedor/1/cep/01310100
     */
    @PostMapping("/fornecedor/{fornecedorId}/cep/{cep}")
    public Mono<ResponseEntity<Fornecedor>> atualizarEnderecoFornecedor(
            @PathVariable Long fornecedorId, 
            @PathVariable String cep) {
        return apiExternaService.atualizarEnderecoFornecedor(fornecedorId, cep)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}