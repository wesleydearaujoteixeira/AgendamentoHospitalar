package com.example.demo.common.exception;

/**
 * Violação de regra de negócio (ex.: horário fora da disponibilidade,
 * agendamento no passado, médico ocupado). Vira HTTP 400.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String mensagem) {
        super(mensagem);
    }
}
