package com.example.demo.boleto.adapters.out.bd;

import com.example.demo.boleto.adapters.out.bd.entities.PagamentoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PagamentoRepository extends JpaRepository<PagamentoEntity, UUID> {

    Optional<PagamentoEntity> findByIdempotencyKey(String idempotencyKey);

    boolean existsByBoletoCodigoNormalizado(String codigoNormalizado);
}