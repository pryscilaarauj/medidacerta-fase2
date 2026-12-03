package com.medidacerta.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "codigo_acesso")
public class CodigoAcesso {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medida_id", nullable = false)
    private Medida medida;

    @Column(nullable = false, unique = true, length = 12)
    private String codigo;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    @Column(name = "revogado_em")
    private LocalDateTime revogadoEm;

    protected CodigoAcesso() {
    }

    public CodigoAcesso(Medida medida, String codigo) {
        this.medida = medida;
        this.codigo = codigo;
    }

    public void revogar() {
        this.ativo = false;
        this.revogadoEm = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public Medida getMedida() { return medida; }
    public String getCodigo() { return codigo; }
    public boolean isAtivo() { return ativo; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getRevogadoEm() { return revogadoEm; }
}
