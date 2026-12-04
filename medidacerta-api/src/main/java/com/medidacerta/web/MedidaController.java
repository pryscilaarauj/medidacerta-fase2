package com.medidacerta.web;

import com.medidacerta.dto.Dtos.MedidaRequest;
import com.medidacerta.dto.Dtos.MedidaResposta;
import com.medidacerta.service.MedidaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/medidas")
@Tag(name = "Minhas medidas (requer login)")
public class MedidaController {

    private final MedidaService medidas;

    public MedidaController(MedidaService medidas) {
        this.medidas = medidas;
    }

    @GetMapping("/minha")
    public MedidaResposta minha(Authentication auth) {
        return medidas.minha(usuario(auth));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MedidaResposta criar(Authentication auth, @Valid @RequestBody MedidaRequest req) {
        return medidas.criar(usuario(auth), req);
    }

    @PutMapping
    public MedidaResposta atualizar(Authentication auth, @Valid @RequestBody MedidaRequest req) {
        return medidas.atualizar(usuario(auth), req);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(Authentication auth) {
        medidas.excluir(usuario(auth));
    }

    @PostMapping("/codigo/regenerar")
    public MedidaResposta regenerar(Authentication auth) {
        return medidas.regenerarCodigo(usuario(auth));
    }

    private UUID usuario(Authentication auth) {
        return UUID.fromString(auth.getName());
    }
}
