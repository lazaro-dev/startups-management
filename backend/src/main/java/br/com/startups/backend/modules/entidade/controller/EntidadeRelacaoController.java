package br.com.startups.backend.modules.entidade.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.modules.entidade.dto.EntidadeRelacaoDTO;
import br.com.startups.backend.modules.entidade.dto.EntidadeRelacaoRequestDTO;
import br.com.startups.backend.modules.entidade.service.EntidadeRelacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Papéis da entidade. Excluir um papel só o cancela, preservando o histórico. */
@RestController
@RequestMapping("/entidades/{entityCode}/relacoes")
@RequiredArgsConstructor
public class EntidadeRelacaoController {

    private final EntidadeRelacaoService service;

    @GetMapping
    public List<EntidadeRelacaoDTO> findAll(@PathVariable Integer entityCode) {
        return service.findAll(entityCode);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntidadeRelacaoDTO add(
            @PathVariable Integer entityCode,
            @Valid @RequestBody EntidadeRelacaoRequestDTO request) {
        return service.add(entityCode, request);
    }

    @DeleteMapping("/{relationCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Integer entityCode, @PathVariable Integer relationCode) {
        service.cancel(entityCode, relationCode);
    }
}
