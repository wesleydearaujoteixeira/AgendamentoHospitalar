package com.example.demo.dtos;

import java.time.LocalDateTime;

/**
 * Notificação enviada em tempo real pelo WebSocket.
 *
 * @param tipo      categoria (CONSULTA, EXAME, INFO...) — usada pelo front p/ ícone
 * @param titulo    título curto
 * @param mensagem  descrição
 * @param timestamp momento da criação
 */
public record NotificacaoDTO(
        String tipo,
        String titulo,
        String mensagem,
        LocalDateTime timestamp
) {
    public static NotificacaoDTO agora(String tipo, String titulo, String mensagem) {
        return new NotificacaoDTO(tipo, titulo, mensagem, LocalDateTime.now());
    }
}
