package br.com.startups.backend.modules.historico.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.modules.historico.dto.HistoricoDTO;
import br.com.startups.backend.modules.historico.dto.HistoricoRequestDTO;
import br.com.startups.backend.modules.historico.service.HistoricoService;

@RestController
@RequestMapping("/historicos")
public class HistoricoController extends CrudController<Integer, HistoricoRequestDTO, HistoricoDTO> {

    public HistoricoController(HistoricoService service) {
        super(service);
    }
}
