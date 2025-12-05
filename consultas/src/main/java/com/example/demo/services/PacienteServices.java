package com.example.demo.services;


import com.example.demo.entities.Paciente;
import com.example.demo.repositories.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PacienteServices {

    @Autowired
    private PacienteRepository pacienteRepository;

    // Criar paciente
    public Paciente salvar(Paciente paciente) {
        return pacienteRepository.save(paciente);
    }

    // Listar todos
    public List<Paciente> listarTodos() {
        return pacienteRepository.findAll();
    }

    // Buscar por ID
    public Paciente buscarPorId(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado: " + id));
    }

    // Buscar por email (para OAuth2)
    public Paciente buscarPorNome(String nome) {
        return pacienteRepository.findByNome(nome);
    }

    // Atualizar paciente
    public Paciente atualizar(Long id, Paciente dadosAtualizados) {
        Paciente paciente = buscarPorId(id);

        // Atualização parcial
        if (dadosAtualizados.getNome() != null)
            paciente.setNome(dadosAtualizados.getNome());

        if (dadosAtualizados.getCpf() != null)
            paciente.setCpf(dadosAtualizados.getCpf());

        if (dadosAtualizados.getTelefone() != null)
            paciente.setTelefone(dadosAtualizados.getTelefone());

        if (dadosAtualizados.getFotoPerfil() != null)
            paciente.setFotoPerfil(dadosAtualizados.getFotoPerfil());

        return pacienteRepository.save(paciente);
    }

    // Excluir paciente
    public void deletar(Long id) {
        Paciente paciente = buscarPorId(id);
        pacienteRepository.delete(paciente);
    }
}