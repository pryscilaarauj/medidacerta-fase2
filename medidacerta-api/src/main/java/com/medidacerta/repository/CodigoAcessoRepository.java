package com.medidacerta.repository;

import com.medidacerta.domain.CodigoAcesso;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CodigoAcessoRepository extends JpaRepository<CodigoAcesso, UUID> {
    Optional<CodigoAcesso> findByCodigoAndAtivoTrue(String codigo);

    boolean existsByCodigo(String codigo);
}
