package br.com.startups.backend.modules.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.modules.auth.dto.AlterarSenhaRequestDTO;
import br.com.startups.backend.modules.auth.dto.LoginRequestDTO;
import br.com.startups.backend.modules.auth.dto.LoginResponseDTO;
import br.com.startups.backend.modules.auth.dto.UsuarioDTO;
import br.com.startups.backend.modules.auth.service.AuthService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO request) {
        return service.login(request);
    }

    /** Usuário do token, com os papéis atuais. O frontend chama ao abrir para restaurar a sessão. */
    @GetMapping("/me")
    public UsuarioDTO me() {
        return service.currentUser();
    }

    @PutMapping("/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Valid @RequestBody AlterarSenhaRequestDTO request) {
        service.changePassword(request);
    }
}
