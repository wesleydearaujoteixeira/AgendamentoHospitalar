# Portal de Saúde — Roadmap

Evolução do **AgendamentoHospitalar** de um agendador simples para um portal de saúde
completo (estilo Unimed): consultas, exames, área administrativa e notificações em
tempo real.

## Stack

| Camada    | Tecnologia |
|-----------|------------|
| Backend   | Spring Boot 3.5 (Java 21), Spring Data JPA, Bean Validation, Spring Security + OAuth2, WebSocket (STOMP) |
| Banco     | MySQL 8 (Docker) |
| Frontend  | Angular 20 + Angular Material (tema custom de saúde) |
| Testes    | JUnit 5 + Mockito (back) · Karma/Jasmine (front) |
| Infra     | Docker Compose · GitHub Actions (CI: build + test + lint) |

## Arquitetura backend (camadas, reutilizável)

```
controller  →  service  →  repository  →  entity
     �“ dto (+ validation)      ↑
     ↔ mapper  ————————————————↘
common: BaseEntity · ApiResponse<T> · exceptions · GlobalExceptionHandler · regras de negócio
```

Princípios: DTOs de entrada/saída (nunca expor entidade), mappers dedicados,
`BaseEntity` com auditoria (createdAt/updatedAt), exceções de domínio tratadas por um
`@RestControllerAdvice` único, regras de agendamento isoladas e testáveis.

## Domínio (redesenho)

- **Paciente** (beneficiário) — nome, email único, cpf, telefone, foto.
- **Especialidade** — nome único.
- **Medico** — nome, CRM, especialidade, disponibilidades.
- **DisponibilidadeMedico** — dia da semana, horaInicio, horaFim, duração do slot.
- **Consulta** — paciente, médico, data, horário, status.
- **Exame** (catálogo) — nome, tipo (LABORATORIO/IMAGEM), preparo, duração.
- **AgendamentoExame** — paciente, exame, data, horário, status.
- Enums: `DiaDaSemana`, `StatusAgendamento`, `TipoExame`.

## Fases

| Fase | Entrega | Status |
|------|---------|--------|
| **1. Fundação backend** | infra reutilizável (BaseEntity, ApiResponse, exceptions, handler), enums, **regras reais de agendamento** (disponibilidade + data futura + slots + limite diário) com **JUnit**, Docker Compose, workflow de CI | ✅ feito |
| **2. Domínio consultas** | consultas refeitas sobre a fundação: limite de 4 pacientes/dia, escolha do médico pelo cliente, mensagens de erro claras, seed de 2 médicos (M/F) por especialidade em dia fixo, `GET /medicos`·`GET /especialidades` | ✅ feito |
| **3. Módulo exames** | catálogo de exames (dia fixo + preparo) + agendamento espelhando a lógica dos médicos (`GET /exames`, `POST /exames/agendar`) | ✅ feito |
| **4. Área administrativa** | CRUD de médicos/especialidades/exames/disponibilidade + dashboard | ⬜ |
| **5. Notificações realtime** | WebSocket (STOMP) + som de alerta no front a cada notificação (inclui evento EXAME) | ✅ feito |
| **6. Front — design system** | Angular Material + tema saúde, header/footer reutilizáveis, landing redesenhada | ✅ feito |
| **7. Front — fluxos** | página de login **separada** do layout; consultas prontas; exames + área do paciente/admin pendentes | 🟡 login/consultas |

Cada fase entrega algo que **compila, roda e tem teste** — sem big-bang.
