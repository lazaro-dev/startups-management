package br.com.startups.backend.modules.email.service;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import br.com.startups.backend.common.crud.ChildCrudService;
import br.com.startups.backend.exceptions.ConflictException;
import br.com.startups.backend.modules.email.dto.EmailDTO;
import br.com.startups.backend.modules.email.dto.EmailRequestDTO;
import br.com.startups.backend.modules.email.entity.Email;
import br.com.startups.backend.modules.email.entity.EmailId;
import br.com.startups.backend.modules.email.repository.EmailRepository;
import br.com.startups.backend.modules.entidade.service.EntidadeFinder;

@Service
public class EmailService extends ChildCrudService<Email, EmailId, Integer, EmailRequestDTO, EmailDTO> {

    private static final int MAX_CODE = 99;

    private final EmailRepository emailRepository;
    private final EntidadeFinder entidadeFinder;

    public EmailService(EmailRepository repository, EntidadeFinder entidadeFinder) {
        super(repository, MAX_CODE);
        this.emailRepository = repository;
        this.entidadeFinder = entidadeFinder;
    }

    @Override
    protected String resourceName() {
        return "E-mail";
    }

    @Override
    protected List<String> searchFields() {
        return List.of("entidade.description", "address");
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
    protected Integer requestParentId(EmailRequestDTO request) {
        return request.entityCode();
    }

    @Override
    protected Integer parentIdOf(EmailId id) {
        return id.entityCode();
    }

    @Override
    protected int nextCode(Integer entityCode) {
        return emailRepository.nextCode(entityCode);
    }

    /** Dois dígitos, como na carga do modelo ("01", "02"). */
    @Override
    protected EmailId newId(Integer entityCode, int code) {
        return new EmailId(entityCode, "%02d".formatted(code));
    }

    @Override
    protected Email newEntity(EmailId id) {
        Email email = new Email();
        email.setId(id);
        email.setEntidade(entidadeFinder.require(id.entityCode()));
        return email;
    }

    @Override
    protected void applyChanges(Email email, EmailRequestDTO request) {
        String address = request.address().trim().toLowerCase(Locale.ROOT);

        if (emailRepository.existsDuplicate(email.getId().entityCode(), address, email.getId().code())) {
            throw new ConflictException("Esta entidade já tem o e-mail %s.".formatted(address));
        }

        email.setAddress(address);
    }

    @Override
    protected EmailDTO toResponse(Email email) {
        return EmailDTO.from(email);
    }
}
