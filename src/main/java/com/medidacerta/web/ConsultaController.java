package com.medidacerta.web;

import com.medidacerta.dto.Dtos.MedidaPublica;
import com.medidacerta.service.MedidaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/medidas")
@Tag(name = "API para lojistas (pública)")
public class ConsultaController {

    private final MedidaService medidas;

    public ConsultaController(MedidaService medidas) {
        this.medidas = medidas;
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Consulta as medidas de um cliente pelo código de acesso",
            description = "Retorna somente as medidas (sem dados pessoais). 404 para código inexistente ou revogado; 400 para formato inválido.")
    public MedidaPublica consultar(@PathVariable String codigo) {
        return medidas.consultarPorCodigo(codigo);
    }
}
