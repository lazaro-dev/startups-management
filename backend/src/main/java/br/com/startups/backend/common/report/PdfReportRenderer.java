package br.com.startups.backend.common.report;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;

/** Gera o PDF de qualquer {@link ReportDefinition} a partir das linhas da consulta. */
@Component
public class PdfReportRenderer {

    private static final Color HEADER_BACKGROUND = new Color(30, 64, 175);
    private static final Color GROUP_BACKGROUND = new Color(226, 232, 240);
    private static final Color STRIPE_BACKGROUND = new Color(248, 250, 252);
    private static final Color MUTED = new Color(100, 116, 139);

    private static final Font TITLE = new Font(Font.HELVETICA, 16, Font.BOLD, new Color(15, 23, 42));
    private static final Font SUBTITLE = new Font(Font.HELVETICA, 9, Font.NORMAL, MUTED);
    private static final Font HEADER = new Font(Font.HELVETICA, 8, Font.BOLD, Color.WHITE);
    private static final Font CELL = new Font(Font.HELVETICA, 8);
    private static final Font GROUP = new Font(Font.HELVETICA, 9, Font.BOLD);
    private static final Font FOOTER = new Font(Font.HELVETICA, 7, Font.NORMAL, MUTED);

    private static final DateTimeFormatter GENERATED_AT = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    /** @param generatedBy login de quem pediu o relatório, impresso no rodapé */
    public byte[] render(ReportDefinition definition, List<Map<String, Object>> rows, String generatedBy) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Rectangle pageSize = definition.landscape() ? PageSize.A4.rotate() : PageSize.A4;
        Document document = new Document(pageSize, 36, 36, 36, 48);

        PdfWriter writer = PdfWriter.getInstance(document, output);
        String footer = "Sebrae StartUps  •  Gerado em %s por %s".formatted(
                LocalDateTime.now().format(GENERATED_AT), generatedBy);
        writer.setPageEvent(new Footer(footer));

        document.addTitle(definition.title());
        document.open();

        Paragraph title = new Paragraph(definition.title(), TITLE);
        title.setSpacingAfter(2);
        document.add(title);

        Paragraph subtitle = new Paragraph(definition.description(), SUBTITLE);
        subtitle.setSpacingAfter(12);
        document.add(subtitle);

        document.add(table(definition, rows));

        Paragraph total = new Paragraph("Total de registros: " + rows.size(), SUBTITLE);
        total.setSpacingBefore(8);
        document.add(total);

        document.close();
        return output.toByteArray();
    }

    private static PdfPTable table(ReportDefinition definition, List<Map<String, Object>> rows) {
        List<ReportColumn> columns = definition.columns();
        float[] widths = new float[columns.size()];
        for (int i = 0; i < widths.length; i++) {
            widths[i] = columns.get(i).width();
        }

        PdfPTable table = new PdfPTable(widths);
        table.setWidthPercentage(100);
        table.setHeaderRows(1);

        for (ReportColumn column : columns) {
            PdfPCell cell = cell(column.header(), HEADER, column.format().alignRight());
            cell.setBackgroundColor(HEADER_BACKGROUND);
            table.addCell(cell);
        }

        if (rows.isEmpty()) {
            PdfPCell empty = cell("Nenhum registro encontrado.", CELL, false);
            empty.setColspan(columns.size());
            table.addCell(empty);
            return table;
        }

        Object currentGroup = new Object();
        int line = 0;

        for (Map<String, Object> row : rows) {
            if (definition.groupBy() != null && !Objects.equals(row.get(definition.groupBy()), currentGroup)) {
                currentGroup = row.get(definition.groupBy());
                PdfPCell group = cell(Objects.toString(currentGroup, "-"), GROUP, false);
                group.setColspan(columns.size());
                group.setBackgroundColor(GROUP_BACKGROUND);
                table.addCell(group);
                line = 0;
            }

            for (ReportColumn column : columns) {
                PdfPCell cell = cell(column.format().format(row.get(column.field())), CELL, column.format().alignRight());
                if (line % 2 == 1) {
                    cell.setBackgroundColor(STRIPE_BACKGROUND);
                }
                table.addCell(cell);
            }
            line++;
        }

        return table;
    }

    private static PdfPCell cell(String text, Font font, boolean alignRight) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(4);
        cell.setBorderColor(GROUP_BACKGROUND);
        cell.setHorizontalAlignment(alignRight ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
        return cell;
    }

    /** Rodapé com a origem do relatório e o número da página. */
    private static final class Footer extends PdfPageEventHelper {

        private final String text;

        private Footer(String text) {
            this.text = text;
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            float y = document.bottomMargin() - 20;

            ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_LEFT,
                    new Phrase(new Chunk(text, FOOTER)), document.left(), y, 0);
            ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_RIGHT,
                    new Phrase(new Chunk("Página " + writer.getPageNumber(), FOOTER)), document.right(), y, 0);
        }
    }
}
