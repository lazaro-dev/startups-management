package br.com.startups.backend.common.report;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Como cada valor do resultado aparece no relatório. */
public enum ReportFormat {

    TEXT,
    NUMBER,
    DATE,
    DATE_TIME,
    /** CPF (11) ou CNPJ (14) com máscara. */
    DOCUMENT;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public boolean alignRight() {
        return this == NUMBER;
    }

    public String format(Object value) {
        if (value == null) {
            return "";
        }

        return switch (this) {
            case DATE -> toDate(value).format(DATE_FORMAT);
            case DATE_TIME -> toDateTime(value).format(DATE_TIME_FORMAT);
            case DOCUMENT -> document(value.toString().trim());
            default -> value.toString();
        };
    }

    private static LocalDate toDate(Object value) {
        return switch (value) {
            case java.sql.Date date -> date.toLocalDate();
            case Timestamp timestamp -> timestamp.toLocalDateTime().toLocalDate();
            case LocalDate date -> date;
            case LocalDateTime dateTime -> dateTime.toLocalDate();
            default -> LocalDate.parse(value.toString().substring(0, 10));
        };
    }

    private static LocalDateTime toDateTime(Object value) {
        return switch (value) {
            case Timestamp timestamp -> timestamp.toLocalDateTime();
            case LocalDateTime dateTime -> dateTime;
            default -> toDate(value).atStartOfDay();
        };
    }

    private static String document(String value) {
        if (value.length() == 11) {
            return "%s.%s.%s-%s".formatted(value.substring(0, 3), value.substring(3, 6), value.substring(6, 9),
                    value.substring(9));
        }
        if (value.length() == 14) {
            return "%s.%s.%s/%s-%s".formatted(value.substring(0, 2), value.substring(2, 5), value.substring(5, 8),
                    value.substring(8, 12), value.substring(12));
        }
        return value;
    }
}
