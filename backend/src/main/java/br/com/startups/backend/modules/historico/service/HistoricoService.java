package br.com.startups.backend.modules.historico.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.com.startups.backend.common.crud.CrudService;
import br.com.startups.backend.common.text.Texts;
import br.com.startups.backend.exceptions.BusinessException;
import br.com.startups.backend.modules.entidade.service.EntidadeFinder;
import br.com.startups.backend.modules.fase.repository.FaseRepository;
import br.com.startups.backend.modules.historico.dto.HistoricoDTO;
import br.com.startups.backend.modules.historico.dto.HistoricoRequestDTO;
import br.com.startups.backend.modules.historico.entity.Historico;
import br.com.startups.backend.modules.historico.repository.HistoricoRepository;
import br.com.startups.backend.modules.projeto.entity.ProjetoId;
import br.com.startups.backend.modules.projeto.repository.ProjetoRepository;
import br.com.startups.backend.modules.relacao.Papeis;

@Service
public class HistoricoService extends CrudService<Historico, Integer, HistoricoRequestDTO, HistoricoDTO> {

    private static final int MAX_CODE = 99999;

    private final HistoricoRepository historicoRepository;
    private final ProjetoRepository projetoRepository;
    private final FaseRepository faseRepository;
    private final EntidadeFinder entidadeFinder;

    public HistoricoService(
            HistoricoRepository repository,
            ProjetoRepository projetoRepository,
            FaseRepository faseRepository,
            EntidadeFinder entidadeFinder) {
        super(repository);
        this.historicoRepository = repository;
        this.projetoRepository = projetoRepository;
        this.faseRepository = faseRepository;
        this.entidadeFinder = entidadeFinder;
    }

    @Override
    protected String resourceName() {
        return "Histórico";
    }

    @Override
    protected List<String> searchFields() {
        return List.of("projeto.startup.description", "projeto.description", "fase.description", "notes");
    }

    @Override
    protected Map<String, String> filterFields() {
        return Map.of(
                "startupCode", "projeto.id.startupCode",
                "projectCode", "projeto.id.code",
                "phaseCode", "fase.code");
    }

    /** Mais recentes primeiro. */
    @Override
    protected Sort defaultSort() {
        return Sort.by(Sort.Direction.DESC, "date", "code");
    }

    @Override
    protected Integer extractId(HistoricoRequestDTO request) {
        return null;
    }

    @Override
    protected Integer generateId(HistoricoRequestDTO request) {
        return requireWithinLimit(historicoRepository.nextCode(), MAX_CODE);
    }

    @Override
    protected Historico newEntity(Integer code) {
        Historico historico = new Historico();
        historico.setCode(code);
        return historico;
    }

    @Override
    protected void applyChanges(Historico historico, HistoricoRequestDTO request) {
        ProjetoId projetoId = new ProjetoId(request.startupCode(), request.projectCode());

        historico.setProjeto(projetoRepository.findById(projetoId).orElseThrow(
                () -> new BusinessException("O projeto %s não está cadastrado.".formatted(projetoId))));
        historico.setFase(faseRepository.findById(request.phaseCode()).orElseThrow(
                () -> new BusinessException("A fase informada não está cadastrada.")));
        historico.setDate(request.date() != null ? request.date()
                : historico.getDate() != null ? historico.getDate() : LocalDateTime.now());
        historico.setNotes(Texts.trimToNull(request.notes()));
        historico.setAnalyst(request.analystCode() == null ? null
                : entidadeFinder.requireWithRole(request.analystCode(), Papeis.ANALISTA, "Analista"));
    }

    @Override
    protected HistoricoDTO toResponse(Historico historico) {
        return HistoricoDTO.from(historico);
    }
}
