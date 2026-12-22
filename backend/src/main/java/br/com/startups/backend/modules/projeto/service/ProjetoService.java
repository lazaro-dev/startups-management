package br.com.startups.backend.modules.projeto.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.com.startups.backend.common.crud.ChildCrudService;
import br.com.startups.backend.common.text.Texts;
import br.com.startups.backend.modules.entidade.service.EntidadeFinder;
import br.com.startups.backend.modules.projeto.dto.ProjetoDTO;
import br.com.startups.backend.modules.projeto.dto.ProjetoRequestDTO;
import br.com.startups.backend.modules.projeto.entity.Projeto;
import br.com.startups.backend.modules.projeto.entity.ProjetoId;
import br.com.startups.backend.modules.projeto.repository.ProjetoRepository;
import br.com.startups.backend.modules.relacao.Papeis;

@Service
public class ProjetoService extends ChildCrudService<Projeto, ProjetoId, Integer, ProjetoRequestDTO, ProjetoDTO> {

    private static final int MAX_CODE = 999;

    private final ProjetoRepository projetoRepository;
    private final EntidadeFinder entidadeFinder;

    public ProjetoService(ProjetoRepository repository, EntidadeFinder entidadeFinder) {
        super(repository, MAX_CODE);
        this.projetoRepository = repository;
        this.entidadeFinder = entidadeFinder;
    }

    @Override
    protected String resourceName() {
        return "Projeto";
    }

    @Override
    protected List<String> searchFields() {
        return List.of("startup.description", "description");
    }

    /** {@code phaseCode} filtra pela fase atual, um campo calculado. */
    @Override
    protected Map<String, String> filterFields() {
        return Map.of(
                "startupCode", "id.startupCode",
                "phaseCode", "currentPhaseCode",
                "segmentCode", "startup.segmento.code");
    }

    @Override
    protected Sort defaultSort() {
        return Sort.by("startup.description", "id.startupCode", "id.code");
    }

    @Override
    protected Integer requestParentId(ProjetoRequestDTO request) {
        return request.startupCode();
    }

    @Override
    protected Integer parentIdOf(ProjetoId id) {
        return id.startupCode();
    }

    @Override
    protected int nextCode(Integer startupCode) {
        return projetoRepository.nextCode(startupCode);
    }

    @Override
    protected ProjetoId newId(Integer startupCode, int code) {
        return new ProjetoId(startupCode, code);
    }

    /** O dono do projeto precisa ter o papel Startup ativo (RE = 02 no modelo). */
    @Override
    protected Projeto newEntity(ProjetoId id) {
        Projeto projeto = new Projeto();
        projeto.setId(id);
        projeto.setStartup(entidadeFinder.requireWithRole(id.startupCode(), Papeis.STARTUP, "Startup"));
        return projeto;
    }

    @Override
    protected void applyChanges(Projeto projeto, ProjetoRequestDTO request) {
        projeto.setDescription(request.description().trim());
        projeto.setDate(request.date() != null ? request.date()
                : projeto.getDate() != null ? projeto.getDate() : LocalDate.now());
        projeto.setNotes(Texts.trimToNull(request.notes()));
    }

    @Override
    protected ProjetoDTO toResponse(Projeto projeto) {
        return ProjetoDTO.from(projeto);
    }
}
