package br.com.startups.backend.modules.bairro.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.com.startups.backend.common.crud.ChildCrudService;
import br.com.startups.backend.exceptions.BusinessException;
import br.com.startups.backend.modules.bairro.dto.BairroDTO;
import br.com.startups.backend.modules.bairro.dto.BairroRequestDTO;
import br.com.startups.backend.modules.bairro.entity.Bairro;
import br.com.startups.backend.modules.bairro.entity.BairroId;
import br.com.startups.backend.modules.bairro.repository.BairroRepository;
import br.com.startups.backend.modules.cidade.entity.CidadeId;
import br.com.startups.backend.modules.cidade.repository.CidadeRepository;

@Service
public class BairroService
        extends ChildCrudService<Bairro, BairroId, CidadeId, BairroRequestDTO, BairroDTO> {

    private static final int MAX_CODE = 99999;

    private final BairroRepository bairroRepository;
    private final CidadeRepository cidadeRepository;

    public BairroService(BairroRepository repository, CidadeRepository cidadeRepository) {
        super(repository, MAX_CODE);
        this.bairroRepository = repository;
        this.cidadeRepository = cidadeRepository;
    }

    @Override
    protected String resourceName() {
        return "Bairro";
    }

    @Override
    protected List<String> searchFields() {
        return List.of("id.uf", "cidade.description", "description");
    }

    @Override
    protected Map<String, String> filterFields() {
        return Map.of("uf", "id.uf", "cityCode", "id.cityCode");
    }

    @Override
    protected Sort defaultSort() {
        return Sort.by("id.uf", "cidade.description", "description", "id.cityCode", "id.code");
    }

    @Override
    protected CidadeId requestParentId(BairroRequestDTO request) {
        return new CidadeId(request.uf(), request.cityCode());
    }

    @Override
    protected CidadeId parentIdOf(BairroId id) {
        return id.cidadeId();
    }

    @Override
    protected int nextCode(CidadeId cidadeId) {
        return bairroRepository.nextCode(cidadeId.uf(), cidadeId.code());
    }

    @Override
    protected BairroId newId(CidadeId cidadeId, int code) {
        return new BairroId(cidadeId.uf(), cidadeId.code(), code);
    }

    @Override
    protected Bairro newEntity(BairroId id) {
        Bairro bairro = new Bairro();
        bairro.setId(id);
        bairro.setCidade(cidadeRepository.findById(id.cidadeId())
                .orElseThrow(() -> new BusinessException("A cidade informada não está cadastrada.")));
        return bairro;
    }

    @Override
    protected void applyChanges(Bairro bairro, BairroRequestDTO request) {
        bairro.setDescription(request.description().trim());
    }

    @Override
    protected BairroDTO toResponse(Bairro bairro) {
        return BairroDTO.from(bairro);
    }
}
