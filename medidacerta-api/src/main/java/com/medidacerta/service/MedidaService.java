package com.medidacerta.service;

import com.medidacerta.domain.CodigoAcesso;
import com.medidacerta.domain.Medida;
import com.medidacerta.domain.Usuario;
import com.medidacerta.dto.Dtos.MedidaPublica;
import com.medidacerta.dto.Dtos.MedidaRequest;
import com.medidacerta.dto.Dtos.MedidaResposta;
import com.medidacerta.repository.CodigoAcessoRepository;
import com.medidacerta.repository.MedidaRepository;
import com.medidacerta.repository.UsuarioRepository;
import com.medidacerta.web.NegocioException;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MedidaService {

    private static final Pattern FORMATO_CODIGO = Pattern.compile("^[A-Z0-9]{12}$");

    private final UsuarioRepository usuarios;
    private final MedidaRepository medidas;
    private final CodigoAcessoRepository codigos;
    private final CodigoGenerator gerador;

    public MedidaService(UsuarioRepository usuarios, MedidaRepository medidas,
                         CodigoAcessoRepository codigos, CodigoGenerator gerador) {
        this.usuarios = usuarios;
        this.medidas = medidas;
        this.codigos = codigos;
        this.gerador = gerador;
    }

    @Transactional(readOnly = true)
    public MedidaResposta minha(UUID usuarioId) {
        return resposta(buscar(usuarioId));
    }

    @Transactional
    public MedidaResposta criar(UUID usuarioId, MedidaRequest req) {
        if (medidas.findFirstByUsuarioId(usuarioId).isPresent()) {
            throw new NegocioException(HttpStatus.CONFLICT,
                    "Você já possui medidas cadastradas. Edite ou exclua as atuais.");
        }
        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(() -> new NegocioException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));
        Medida medida = new Medida(usuario, req.busto(), req.torax(), req.cintura(),
                req.quadril(), req.coxa(), req.numeroCalcado());
        medida.novoCodigo(gerador.gerar());
        medidas.save(medida);
        return resposta(medida);
    }

    @Transactional
    public MedidaResposta atualizar(UUID usuarioId, MedidaRequest req) {
        Medida medida = buscar(usuarioId);
        medida.atualizar(req.busto(), req.torax(), req.cintura(), req.quadril(), req.coxa(), req.numeroCalcado());
        return resposta(medida);
    }

    @Transactional
    public void excluir(UUID usuarioId) {
        medidas.delete(buscar(usuarioId));
    }

    @Transactional
    public MedidaResposta regenerarCodigo(UUID usuarioId) {
        Medida medida = buscar(usuarioId);
        medida.novoCodigo(gerador.gerar());
        medidas.flush();
        return resposta(medida);
    }

    @Transactional(readOnly = true)
    public MedidaPublica consultarPorCodigo(String bruto) {
        String codigo = bruto == null ? "" : bruto.replace("-", "").replace(" ", "").toUpperCase();
        if (!FORMATO_CODIGO.matcher(codigo).matches()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Formato de código inválido");
        }
        CodigoAcesso c = codigos.findByCodigoAndAtivoTrue(codigo)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "Código inexistente ou revogado"));
        Medida m = c.getMedida();
        return new MedidaPublica(m.getBusto(), m.getTorax(), m.getCintura(), m.getQuadril(),
                m.getCoxa(), m.getNumeroCalcado());
    }

    private Medida buscar(UUID usuarioId) {
        return medidas.findFirstByUsuarioId(usuarioId)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "Você ainda não cadastrou medidas"));
    }

    private MedidaResposta resposta(Medida m) {
        String codigo = m.codigoAtivo().map(CodigoAcesso::getCodigo).orElse(null);
        return new MedidaResposta(m.getId(), m.getBusto(), m.getTorax(), m.getCintura(), m.getQuadril(),
                m.getCoxa(), m.getNumeroCalcado(), m.getAtualizadoEm(), codigo);
    }
}
