package br.com.startups.backend.modules.logradouro.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.com.startups.backend.common.crud.CrudService;
import br.com.startups.backend.exceptions.BusinessException;
import br.com.startups.backend.modules.bairro.entity.BairroId;
import br.com.startups.backend.modules.bairro.repository.BairroRepository;
import br.com.startups.backend.modules.logradouro.dto.LogradouroDTO;
import br.com.startups.backend.modules.logradouro.dto.LogradouroRequestDTO;
import br.com.startups.backend.modules.logradouro.entity.Logradouro;
import br.com.startups.backend.modules.logradouro.repository.LogradouroRepository;
import br.com.startups.backend.modules.tipologradouro.repository.TipoLogradouroRepository;

@Service
public class LogradouroService
        extends CrudService<Logradouro, String, LogradouroRequestDTO, LogradouroDTO> {

    private final BairroRepository bairroRepository;
    private final TipoLogradouroRepository tipoRepository;

    public LogradouroService(
            LogradouroRepository repository,
            BairroRepository bairroRepository,
            TipoLogradouroRepository tipoRepository) {
        super(repository);
        this.bairroRepository = bairroRepository;
        this.tipoRepository = tipoRepository;
    }

    @Override
    protected String resourceName() {
        return "Logradouro";
    }

    @Override
    protected List<String> searchFields() {
        return List.of("cep", "description", "bairro.description", "bairro.cidade.description");
    }

    @Override
    protected Map<String, String> filterFields() {
        return Map.of(
                "uf", "bairro.id.uf",
                "cityCode", "bairro.id.cityCode",
                "districtCode", "bairro.id.code");
    }

    /** O CEP aparece com máscara na tela, mas é gravado só com os dígitos. */
    @Override
    protected String normalizeSearch(String term) {
        return term.trim().matches("[\\d-]+") ? normalizeId(term) : term;
    }

    @Override
    protected Sort defaultSort() {
        return Sort.by("description", "cep");
    }

    @Override
    protected String extractId(LogradouroRequestDTO request) {
        return request.cep();
    }

    @Override
    protected String normalizeId(String cep) {
        return cep.replace("-", "").trim();
    }

    @Override
    protected Logradouro newEntity(String cep) {
        Logradouro logradouro = new Logradouro();
        logradouro.setCep(cep);
        return logradouro;
    }

    @Override
    protected void applyChanges(Logradouro logradouro, LogradouroRequestDTO request) {
        BairroId bairroId = new BairroId(request.uf(), request.cityCode(), request.districtCode());

        logradouro.setDescription(request.description().trim());
        logradouro.setBairro(bairroRepository.findById(bairroId)
                .orElseThrow(() -> new BusinessException("O bairro informado não está cadastrado.")));
        logradouro.setTipo(tipoRepository.findById(request.typeCode())
                .orElseThrow(() -> new BusinessException("O tipo de logradouro não está cadastrado.")));
    }

    @Override
    protected LogradouroDTO toResponse(Logradouro logradouro) {
        return LogradouroDTO.from(logradouro);
    }
}
