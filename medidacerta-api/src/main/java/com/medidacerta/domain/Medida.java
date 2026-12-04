package com.medidacerta.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Entity
@Table(name = "medida")
public class Medida {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, precision = 5, scale = 1)
    private BigDecimal busto;

    @Column(nullable = false, precision = 5, scale = 1)
    private BigDecimal torax;

    @Column(nullable = false, precision = 5, scale = 1)
    private BigDecimal cintura;

    @Column(nullable = false, precision = 5, scale = 1)
    private BigDecimal quadril;

    @Column(nullable = false, precision = 5, scale = 1)
    private BigDecimal coxa;

    @Column(name = "numero_calcado", nullable = false)
    private Integer numeroCalcado;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm = LocalDateTime.now();

    @OneToMany(mappedBy = "medida", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CodigoAcesso> codigos = new ArrayList<>();

    protected Medida() {
    }

    public Medida(Usuario usuario, BigDecimal busto, BigDecimal torax, BigDecimal cintura,
                  BigDecimal quadril, BigDecimal coxa, Integer numeroCalcado) {
        this.usuario = usuario;
        atualizar(busto, torax, cintura, quadril, coxa, numeroCalcado);
    }

    public void atualizar(BigDecimal busto, BigDecimal torax, BigDecimal cintura,
                          BigDecimal quadril, BigDecimal coxa, Integer numeroCalcado) {
        this.busto = busto;
        this.torax = torax;
        this.cintura = cintura;
        this.quadril = quadril;
        this.coxa = coxa;
        this.numeroCalcado = numeroCalcado;
        this.atualizadoEm = LocalDateTime.now();
    }

    /** Revoga os códigos ativos e cria um novo código ativo. */
    public CodigoAcesso novoCodigo(String codigo) {
        codigos.stream().filter(CodigoAcesso::isAtivo).forEach(CodigoAcesso::revogar);
        CodigoAcesso novo = new CodigoAcesso(this, codigo);
        codigos.add(novo);
        return novo;
    }

    public Optional<CodigoAcesso> codigoAtivo() {
        return codigos.stream().filter(CodigoAcesso::isAtivo).findFirst();
    }

    public UUID getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public BigDecimal getBusto() { return busto; }
    public BigDecimal getTorax() { return torax; }
    public BigDecimal getCintura() { return cintura; }
    public BigDecimal getQuadril() { return quadril; }
    public BigDecimal getCoxa() { return coxa; }
    public Integer getNumeroCalcado() { return numeroCalcado; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public List<CodigoAcesso> getCodigos() { return codigos; }
}
