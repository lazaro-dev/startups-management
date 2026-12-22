package br.com.startups.backend.common.image;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import br.com.startups.backend.exceptions.BusinessException;

/** Leitura e validação de imagens enviadas. O tipo vem do conteúdo do arquivo, não do nome. */
public final class ImageFiles {

    public static final int MAX_SIZE = 2 * 1024 * 1024;

    private static final MediaType WEBP = MediaType.parseMediaType("image/webp");

    private ImageFiles() {
    }

    public static byte[] read(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Selecione uma imagem.");
        }

        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException("A imagem deve ter no máximo 2 MB.");
        }

        try {
            byte[] content = file.getBytes();

            if (mediaTypeOf(content) == null) {
                throw new BusinessException("A imagem deve estar no formato JPEG, PNG ou WebP.");
            }

            return content;
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    /** Identifica o formato pelos primeiros bytes; {@code null} se não for um formato aceito. */
    public static MediaType mediaTypeOf(byte[] content) {
        if (startsWith(content, 0, 0xFF, 0xD8, 0xFF)) {
            return MediaType.IMAGE_JPEG;
        }

        if (startsWith(content, 0, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A)) {
            return MediaType.IMAGE_PNG;
        }

        if (content.length >= 12
                && "RIFF".equals(new String(content, 0, 4, StandardCharsets.US_ASCII))
                && "WEBP".equals(new String(content, 8, 4, StandardCharsets.US_ASCII))) {
            return WEBP;
        }

        return null;
    }

    private static boolean startsWith(byte[] content, int offset, int... prefix) {
        if (content.length < offset + prefix.length) {
            return false;
        }

        return Arrays.equals(
                Arrays.copyOfRange(content, offset, offset + prefix.length),
                toBytes(prefix));
    }

    private static byte[] toBytes(int... values) {
        byte[] bytes = new byte[values.length];

        for (int i = 0; i < values.length; i++) {
            bytes[i] = (byte) values[i];
        }

        return bytes;
    }
}
