package com.medidacerta.web;

import com.medidacerta.dto.Dtos.CadastroRequest;
import com.medidacerta.dto.Dtos.LoginRequest;
import com.medidacerta.dto.Dtos.LoginResposta;
import com.medidacerta.dto.Dtos.UsuarioResposta;
import com.medidacerta.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResposta cadastro(@Valid @RequestBody CadastroRequest req) {
        return auth.cadastrar(req);
    }

    @PostMapping("/login")
    public LoginResposta login(@Valid @RequestBody LoginRequest req) {
        return auth.login(req);
    }
}
