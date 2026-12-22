package br.com.startups.backend.modules.auth.service;

import java.util.List;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.startups.backend.exceptions.BusinessException;
import br.com.startups.backend.exceptions.ForbiddenException;
import br.com.startups.backend.exceptions.UnauthorizedException;
import br.com.startups.backend.modules.auth.dto.AlterarSenhaRequestDTO;
import br.com.startups.backend.modules.auth.dto.LoginRequestDTO;
import br.com.startups.backend.modules.auth.dto.LoginResponseDTO;
import br.com.startups.backend.modules.auth.dto.UsuarioDTO;
import br.com.startups.backend.modules.auth.security.TokenService;
import br.com.startups.backend.modules.auth.security.UsuarioLogado;
import br.com.startups.backend.modules.entidade.entity.Entidade;
import br.com.startups.backend.modules.entidade.repository.EntidadeRelacaoRepository;
import br.com.startups.backend.modules.entidade.repository.EntidadeRepository;
import br.com.startups.backend.modules.relacao.Papeis;

/** Login com ENCLOGN/ENCPSWD. Só entra quem tem o papel Usuário (01) ou Administrador do Sistema (99). */
@Service
public class AuthService {

    private static final String INVALID_CREDENTIALS = "Login ou senha inválidos.";

    private final EntidadeRepository entidadeRepository;
    private final EntidadeRelacaoRepository relacaoRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(
            EntidadeRepository entidadeRepository,
            EntidadeRelacaoRepository relacaoRepository,
            PasswordEncoder passwordEncoder,
            TokenService tokenService) {
        this.entidadeRepository = entidadeRepository;
        this.relacaoRepository = relacaoRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    /** A mesma mensagem para login inexistente e senha errada, para não revelar quais logins existem. */
    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO request) {
        Entidade entidade = entidadeRepository.findByLogin(normalizeLogin(request.login()))
                .filter(found -> found.getPasswordHash() != null)
                .filter(found -> passwordEncoder.matches(request.password(), found.getPasswordHash()))
                .orElseThrow(() -> new UnauthorizedException(INVALID_CREDENTIALS));

        List<Integer> roles = relacaoRepository.findActiveRoleCodes(entidade.getCode());

        if (!Papeis.podeAcessar(roles)) {
            throw new ForbiddenException("Este usuário não tem permissão de acesso ao sistema.");
        }

        TokenService.Token token = tokenService.issue(entidade);

        return new LoginResponseDTO(token.value(), token.expiresAt(), UsuarioDTO.from(entidade, roles));
    }

    @Transactional(readOnly = true)
    public UsuarioDTO currentUser() {
        UsuarioLogado usuario = requireUser();

        return UsuarioDTO.from(findEntidade(usuario), relacaoRepository.findActiveRoleCodes(usuario.code()));
    }

    @Transactional
    public void changePassword(AlterarSenhaRequestDTO request) {
        Entidade entidade = findEntidade(requireUser());

        if (!passwordEncoder.matches(request.currentPassword(), entidade.getPasswordHash())) {
            throw new BusinessException("A senha atual não confere.");
        }

        entidade.setPasswordHash(passwordEncoder.encode(request.newPassword()));
    }

    /** Logins são gravados em minúsculas, então o acesso não diferencia maiúsculas. */
    public static String normalizeLogin(String login) {
        return login == null || login.isBlank() ? null : login.trim().toLowerCase(Locale.ROOT);
    }

    private static UsuarioLogado requireUser() {
        return UsuarioLogado.atual().orElseThrow(() -> new UnauthorizedException("Faça login para continuar."));
    }

    private Entidade findEntidade(UsuarioLogado usuario) {
        return entidadeRepository.findById(usuario.code())
                .orElseThrow(() -> new UnauthorizedException("O usuário logado não existe mais."));
    }
}
