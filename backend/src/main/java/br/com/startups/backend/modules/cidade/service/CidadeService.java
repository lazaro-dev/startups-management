package br.com.startups.backend.modules.cidade.service;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.com.startups.backend.common.crud.ChildCrudService;
import br.com.startups.backend.exceptions.BusinessException;
import br.com.startups.backend.modules.cidade.dto.CidadeDTO;
import br.com.startups.backend.modules.cidade.dto.CidadeRequestDTO;
import br.com.startups.backend.modules.cidade.entity.Cidade;
import br.com.startups.backend.modules.cidade.entity.CidadeId;
import br.com.startups.backend.modules.cidade.repository.CidadeRepository;
import br.com.startups.backend.modules.estado.repository.EstadoRepository;

@Service
public class CidadeService
        extends ChildCrudService<Cidade, CidadeId, String, CidadeRequestDTO, CidadeDTO> {

    private static final int MAX_CODE = 9999;

    private final CidadeRepository cidadeRepository;
    private final EstadoRepository estadoRepository;

    public CidadeService(CidadeRepository repository, EstadoRepository estadoRepository) {
        super(repository, MAX_CODE);
        this.cidadeRepository = repository;
        this.estadoRepository = estadoRepository;
    }

    @Override
    protected String resourceName() {
        return "Cidade";
    }

    @Override
    protected List<String> searchFields() {
        return List.of("id.uf", "description");
    }

    @Override
    protected Map<String, String> filterFields() {
        return Map.of("uf", "id.uf");
    }

    @Override
    protected Sort defaultSort() {
        return Sort.by("id.uf", "description", "id.code");
    }

    @Override
    protected String requestParentId(CidadeRequestDTO request) {
        return request.uf().toUpperCase(Locale.ROOT);
    }

    @Override
    protected String parentIdOf(CidadeId id) {
        return id.uf();
    }

    @Override
    protected int nextCode(String uf) {
        return cidadeRepository.nextCode(uf);
    }

    @Override
    protected CidadeId newId(String uf, int code) {
        return new CidadeId(uf, code);
    }

    @Override
    protected Cidade newEntity(CidadeId id) {
        Cidade cidade = new Cidade();
        cidade.setId(id);
        cidade.setEstado(estadoRepository.findById(id.uf())
                .orElseThrow(() -> new BusinessException("O estado informado não está cadastrado.")));
        return cidade;
    }

    @Override
    protected void applyChanges(Cidade cidade, CidadeRequestDTO request) {
        cidade.setDescription(request.description().trim());
    }

    @Override
    protected CidadeDTO toResponse(Cidade cidade) {
        return CidadeDTO.from(cidade);
    }
}
