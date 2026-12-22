package br.com.startups.backend.modules.solicitacao.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import br.com.startups.backend.common.lookup.LookupService;
import br.com.startups.backend.common.text.Texts;
import br.com.startups.backend.exceptions.BusinessException;
import br.com.startups.backend.modules.projeto.entity.ProjetoId;
import br.com.startups.backend.modules.projeto.repository.ProjetoRepository;
import br.com.startups.backend.modules.solicitacao.dto.SolicitacaoDTO;
import br.com.startups.backend.modules.solicitacao.dto.SolicitacaoRequestDTO;
import br.com.startups.backend.modules.solicitacao.entity.Solicitacao;
import br.com.startups.backend.modules.solicitacao.repository.SolicitacaoRepository;

@Service
public class SolicitacaoService extends LookupService<Solicitacao, SolicitacaoRequestDTO, SolicitacaoDTO> {

    private static final int MAX_CODE = 99999;

    private final ProjetoRepository projetoRepository;

    public SolicitacaoService(SolicitacaoRepository repository, ProjetoRepository projetoRepository) {
        super(repository, "Solicitação", MAX_CODE, Solicitacao::new);
        this.projetoRepository = projetoRepository;
    }

    @Override
    protected List<String> searchFields() {
        return List.of("code", "description", "projeto.description", "projeto.startup.description");
    }

    @Override
    protected Map<String, String> filterFields() {
        return Map.of("startupCode", "projeto.id.startupCode", "projectCode", "projeto.id.code");
    }

    /** {@code ?status=pendente} ou {@code atendida}, pelo campo calculado de atendimentos. */
    @Override
    protected Specification<Solicitacao> customFilter(Map<String, String> params) {
        String status = params.getOrDefault("status", "").trim().toLowerCase(Locale.ROOT);

        return switch (status) {
            case "" -> null;
            case "pendente" -> (root, query, builder) -> builder.equal(root.get("attendanceCount"), 0);
            case "atendida" -> (root, query, builder) -> builder.greaterThan(root.get("attendanceCount"), 0);
            default -> throw new BusinessException("O status deve ser pendente ou atendida.");
        };
    }

    @Override
    protected Sort defaultSort() {
        return Sort.by(Sort.Direction.DESC, "date", "code");
    }

    @Override
    protected void applyChanges(Solicitacao solicitacao, SolicitacaoRequestDTO request) {
        ProjetoId projetoId = new ProjetoId(request.startupCode(), request.projectCode());

        super.applyChanges(solicitacao, request);
        solicitacao.setProjeto(projetoRepository.findById(projetoId).orElseThrow(
                () -> new BusinessException("O projeto %s não está cadastrado.".formatted(projetoId))));
        solicitacao.setDate(request.date() != null ? request.date()
                : solicitacao.getDate() != null ? solicitacao.getDate() : LocalDateTime.now());
        solicitacao.setNotes(Texts.trimToNull(request.notes()));
    }

    @Override
    protected SolicitacaoDTO toResponse(Solicitacao solicitacao) {
        return SolicitacaoDTO.from(solicitacao);
    }
}
