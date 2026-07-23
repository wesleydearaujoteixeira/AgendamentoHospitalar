package com.example.demo.config;

import com.example.demo.entities.*;
import com.example.demo.repositories.EspecialidadeMedicaRepository;
import com.example.demo.repositories.ExameRepository;
import com.example.demo.repositories.MedicoRepository;
import jakarta.transaction.Transactional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

/**
 * Popula o banco na primeira execução: cada especialidade tem exatamente 2 médicos
 * (1 masculino + 1 feminino) e atende num dia fixo da semana; e um catálogo de
 * exames com a mesma lógica (dia fixo + janela). Idempotente: só semeia se vazio.
 * Não roda no perfil {@code test}.
 */
@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private final EspecialidadeMedicaRepository especialidadeRepository;
    private final MedicoRepository medicoRepository;
    private final ExameRepository exameRepository;

    public DataSeeder(EspecialidadeMedicaRepository especialidadeRepository,
                      MedicoRepository medicoRepository,
                      ExameRepository exameRepository) {
        this.especialidadeRepository = especialidadeRepository;
        this.medicoRepository = medicoRepository;
        this.exameRepository = exameRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedMedicos();
        seedExames();
    }

    /** especialidade, dia fixo, início, fim, médico (M), médica (F) */
    private record MedicosDaEspecialidade(String especialidade, DiaDaSemana dia,
                                          String inicio, String fim,
                                          String nomeMasculino, String nomeFeminino) {}

    private void seedMedicos() {
        if (medicoRepository.count() > 0) {
            return;
        }
        var config = new MedicosDaEspecialidade[]{
                new MedicosDaEspecialidade("Cardiologia", DiaDaSemana.TERCA, "08:00", "12:00",
                        "Dr. Carlos Andrade", "Dra. Helena Prado"),
                new MedicosDaEspecialidade("Pediatria", DiaDaSemana.SEXTA, "08:00", "12:00",
                        "Dr. Bruno Farias", "Dra. Marina Costa"),
                new MedicosDaEspecialidade("Dermatologia", DiaDaSemana.QUARTA, "13:00", "17:00",
                        "Dr. Rafael Nunes", "Dra. Beatriz Lima"),
                new MedicosDaEspecialidade("Ortopedia", DiaDaSemana.QUINTA, "08:00", "12:00",
                        "Dr. Tiago Mendes", "Dra. Fernanda Rocha"),
                new MedicosDaEspecialidade("Psicologia", DiaDaSemana.SEGUNDA, "13:00", "17:00",
                        "Dr. André Souza", "Dra. Juliana Alves"),
                new MedicosDaEspecialidade("Clínica Geral", DiaDaSemana.QUARTA, "08:00", "12:00",
                        "Dr. Paulo Ribeiro", "Dra. Camila Dias"),
                new MedicosDaEspecialidade("Ginecologia", DiaDaSemana.SEGUNDA, "08:00", "12:00",
                        "Dr. Marcelo Pinto", "Dra. Patrícia Gomes"),
                new MedicosDaEspecialidade("Oftalmologia", DiaDaSemana.TERCA, "13:00", "17:00",
                        "Dr. Rogério Teixeira", "Dra. Sofia Cardoso"),
                new MedicosDaEspecialidade("Neurologia", DiaDaSemana.QUINTA, "13:00", "17:00",
                        "Dr. Eduardo Ramos", "Dra. Larissa Moraes"),
                new MedicosDaEspecialidade("Endocrinologia", DiaDaSemana.SEXTA, "13:00", "17:00",
                        "Dr. Felipe Barros", "Dra. Renata Azevedo"),
                new MedicosDaEspecialidade("Otorrinolaringologia", DiaDaSemana.SEGUNDA, "08:00", "12:00",
                        "Dr. Gustavo Lima", "Dra. Aline Freitas"),
                new MedicosDaEspecialidade("Nutrição", DiaDaSemana.QUARTA, "13:00", "17:00",
                        "Dr. Vinícius Melo", "Dra. Bianca Nogueira"),
        };

        for (MedicosDaEspecialidade c : config) {
            EspecialidadeMedica especialidade = especialidadeRepository
                    .findByEspecialidade(c.especialidade())
                    .orElseGet(() -> {
                        EspecialidadeMedica nova = new EspecialidadeMedica();
                        nova.setEspecialidade(c.especialidade());
                        return especialidadeRepository.save(nova);
                    });

            criarMedico(c.nomeMasculino(), Sexo.MASCULINO, especialidade, c.dia(), c.inicio(), c.fim());
            criarMedico(c.nomeFeminino(), Sexo.FEMININO, especialidade, c.dia(), c.inicio(), c.fim());
        }
    }

    private void criarMedico(String nome, Sexo sexo, EspecialidadeMedica especialidade,
                             DiaDaSemana dia, String inicio, String fim) {
        Medico medico = new Medico();
        medico.setNome(nome);
        medico.setSexo(sexo);
        medico.setEspecialidade(especialidade);

        DisponibilidadeMedico disp = new DisponibilidadeMedico();
        disp.setMedico(medico);
        disp.setDiaSemana(dia);
        disp.setHoraInicio(LocalTime.parse(inicio));
        disp.setHoraFim(LocalTime.parse(fim));
        medico.getDisponibilidades().add(disp);

        medicoRepository.save(medico);
    }

    /** nome, tipo, dia fixo, início, fim, preparo */
    private record ExameCatalogo(String nome, TipoExame tipo, DiaDaSemana dia,
                                 String inicio, String fim, String preparo) {}

    private void seedExames() {
        if (exameRepository.count() > 0) {
            return;
        }
        var catalogo = new ExameCatalogo[]{
                new ExameCatalogo("Hemograma", TipoExame.LABORATORIO, DiaDaSemana.SEGUNDA,
                        "07:00", "11:00", "Jejum de 8 horas."),
                new ExameCatalogo("Raio-X", TipoExame.IMAGEM, DiaDaSemana.TERCA,
                        "08:00", "12:00", "Nenhum preparo especial."),
                new ExameCatalogo("Eletrocardiograma", TipoExame.CARDIOLOGICO, DiaDaSemana.QUARTA,
                        "08:00", "12:00", "Evite cafeína nas horas anteriores."),
                new ExameCatalogo("Ultrassonografia Abdominal", TipoExame.IMAGEM, DiaDaSemana.QUINTA,
                        "13:00", "17:00", "Jejum de 6 horas e bexiga cheia."),
                new ExameCatalogo("Colesterol Total", TipoExame.LABORATORIO, DiaDaSemana.SEXTA,
                        "07:00", "11:00", "Jejum de 12 horas."),
        };

        for (ExameCatalogo c : catalogo) {
            Exame exame = new Exame();
            exame.setNome(c.nome());
            exame.setTipo(c.tipo());
            exame.setDiaAtendimento(c.dia());
            exame.setHoraInicio(LocalTime.parse(c.inicio()));
            exame.setHoraFim(LocalTime.parse(c.fim()));
            exame.setPreparo(c.preparo());
            exameRepository.save(exame);
        }
    }
}
