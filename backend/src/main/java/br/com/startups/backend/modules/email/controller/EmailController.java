package br.com.startups.backend.modules.email.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.startups.backend.common.crud.CrudController;
import br.com.startups.backend.modules.email.dto.EmailDTO;
import br.com.startups.backend.modules.email.dto.EmailRequestDTO;
import br.com.startups.backend.modules.email.entity.EmailId;
import br.com.startups.backend.modules.email.service.EmailService;

@RestController
@RequestMapping("/emails")
public class EmailController extends CrudController<EmailId, EmailRequestDTO, EmailDTO> {

    public EmailController(EmailService service) {
        super(service);
    }
}
