package br.com.startups.backend.modules.fase.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.modules.fase.dto.FaseDTO;
import br.com.startups.backend.modules.fase.dto.FaseRequestDTO;
import br.com.startups.backend.modules.fase.service.FaseService;

@RestController
@RequestMapping("/fases")
public class FaseController extends CrudController<Integer, FaseRequestDTO, FaseDTO> {

    public FaseController(FaseService service) {
        super(service);
    }
}
