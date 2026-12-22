package br.com.startups.backend.modules.endereco.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.com.startups.backend.common.crud.ChildCrudService;
import br.com.startups.backend.common.text.Texts;
import br.com.startups.backend.exceptions.BusinessException;
import br.com.startups.backend.modules.endereco.dto.EnderecoDTO;
import br.com.startups.backend.modules.endereco.dto.EnderecoRequestDTO;
import br.com.startups.backend.modules.endereco.entity.Endereco;
import br.com.startups.backend.modules.endereco.entity.EnderecoId;
import br.com.startups.backend.modules.endereco.repository.EnderecoRepository;
import br.com.startups.backend.modules.entidade.service.EntidadeFinder;
import br.com.startups.backend.modules.logradouro.repository.LogradouroRepository;

@Service
public class EnderecoService
        extends ChildCrudService<Endereco, EnderecoId, Integer, EnderecoRequestDTO, EnderecoDTO> {

    private static final int MAX_CODE = 9999;

    private final EnderecoRepository enderecoRepository;
    private final LogradouroRepository logradouroRepository;
    private final EntidadeFinder entidadeFinder;

    public EnderecoService(
            EnderecoRepository repository,
            LogradouroRepository logradouroRepository,
            EntidadeFinder entidadeFinder) {
        super(repository, MAX_CODE);
        this.enderecoRepository = repository;
        this.logradouroRepository = logradouroRepository;
        this.entidadeFinder = entidadeFinder;
    }

    @Override
    protected String resourceName() {
        return "Endereço";
    }

    @Override
    protected List<String> searchFields() {
        return List.of("entidade.description", "description", "logradouro.description", "logradouro.cep");
    }

    @Override
    protected Map<String, String> filterFields() {
        return Map.of("entityCode", "id.entityCode");
    }

    @Override
    protected Sort defaultSort() {
        return Sort.by("entidade.description", "id.entityCode", "id.code");
    }

    @Override
    protected String normalizeSearch(String term) {
        return term.trim().matches("\\d{5}-\\d{3}") ? Texts.digits(term) : term;
    }

    @Override
    protected Integer requestParentId(EnderecoRequestDTO request) {
        return request.entityCode();
    }

    @Override
    protected Integer parentIdOf(EnderecoId id) {
        return id.entityCode();
    }

    @Override
    protected int nextCode(Integer entityCode) {
        return enderecoRepository.nextCode(entityCode);
    }

    @Override
    protected EnderecoId newId(Integer entityCode, int code) {
        return new EnderecoId(entityCode, code);
    }

    @Override
    protected Endereco newEntity(EnderecoId id) {
        Endereco endereco = new Endereco();
        endereco.setId(id);
        endereco.setEntidade(entidadeFinder.require(id.entityCode()));
        return endereco;
    }

    @Override
    protected void applyChanges(Endereco endereco, EnderecoRequestDTO request) {
        String cep = Texts.digits(request.cep());

        endereco.setDescription(request.description().trim());
        endereco.setLogradouro(logradouroRepository.findById(cep).orElseThrow(
                () -> new BusinessException("O CEP %s não está cadastrado em Logradouros.".formatted(cep))));
        endereco.setNumber(Texts.trimToNull(request.number()));
        endereco.setComplement(Texts.trimToNull(request.complement()));
        endereco.setNotes(Texts.trimToNull(request.notes()));
    }

    @Override
    protected EnderecoDTO toResponse(Endereco endereco) {
        return EnderecoDTO.from(endereco);
    }
}
