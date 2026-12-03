package com.medidacerta.repository;

import com.medidacerta.domain.Medida;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedidaRepository extends JpaRepository<Medida, UUID> {
    Optional<Medida> findFirstByUsuarioId(UUID usuarioId);
}
