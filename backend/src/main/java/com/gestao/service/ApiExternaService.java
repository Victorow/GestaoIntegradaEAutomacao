package com.gestao.service;

import com.gestao.model.Fornecedor;
import com.gestao.repository.FornecedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class ApiExternaService {
    
    private final WebClient webClient;
    
    @Autowired
    private FornecedorRepository fornecedorRepository;
    
    public ApiExternaService() {
        this.webClient = WebClient.builder()
                .baseUrl("https://viacep.com.br/ws/")
                .build();
    }
    
    /**
     * Consulta CEP na API ViaCEP e retorna os dados do endereço
     */
    public Mono<Map<String, Object>> consultarCep(String cep) {
        return webClient.get()
                .uri(cep + "/json/")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {});
    }
    
    /**
     * Consulta CEP e atualiza o endereço de um fornecedor
     */
    public Mono<Fornecedor> atualizarEnderecoFornecedor(Long fornecedorId, String cep) {
        return Mono.justOrEmpty(fornecedorRepository.findById(fornecedorId).orElse(null))
            .flatMap(fornecedor -> consultarCep(cep)
                .flatMap(dados -> {
                    fornecedor.setCep(cep);
                    fornecedor.setEndereco((String) dados.get("logradouro"));
                    fornecedor.setCidade((String) dados.get("localidade"));
                    fornecedor.setEstado((String) dados.get("uf"));
                    return Mono.just(fornecedorRepository.save(fornecedor));
                })
            );
    }
}