package br.com.startups.backend.common.lookup;

public record LookupDTO(
        Integer code,
        String description) {

    public static LookupDTO from(LookupEntity entity) {
        return new LookupDTO(entity.getCode(), entity.getDescription());
    }
}
