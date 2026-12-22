package br.com.startups.backend.modules.entidade.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.startups.backend.exceptions.BusinessException;
import br.com.startups.backend.exceptions.ConflictException;
import br.com.startups.backend.exceptions.ResourceNotFoundException;
import br.com.startups.backend.modules.auth.security.UsuarioLogado;
import br.com.startups.backend.modules.entidade.dto.EntidadeRelacaoDTO;
import br.com.startups.backend.modules.entidade.dto.EntidadeRelacaoRequestDTO;
import br.com.startups.backend.modules.entidade.entity.Entidade;
import br.com.startups.backend.modules.entidade.entity.EntidadeRelacao;
import br.com.startups.backend.modules.entidade.entity.EntidadeRelacaoId;
import br.com.startups.backend.modules.entidade.repository.EntidadeRelacaoRepository;
import br.com.startups.backend.modules.entidade.repository.EntidadeRepository;
import br.com.startups.backend.modules.relacao.Papeis;
import br.com.startups.backend.modules.relacao.entity.Relacao;
import br.com.startups.backend.modules.relacao.repository.RelacaoRepository;
import lombok.RequiredArgsConstructor;

/** Papéis de uma entidade (ENTIDADERELACAO). */
@Service
@RequiredArgsConstructor
public class EntidadeRelacaoService {

    private final EntidadeRelacaoRepository repository;
    private final EntidadeRepository entidadeRepository;
    private final RelacaoRepository relacaoRepository;

    @Transactional(readOnly = true)
    public List<EntidadeRelacaoDTO> findAll(Integer entityCode) {
        requireEntidade(entityCode);

        return repository.findByIdEntityCodeOrderByIdRelationCode(entityCode).stream()
                .map(EntidadeRelacaoDTO::from)
                .toList();
    }

    /** Atribui o papel. Se ele já existiu e foi cancelado, é reativado com nova data de início. */
    @Transactional
    public EntidadeRelacaoDTO add(Integer entityCode, EntidadeRelacaoRequestDTO request) {
        Entidade entidade = requireEntidade(entityCode);
        Relacao relacao = relacaoRepository.findById(request.relationCode())
                .orElseThrow(() -> new BusinessException("O papel informado não está cadastrado."));

        EntidadeRelacaoId id = new EntidadeRelacaoId(relacao.getCode(), entityCode);
        EntidadeRelacao role = repository.findById(id).orElse(null);

        if (role != null && role.isActive()) {
            throw new ConflictException(
                    "A entidade já tem o papel %s ativo.".formatted(relacao.getDescription()));
        }

        if (role == null) {
            role = new EntidadeRelacao();
            role.setId(id);
            role.setRelacao(relacao);
            role.setEntidade(entidade);
        }

        role.setStartDate(LocalDateTime.now());
        role.setCancelDate(null);
        role.setResponsible(responsibleFor(entityCode, relacao.getCode(), request.responsibleCode()));

        return EntidadeRelacaoDTO.from(repository.save(role));
    }

    @Transactional
    public void cancel(Integer entityCode, Integer relationCode) {
        EntidadeRelacao role = repository.findById(new EntidadeRelacaoId(relationCode, entityCode))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "A entidade %d não tem o papel %d.".formatted(entityCode, relationCode)));

        if (!role.isActive()) {
            throw new BusinessException("Este papel já está cancelado.");
        }

        if (relationCode == Papeis.ADMINISTRADOR_SISTEMA && isCurrentUser(entityCode)) {
            throw new BusinessException("Você não pode cancelar o seu próprio papel de Administrador do Sistema.");
        }

        role.setCancelDate(LocalDateTime.now());
    }

    private static boolean isCurrentUser(Integer entityCode) {
        return UsuarioLogado.atual().map(usuario -> usuario.code().equals(entityCode)).orElse(false);
    }

    private Entidade responsibleFor(Integer entityCode, Integer relationCode, Integer responsibleCode) {
        if (responsibleCode == null) {
            return null;
        }

        if (relationCode != Papeis.STARTUP) {
            throw new BusinessException("O responsável só é informado no papel Startup.");
        }

        if (responsibleCode.equals(entityCode)) {
            throw new BusinessException("A startup não pode ser responsável por ela mesma.");
        }

        if (!repository.hasActiveRole(responsibleCode, Papeis.RESPONSAVEL)) {
            throw new BusinessException("O responsável deve ser uma entidade com o papel Responsável ativo.");
        }

        return entidadeRepository.getReferenceById(responsibleCode);
    }

    private Entidade requireEntidade(Integer entityCode) {
        return entidadeRepository.findById(entityCode).orElseThrow(() -> new ResourceNotFoundException(
                "Nenhum registro de Entidade encontrado com o código %d.".formatted(entityCode)));
    }
}
