package com.medidacerta;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class MedidaCertaApiTests {

    private static final String MEDIDAS =
            "{\"busto\":92,\"torax\":88,\"cintura\":74,\"quadril\":100,\"coxa\":58,\"numeroCalcado\":37}";
    private static final String SENHA = "senha12345";

    @Autowired
    private MockMvc mvc;

    private String novoEmail() {
        return "usuario-" + UUID.randomUUID() + "@teste.com";
    }

    private void cadastrar(String email) throws Exception {
        mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Maria Souza\",\"email\":\"" + email + "\",\"senha\":\"" + SENHA + "\"}"))
                .andExpect(status().isCreated());
    }

    private String logar(String email) throws Exception {
        String corpo = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"" + SENHA + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.token");
    }

    private String cadastrarELogar() throws Exception {
        String email = novoEmail();
        cadastrar(email);
        return logar(email);
    }

    private String criarMedidas(String token) throws Exception {
        String corpo = mvc.perform(post("/api/medidas").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(MEDIDAS))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.codigo");
    }

    @Test
    void fluxoCompletoDoConsumidorEDoLojista() throws Exception {
        String token = cadastrarELogar();
        String codigo = criarMedidas(token);
        assertEquals(12, codigo.length());

        // lojista consulta pela API pública: só medidas, sem dados pessoais
        mvc.perform(get("/api/v1/medidas/" + codigo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.busto").exists())
                .andExpect(jsonPath("$.numeroCalcado").value(37))
                .andExpect(jsonPath("$.nome").doesNotExist())
                .andExpect(jsonPath("$.email").doesNotExist());

        // regenerar revoga o código antigo
        String corpo = mvc.perform(post("/api/medidas/codigo/regenerar").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String novo = JsonPath.read(corpo, "$.codigo");
        assertNotEquals(codigo, novo);
        mvc.perform(get("/api/v1/medidas/" + codigo)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/medidas/" + novo)).andExpect(status().isOk());

        // excluir medidas invalida o código
        mvc.perform(delete("/api/medidas").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/medidas/" + novo)).andExpect(status().isNotFound());
        mvc.perform(get("/api/medidas/minha").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void editarMedidasMantemOMesmoCodigo() throws Exception {
        String token = cadastrarELogar();
        String codigo = criarMedidas(token);
        String novas = "{\"busto\":95,\"torax\":90,\"cintura\":76,\"quadril\":102,\"coxa\":60,\"numeroCalcado\":38}";
        mvc.perform(put("/api/medidas").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(novas))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroCalcado").value(38))
                .andExpect(jsonPath("$.codigo").value(codigo));
    }

    @Test
    void naoPermiteDuasVezesAsMedidasDoMesmoUsuario() throws Exception {
        String token = cadastrarELogar();
        criarMedidas(token);
        mvc.perform(post("/api/medidas").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(MEDIDAS))
                .andExpect(status().isConflict());
    }

    @Test
    void emailDuplicadoRetorna409() throws Exception {
        String email = novoEmail();
        cadastrar(email);
        mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Outra\",\"email\":\"" + email + "\",\"senha\":\"" + SENHA + "\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void cadastroComSenhaCurtaRetorna400() throws Exception {
        mvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Ana\",\"email\":\"" + novoEmail() + "\",\"senha\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.senha").exists());
    }

    @Test
    void loginInvalidoRetorna401ComMensagemGenerica() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"naoexiste@teste.com\",\"senha\":\"qualquer123\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("E-mail ou senha incorretos"));
    }

    @Test
    void medidasForaDaFaixaRetornam400() throws Exception {
        String token = cadastrarELogar();
        String invalidas = "{\"busto\":5,\"torax\":88,\"cintura\":74,\"quadril\":100,\"coxa\":58,\"numeroCalcado\":37}";
        mvc.perform(post("/api/medidas").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(invalidas))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.busto").exists());
    }

    @Test
    void rotasProtegidasExigemLogin() throws Exception {
        mvc.perform(get("/api/medidas/minha")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/medidas").contentType(MediaType.APPLICATION_JSON).content(MEDIDAS))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void codigoComFormatoInvalidoRetorna400EInexistenteRetorna404() throws Exception {
        mvc.perform(get("/api/v1/medidas/abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/medidas/AAAAAAAAAAAA")).andExpect(status().isNotFound());
    }

    @Test
    void excluirContaExigeSenhaERemoveOsDados() throws Exception {
        String email = novoEmail();
        cadastrar(email);
        String token = logar(email);
        String codigo = criarMedidas(token);

        mvc.perform(post("/api/conta/excluir").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"senha\":\"errada12345\"}"))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/conta/excluir").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"senha\":\"" + SENHA + "\"}"))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/v1/medidas/" + codigo)).andExpect(status().isNotFound());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"" + SENHA + "\"}"))
                .andExpect(status().isUnauthorized());
    }
}
