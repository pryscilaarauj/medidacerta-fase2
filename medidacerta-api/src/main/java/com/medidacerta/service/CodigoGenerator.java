package com.medidacerta.service;

import com.medidacerta.repository.CodigoAcessoRepository;
import java.security.SecureRandom;
import org.springframework.stereotype.Component;

/** Gera códigos de acesso aleatórios de 12 caracteres (sem caracteres ambíguos como 0, O, 1, I). */
@Component
public class CodigoGenerator {

    static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    static final int TAMANHO = 12;

    private final SecureRandom random = new SecureRandom();
    private final CodigoAcessoRepository codigos;

    public CodigoGenerator(CodigoAcessoRepository codigos) {
        this.codigos = codigos;
    }

    public String gerar() {
        String codigo;
        do {
            StringBuilder sb = new StringBuilder(TAMANHO);
            for (int i = 0; i < TAMANHO; i++) {
                sb.append(ALFABETO.charAt(random.nextInt(ALFABETO.length())));
            }
            codigo = sb.toString();
        } while (codigos.existsByCodigo(codigo));
        return codigo;
    }
}
