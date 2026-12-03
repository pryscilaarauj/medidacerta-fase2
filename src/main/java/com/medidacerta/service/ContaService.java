package com.medidacerta.service;

import com.medidacerta.domain.Usuario;
import com.medidacerta.repository.UsuarioRepository;
import com.medidacerta.web.NegocioException;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContaService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public ContaService(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    /** Exclui a conta e, em cascata, todas as medidas e códigos do usuário. */
    @Transactional
    public void excluir(UUID usuarioId, String senha) {
        Usuario u = usuarios.findById(usuarioId)
                .orElseThrow(() -> new NegocioException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));
        if (!encoder.matches(senha, u.getSenhaHash())) {
            throw new NegocioException(HttpStatus.FORBIDDEN, "Senha incorreta");
        }
        usuarios.delete(u);
    }
}
