package br.com.startups.backend.modules.entidade.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.startups.backend.common.lookup.LookupService;
import br.com.startups.backend.common.validation.Documents;
import br.com.startups.backend.exceptions.BusinessException;
import br.com.startups.backend.exceptions.ConflictException;
import br.com.startups.backend.exceptions.ResourceNotFoundException;
import br.com.startups.backend.modules.auth.security.UsuarioLogado;
import br.com.startups.backend.modules.auth.service.AuthService;
import br.com.startups.backend.modules.entidade.dto.EntidadeDTO;
import br.com.startups.backend.modules.entidade.dto.EntidadeRequestDTO;
import br.com.startups.backend.modules.entidade.entity.Entidade;
import br.com.startups.backend.modules.entidade.entity.EntidadeFoto;
import br.com.startups.backend.modules.entidade.entity.EntidadeRelacao;
import br.com.startups.backend.modules.entidade.repository.EntidadeFotoRepository;
import br.com.startups.backend.modules.entidade.repository.EntidadeRelacaoRepository;
import br.com.startups.backend.modules.entidade.repository.EntidadeRepository;
import br.com.startups.backend.modules.segmento.repository.SegmentoRepository;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

@Service
public class EntidadeService extends LookupService<Entidade, EntidadeRequestDTO, EntidadeDTO> {

    private static final int MAX_CODE = 99999;

    private final EntidadeRepository entidadeRepository;
    private final EntidadeFotoRepository fotoRepository;
    private final EntidadeRelacaoRepository relacaoRepository;
    private final SegmentoRepository segmentoRepository;
    private final PasswordEncoder passwordEncoder;

    public EntidadeService(
            EntidadeRepository repository,
            EntidadeFotoRepository fotoRepository,
            EntidadeRelacaoRepository relacaoRepository,
            SegmentoRepository segmentoRepository,
            PasswordEncoder passwordEncoder) {
        super(repository, "Entidade", MAX_CODE, Entidade::new);
        this.entidadeRepository = repository;
        this.fotoRepository = fotoRepository;
        this.relacaoRepository = relacaoRepository;
        this.segmentoRepository = segmentoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    protected List<String> searchFields() {
        return List.of("code", "description", "nickname", "corporateName", "cpf", "cnpj");
    }

    @Override
    protected Sort defaultSort() {
        return Sort.by("description", "code");
    }

    /** CPF e CNPJ aparecem com máscara na tela, mas são gravados sem ela. */
    @Override
    protected String normalizeSearch(String term) {
        String trimmed = term.trim();
        boolean maskedDocument = trimmed.matches("[0-9A-Za-z./-]*\\d[0-9A-Za-z./-]*") && trimmed.matches(".*[./-].*");

        return maskedDocument ? Documents.unmask(trimmed) : term;
    }

    /** {@code ?relation=3}: só as entidades com o papel ativo. Ex.: escolher o responsável por uma startup. */
    @Override
    protected Specification<Entidade> customFilter(Map<String, String> params) {
        String relation = params.get("relation");

        if (relation == null || relation.isBlank()) {
            return null;
        }

        Integer relationCode = parseCode(relation);

        return (root, query, builder) -> {
            Subquery<Integer> roles = query.subquery(Integer.class);
            Root<EntidadeRelacao> role = roles.from(EntidadeRelacao.class);

            roles.select(builder.literal(1)).where(
                    builder.equal(role.get("id").get("entityCode"), root.get("code")),
                    builder.equal(role.get("id").get("relationCode"), relationCode),
                    builder.isNull(role.get("cancelDate")));

            return builder.exists(roles);
        };
    }

    /** Grava quando e por quem (ENNCADT) a entidade foi cadastrada. */
    @Override
    protected Entidade newEntity(Integer code) {
        Entidade entidade = super.newEntity(code);
        entidade.setCreatedAt(LocalDateTime.now());
        entidade.setCreatedBy(UsuarioLogado.atual()
                .map(usuario -> entidadeRepository.getReferenceById(usuario.code()))
                .orElse(null));
        return entidade;
    }

    @Override
    protected void applyChanges(Entidade entidade, EntidadeRequestDTO request) {
        super.applyChanges(entidade, request);

        String type = request.type().toUpperCase(Locale.ROOT);
        boolean person = Entidade.PESSOA_FISICA.equals(type);

        entidade.setType(type);
        entidade.setNickname(trimToNull(request.nickname()));

        entidade.setCpf(person ? Documents.unmask(request.cpf()) : null);
        entidade.setRg(person ? trimToNull(request.rg()) : null);
        entidade.setSex(person ? trimToNull(upper(request.sex())) : null);
        entidade.setBirthDate(person ? request.birthDate() : null);

        entidade.setCnpj(person ? null : Documents.unmask(request.cnpj()));
        entidade.setStateRegistration(person ? null : trimToNull(request.stateRegistration()));
        entidade.setCorporateName(person ? null : trimToNull(request.corporateName()));

        entidade.setSegmento(request.segmentCode() == null ? null
                : segmentoRepository.findById(request.segmentCode())
                        .orElseThrow(() -> new BusinessException("O segmento informado não está cadastrado.")));

        requireUniqueDocuments(entidade);
        applyLogin(entidade, request);
    }

    @Override
    protected EntidadeDTO toResponse(Entidade entidade) {
        return EntidadeDTO.from(entidade);
    }

    /** Os papéis fazem parte da entidade e são excluídos com ela. Outras referências impedem a exclusão. */
    @Override
    @Transactional
    public void delete(Integer code) {
        if (UsuarioLogado.atual().map(usuario -> usuario.code().equals(code)).orElse(false)) {
            throw new BusinessException("Você não pode excluir a sua própria entidade.");
        }

        relacaoRepository.deleteByEntityCode(code);
        super.delete(code);
    }

    @Transactional(readOnly = true)
    public byte[] findPhoto(Integer code) {
        byte[] photo = getFoto(code).getPhoto();

        if (photo == null) {
            throw new ResourceNotFoundException("A entidade %d não tem foto.".formatted(code));
        }

        return photo;
    }

    /** @param photo imagem já validada, ou {@code null} para remover a foto */
    @Transactional
    public void savePhoto(Integer code, byte[] photo) {
        getFoto(code).setPhoto(photo);
    }

    private EntidadeFoto getFoto(Integer code) {
        return fotoRepository.findById(code).orElseThrow(() -> new ResourceNotFoundException(
                "Nenhum registro de Entidade encontrado com o código %d.".formatted(code)));
    }

    /**
     * Sem login, a senha é apagada. Com login, a senha é obrigatória só se ainda não houver uma; vazia
     * mantém a atual. A senha é gravada como hash BCrypt.
     */
    private void applyLogin(Entidade entidade, EntidadeRequestDTO request) {
        String login = AuthService.normalizeLogin(request.login());
        String password = request.password() == null || request.password().isEmpty() ? null : request.password();

        if (login == null) {
            entidade.setLogin(null);
            entidade.setPasswordHash(null);
            return;
        }

        if (entidadeRepository.existsByLoginAndCodeNot(login, entidade.getCode())) {
            throw new ConflictException("Já existe uma entidade com este login.");
        }

        if (password == null && entidade.getPasswordHash() == null) {
            throw new BusinessException("Informe a senha para o login.");
        }

        entidade.setLogin(login);

        if (password != null) {
            entidade.setPasswordHash(passwordEncoder.encode(password));
        }
    }

    private void requireUniqueDocuments(Entidade entidade) {
        if (entidade.getCpf() != null && entidadeRepository.existsByCpfAndCodeNot(entidade.getCpf(), entidade.getCode())) {
            throw new ConflictException("Já existe uma entidade com este CPF.");
        }

        if (entidade.getCnpj() != null && entidadeRepository.existsByCnpjAndCodeNot(entidade.getCnpj(), entidade.getCode())) {
            throw new ConflictException("Já existe uma entidade com este CNPJ.");
        }
    }

    private static Integer parseCode(String value) {
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException ex) {
            throw new BusinessException("O filtro \"%s\" deve ser um número.".formatted(value));
        }
    }

    private static String upper(String value) {
        return value == null ? null : value.toUpperCase(Locale.ROOT);
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
