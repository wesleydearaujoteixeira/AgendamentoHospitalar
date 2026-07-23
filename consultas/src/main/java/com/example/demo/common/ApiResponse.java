package com.example.demo.common;

import java.time.LocalDateTime;

/**
 * Envelope padrão de resposta da API. Uniformiza sucesso e erro para o front.
 *
 * @param <T> tipo do dado retornado
 */
public record ApiResponse<T>(
        boolean sucesso,
        String mensagem,
        T dados,
        LocalDateTime timestamp
) {
    public static <T> ApiResponse<T> ok(String mensagem, T dados) {
        return new ApiResponse<>(true, mensagem, dados, LocalDateTime.now());
    }

    public static <T> ApiResponse<T> ok(T dados) {
        return ok("Operação realizada com sucesso.", dados);
    }

    public static <T> ApiResponse<T> erro(String mensagem) {
        return new ApiResponse<>(false, mensagem, null, LocalDateTime.now());
    }
}
