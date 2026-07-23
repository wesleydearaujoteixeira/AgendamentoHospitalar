package com.example.demo.common.exception;

/**
 * Recurso inexistente (paciente, médico, especialidade...). Vira HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String mensagem) {
        super(mensagem);
    }

    public static ResourceNotFoundException de(String recurso, Object id) {
        return new ResourceNotFoundException(recurso + " não encontrado(a): " + id);
    }
}
