package br.com.startups.backend.modules.contato.service;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.com.startups.backend.common.crud.ChildCrudService;
import br.com.startups.backend.common.text.Texts;
import br.com.startups.backend.exceptions.BusinessException;
import br.com.startups.backend.modules.contato.dto.ContatoDTO;
import br.com.startups.backend.modules.contato.dto.ContatoRequestDTO;
import br.com.startups.backend.modules.contato.entity.Contato;
import br.com.startups.backend.modules.contato.entity.ContatoId;
import br.com.startups.backend.modules.contato.repository.ContatoRepository;
import br.com.startups.backend.modules.endereco.entity.EnderecoId;
import br.com.startups.backend.modules.endereco.repository.EnderecoRepository;

@Service
public class ContatoService
        extends ChildCrudService<Contato, ContatoId, EnderecoId, ContatoRequestDTO, ContatoDTO> {

    private static final int MAX_CODE = 99;

    private final ContatoRepository contatoRepository;
    private final EnderecoRepository enderecoRepository;

    public ContatoService(ContatoRepository repository, EnderecoRepository enderecoRepository) {
        super(repository, MAX_CODE);
        this.contatoRepository = repository;
        this.enderecoRepository = enderecoRepository;
    }

    @Override
    protected String resourceName() {
        return "Contato";
    }

    @Override
    protected List<String> searchFields() {
        return List.of("endereco.entidade.description", "endereco.description", "description", "number");
    }

    @Override
    protected Map<String, String> filterFields() {
        return Map.of("entityCode", "id.entityCode", "addressCode", "id.addressCode");
    }

    @Override
    protected Sort defaultSort() {
        return Sort.by("endereco.entidade.description", "id.entityCode", "id.addressCode", "id.code");
    }

    /** O telefone aparece com máscara na tela, mas é gravado só com os dígitos. */
    @Override
    protected String normalizeSearch(String term) {
        return term.trim().matches("[\\d()\\s-]*\\d{4}-\\d{4}[\\d()\\s-]*") ? Texts.digits(term) : term;
    }

    @Override
    protected EnderecoId requestParentId(ContatoRequestDTO request) {
        return new EnderecoId(request.entityCode(), request.addressCode());
    }

    @Override
    protected EnderecoId parentIdOf(ContatoId id) {
        return id.enderecoId();
    }

    @Override
    protected int nextCode(EnderecoId enderecoId) {
        return contatoRepository.nextCode(enderecoId.entityCode(), enderecoId.code());
    }

    @Override
    protected ContatoId newId(EnderecoId enderecoId, int code) {
        return new ContatoId(enderecoId.entityCode(), enderecoId.code(), code);
    }

    @Override
    protected Contato newEntity(ContatoId id) {
        Contato contato = new Contato();
        contato.setId(id);
        contato.setEndereco(enderecoRepository.findById(id.enderecoId())
                .orElseThrow(() -> new BusinessException("O endereço informado não está cadastrado para a entidade.")));
        return contato;
    }

    @Override
    protected void applyChanges(Contato contato, ContatoRequestDTO request) {
        contato.setDescription(request.description().trim());
        contato.setNumber(Texts.digits(request.number()));
        contato.setType(request.type().toUpperCase(Locale.ROOT));
        contato.setObs(Texts.trimToNull(request.obs()));
        contato.setNotes(Texts.trimToNull(request.notes()));
    }

    @Override
    protected ContatoDTO toResponse(Contato contato) {
        return ContatoDTO.from(contato);
    }
}
