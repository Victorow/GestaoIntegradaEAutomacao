package com.gestao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GestaoComprasApplication {
    public static void main(String[] args) {
        SpringApplication.run(GestaoComprasApplication.class, args);
        System.out.println("🚀 API de Gestão de Compras rodando em http://localhost:8080");
        System.out.println("📊 Banco de dados SQLite configurado");
        System.out.println("✅ Sistema pronto para uso!");
    }
}



