package com.example.demo.shared.repositories;

import com.example.demo.shared.entities.SagaEventoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SagaEventoRepository extends JpaRepository<SagaEventoEntity, UUID> {
}
