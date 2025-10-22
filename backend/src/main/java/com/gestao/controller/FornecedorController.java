package com.gestao.controller;

import com.gestao.model.Fornecedor;
import com.gestao.repository.FornecedorRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fornecedores")
@CrossOrigin(origins = "*")
public class FornecedorController {
    
    @Autowired
    private FornecedorRepository fornecedorRepository;
    
    @GetMapping
    public ResponseEntity<List<Fornecedor>> listarTodos() {
        List<Fornecedor> fornecedores = fornecedorRepository.findAll();
        return ResponseEntity.ok(fornecedores);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Fornecedor> buscarPorId(@PathVariable Long id) {
        return fornecedorRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/cnpj/{cnpj}")
    public ResponseEntity<Fornecedor> buscarPorCnpj(@PathVariable String cnpj) {
        return fornecedorRepository.findByCnpj(cnpj)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Fornecedor>> buscarPorStatus(@PathVariable String status) {
        return ResponseEntity.ok(fornecedorRepository.findByStatus(status));
    }
    
    @GetMapping("/buscar")
    public ResponseEntity<List<Fornecedor>> buscarPorNome(@RequestParam String nome) {
        return ResponseEntity.ok(fornecedorRepository.findByNomeContainingIgnoreCase(nome));
    }
    
    @PostMapping
    public ResponseEntity<Fornecedor> criar(@Valid @RequestBody Fornecedor fornecedor) {
        try {
            Fornecedor novoFornecedor = fornecedorRepository.save(fornecedor);
            return ResponseEntity.status(HttpStatus.CREATED).body(novoFornecedor);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Fornecedor> atualizar(@PathVariable Long id, @Valid @RequestBody Fornecedor fornecedorAtualizado) {
        return fornecedorRepository.findById(id)
                .map(fornecedor -> {
                    fornecedor.setNome(fornecedorAtualizado.getNome());
                    fornecedor.setCnpj(fornecedorAtualizado.getCnpj());
                    fornecedor.setEmail(fornecedorAtualizado.getEmail());
                    fornecedor.setTelefone(fornecedorAtualizado.getTelefone());
                    fornecedor.setEndereco(fornecedorAtualizado.getEndereco());
                    fornecedor.setCidade(fornecedorAtualizado.getCidade());
                    fornecedor.setEstado(fornecedorAtualizado.getEstado());
                    fornecedor.setCep(fornecedorAtualizado.getCep());
                    fornecedor.setObservacoes(fornecedorAtualizado.getObservacoes());
                    fornecedor.setCategoria(fornecedorAtualizado.getCategoria());
                    fornecedor.setStatus(fornecedorAtualizado.getStatus());
                    fornecedor.setAvaliacaoMedia(fornecedorAtualizado.getAvaliacaoMedia());
                    return ResponseEntity.ok(fornecedorRepository.save(fornecedor));
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletar(@PathVariable Long id) {
        return fornecedorRepository.findById(id)
                .map(fornecedor -> {
                    fornecedorRepository.delete(fornecedor);
                    Map<String, String> response = new HashMap<>();
                    response.put("message", "Fornecedor deletado com sucesso");
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/estatisticas")
    public ResponseEntity<Map<String, Object>> estatisticas() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", fornecedorRepository.count());
        stats.put("ativos", fornecedorRepository.findByStatus("ATIVO").size());
        stats.put("inativos", fornecedorRepository.findByStatus("INATIVO").size());
        return ResponseEntity.ok(stats);
    }
}



