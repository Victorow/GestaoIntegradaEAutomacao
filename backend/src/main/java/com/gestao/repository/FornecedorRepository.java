package com.gestao.repository;

import com.gestao.model.Fornecedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {
    Optional<Fornecedor> findByCnpj(String cnpj);
    List<Fornecedor> findByStatus(String status);
    List<Fornecedor> findByCategoria(String categoria);
    List<Fornecedor> findByNomeContainingIgnoreCase(String nome);
}



