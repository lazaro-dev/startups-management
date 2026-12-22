package br.com.startups.backend.common.crud;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.jpa.domain.Specification;

import br.com.startups.backend.exceptions.BusinessException;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;

/** Condições usadas nas listagens. */
public final class SearchSpecification {

    private static final char ESCAPE = '\\';

    private SearchSpecification() {
    }

    /** Pesquisa textual: o termo deve estar contido em pelo menos um dos campos informados. */
    public static <E> Specification<E> containsIn(String term, List<String> fields) {
        return (root, query, builder) -> {
            if (term == null || term.isBlank() || fields.isEmpty()) {
                return builder.conjunction();
            }

            String pattern = "%" + escape(term.trim().toLowerCase(Locale.ROOT)) + "%";

            Predicate[] predicates = fields.stream()
                    .map(field -> builder.like(builder.lower(asText(pathOf(root, field))), pattern, ESCAPE))
                    .toArray(Predicate[]::new);

            return builder.or(predicates);
        };
    }

    /** Filtro exato: todos os campos informados devem ter o valor correspondente. */
    public static <E> Specification<E> equalTo(Map<String, String> filters) {
        return (root, query, builder) -> builder.and(filters.entrySet().stream()
                .map(filter -> {
                    Path<?> path = pathOf(root, filter.getKey());
                    return builder.equal(path, convert(filter.getValue(), path.getJavaType()));
                })
                .toArray(Predicate[]::new));
    }

    /** Segue caminhos como "cidade.description". */
    private static Path<?> pathOf(Path<?> root, String field) {
        Path<?> path = root;

        for (String attribute : field.split("\\.")) {
            path = path.get(attribute);
        }

        return path;
    }

    private static Object convert(String value, Class<?> type) {
        if (type != Integer.class) {
            return value;
        }

        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException ex) {
            throw new BusinessException("O filtro \"%s\" deve ser um número.".formatted(value));
        }
    }

    @SuppressWarnings("unchecked")
    private static Expression<String> asText(Path<?> path) {
        return path.getJavaType() == String.class
                ? (Expression<String>) path
                : path.cast(String.class);
    }

    /** Evita que "%" e "_" digitados pelo usuário funcionem como curingas do LIKE. */
    private static String escape(String term) {
        return term
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
