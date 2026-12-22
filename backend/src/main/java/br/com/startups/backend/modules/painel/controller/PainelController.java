package br.com.startups.backend.modules.painel.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.modules.painel.dto.PainelDTO;
import br.com.startups.backend.modules.painel.service.PainelService;

@RestController
@RequestMapping("/painel")
public class PainelController {

    private final PainelService service;

    public PainelController(PainelService service) {
        this.service = service;
    }

    @GetMapping
    public PainelDTO load() {
        return service.load();
    }
}
