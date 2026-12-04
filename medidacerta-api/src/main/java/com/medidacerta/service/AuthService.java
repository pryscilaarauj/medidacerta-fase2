package com.medidacerta.service;

import com.medidacerta.domain.Usuario;
import com.medidacerta.dto.Dtos.CadastroRequest;
import com.medidacerta.dto.Dtos.LoginRequest;
import com.medidacerta.dto.Dtos.LoginResposta;
import com.medidacerta.dto.Dtos.UsuarioResposta;
import com.medidacerta.repository.UsuarioRepository;
import com.medidacerta.security.JwtService;
import com.medidacerta.web.NegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional
    public UsuarioResposta cadastrar(CadastroRequest req) {
        String email = req.email().trim().toLowerCase();
        if (usuarios.existsByEmail(email)) {
            throw new NegocioException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
        Usuario u = usuarios.save(new Usuario(req.nome().trim(), email, encoder.encode(req.senha())));
        return new UsuarioResposta(u.getId(), u.getNome(), u.getEmail());
    }

    @Transactional(readOnly = true)
    public LoginResposta login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        Usuario u = usuarios.findByEmail(email)
                .filter(x -> encoder.matches(req.senha(), x.getSenhaHash()))
                .orElseThrow(() -> new NegocioException(HttpStatus.UNAUTHORIZED, "E-mail ou senha incorretos"));
        return new LoginResposta(jwt.gerar(u.getId(), u.getNome()), u.getNome());
    }
}
