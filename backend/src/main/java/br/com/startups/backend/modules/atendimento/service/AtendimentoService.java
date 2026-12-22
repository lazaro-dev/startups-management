package br.com.startups.backend.modules.atendimento.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.com.startups.backend.common.crud.ChildCrudService;
import br.com.startups.backend.common.text.Texts;
import br.com.startups.backend.exceptions.BusinessException;
import br.com.startups.backend.modules.agenda.repository.AgendaRepository;
import br.com.startups.backend.modules.atendimento.dto.AtendimentoDTO;
import br.com.startups.backend.modules.atendimento.dto.AtendimentoRequestDTO;
import br.com.startups.backend.modules.atendimento.entity.Atendimento;
import br.com.startups.backend.modules.atendimento.entity.AtendimentoId;
import br.com.startups.backend.modules.atendimento.repository.AtendimentoRepository;
import br.com.startups.backend.modules.entidade.service.EntidadeFinder;
import br.com.startups.backend.modules.relacao.Papeis;
import br.com.startups.backend.modules.solicitacao.repository.SolicitacaoRepository;

@Service
public class AtendimentoService
        extends ChildCrudService<Atendimento, AtendimentoId, Integer, AtendimentoRequestDTO, AtendimentoDTO> {

    private static final int MAX_CODE = 99;

    private final AtendimentoRepository atendimentoRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final AgendaRepository agendaRepository;
    private final EntidadeFinder entidadeFinder;

    public AtendimentoService(
            AtendimentoRepository repository,
            SolicitacaoRepository solicitacaoRepository,
            AgendaRepository agendaRepository,
            EntidadeFinder entidadeFinder) {
        super(repository, MAX_CODE);
        this.atendimentoRepository = repository;
        this.solicitacaoRepository = solicitacaoRepository;
        this.agendaRepository = agendaRepository;
        this.entidadeFinder = entidadeFinder;
    }

    @Override
    protected String resourceName() {
        return "Atendimento";
    }

    @Override
    protected List<String> searchFields() {
        return List.of("solicitacao.description", "agenda.description", "analyst.description", "result");
    }

    @Override
    protected Map<String, String> filterFields() {
        return Map.of("requestCode", "id.requestCode", "agendaCode", "agenda.code", "analystCode", "analyst.code");
    }

    @Override
    protected Sort defaultSort() {
        return Sort.by(Sort.Direction.DESC, "date").and(Sort.by("id.requestCode", "id.code"));
    }

    @Override
    protected Integer requestParentId(AtendimentoRequestDTO request) {
        return request.requestCode();
    }

    @Override
    protected Integer parentIdOf(AtendimentoId id) {
        return id.requestCode();
    }

    @Override
    protected int nextCode(Integer requestCode) {
        return atendimentoRepository.nextCode(requestCode);
    }

    @Override
    protected AtendimentoId newId(Integer requestCode, int code) {
        return new AtendimentoId(requestCode, code);
    }

    @Override
    protected Atendimento newEntity(AtendimentoId id) {
        Atendimento atendimento = new Atendimento();
        atendimento.setId(id);
        atendimento.setSolicitacao(solicitacaoRepository.findById(id.requestCode()).orElseThrow(
                () -> new BusinessException("A solicitação %d não está cadastrada.".formatted(id.requestCode()))));
        return atendimento;
    }

    @Override
    protected void applyChanges(Atendimento atendimento, AtendimentoRequestDTO request) {
        atendimento.setAgenda(agendaRepository.findById(request.agendaCode())
                .orElseThrow(() -> new BusinessException("A agenda informada não está cadastrada.")));
        atendimento.setAnalyst(entidadeFinder.requireWithRole(request.analystCode(), Papeis.ANALISTA, "Analista"));
        atendimento.setResult(Texts.trimToNull(request.result()));
        atendimento.setDate(request.date() != null ? request.date()
                : atendimento.getDate() != null ? atendimento.getDate() : LocalDateTime.now());
    }

    @Override
    protected AtendimentoDTO toResponse(Atendimento atendimento) {
        return AtendimentoDTO.from(atendimento);
    }
}
