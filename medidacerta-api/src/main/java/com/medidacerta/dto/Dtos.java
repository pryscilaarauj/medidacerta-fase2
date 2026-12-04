package com.medidacerta.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/** Objetos de entrada e saída da API. */
public final class Dtos {

    private Dtos() {
    }

    public record CadastroRequest(
            @NotBlank(message = "Informe o nome") @Size(max = 100, message = "Nome muito longo") String nome,
            @NotBlank(message = "Informe o e-mail") @Email(message = "E-mail inválido") @Size(max = 150) String email,
            @NotBlank(message = "Informe a senha") @Size(min = 8, max = 72, message = "A senha deve ter de 8 a 72 caracteres") String senha) {
    }

    public record LoginRequest(
            @NotBlank(message = "Informe o e-mail") String email,
            @NotBlank(message = "Informe a senha") String senha) {
    }

    public record UsuarioResposta(UUID id, String nome, String email) {
    }

    public record LoginResposta(String token, String nome) {
    }

    public record MedidaRequest(
            @NotNull(message = "Informe o busto") @DecimalMin(value = "10.0", message = "Busto entre 10 e 250 cm") @DecimalMax(value = "250.0", message = "Busto entre 10 e 250 cm") BigDecimal busto,
            @NotNull(message = "Informe o tórax") @DecimalMin(value = "10.0", message = "Tórax entre 10 e 250 cm") @DecimalMax(value = "250.0", message = "Tórax entre 10 e 250 cm") BigDecimal torax,
            @NotNull(message = "Informe a cintura") @DecimalMin(value = "10.0", message = "Cintura entre 10 e 250 cm") @DecimalMax(value = "250.0", message = "Cintura entre 10 e 250 cm") BigDecimal cintura,
            @NotNull(message = "Informe o quadril") @DecimalMin(value = "10.0", message = "Quadril entre 10 e 250 cm") @DecimalMax(value = "250.0", message = "Quadril entre 10 e 250 cm") BigDecimal quadril,
            @NotNull(message = "Informe a coxa") @DecimalMin(value = "10.0", message = "Coxa entre 10 e 250 cm") @DecimalMax(value = "250.0", message = "Coxa entre 10 e 250 cm") BigDecimal coxa,
            @NotNull(message = "Informe o número do calçado") @Min(value = 15, message = "Calçado entre 15 e 60") @Max(value = 60, message = "Calçado entre 15 e 60") Integer numeroCalcado) {
    }

    /** Resposta ao dono das medidas (inclui o código de acesso). */
    public record MedidaResposta(
            UUID id,
            BigDecimal busto,
            BigDecimal torax,
            BigDecimal cintura,
            BigDecimal quadril,
            BigDecimal coxa,
            Integer numeroCalcado,
            LocalDateTime atualizadoEm,
            String codigo) {
    }

    /** Resposta pública para lojistas: somente as medidas, sem dados pessoais. */
    public record MedidaPublica(
            BigDecimal busto,
            BigDecimal torax,
            BigDecimal cintura,
            BigDecimal quadril,
            BigDecimal coxa,
            Integer numeroCalcado) {
    }

    public record ExclusaoContaRequest(@NotBlank(message = "Informe a senha") String senha) {
    }
}
