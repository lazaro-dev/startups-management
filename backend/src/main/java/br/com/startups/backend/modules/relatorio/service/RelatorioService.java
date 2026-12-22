package br.com.startups.backend.modules.relatorio.service;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.startups.backend.common.report.PdfReportRenderer;
import br.com.startups.backend.common.report.ReportDefinition;
import br.com.startups.backend.exceptions.ResourceNotFoundException;
import br.com.startups.backend.modules.auth.security.UsuarioLogado;
import br.com.startups.backend.modules.relatorio.dto.RelatorioDTO;

@Service
public class RelatorioService {

    private final RelatorioCatalog catalog;
    private final JdbcTemplate jdbc;
    private final PdfReportRenderer renderer;

    public RelatorioService(RelatorioCatalog catalog, JdbcTemplate jdbc, PdfReportRenderer renderer) {
        this.catalog = catalog;
        this.jdbc = jdbc;
        this.renderer = renderer;
    }

    public List<RelatorioDTO> findAll() {
        return catalog.all().stream().map(RelatorioDTO::from).toList();
    }

    /** Executa a consulta do relatório e devolve o PDF. */
    @Transactional(readOnly = true)
    public Pdf generate(String id) {
        ReportDefinition definition = catalog.find(id)
                .orElseThrow(() -> new ResourceNotFoundException("Relatório não encontrado: " + id));
        String user = UsuarioLogado.atual().map(UsuarioLogado::login).orElse("sistema");

        byte[] content = renderer.render(definition, jdbc.queryForList(definition.sql()), user);

        return new Pdf(definition.id() + ".pdf", content);
    }

    public record Pdf(String fileName, byte[] content) {
    }
}
