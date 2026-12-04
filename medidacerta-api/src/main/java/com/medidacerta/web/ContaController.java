package com.medidacerta.web;

import com.medidacerta.dto.Dtos.ExclusaoContaRequest;
import com.medidacerta.service.ContaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/conta")
@Tag(name = "Conta (requer login)")
public class ContaController {

    private final ContaService conta;

    public ContaController(ContaService conta) {
        this.conta = conta;
    }

    @PostMapping("/excluir")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(Authentication auth, @Valid @RequestBody ExclusaoContaRequest req) {
        conta.excluir(UUID.fromString(auth.getName()), req.senha());
    }
}
