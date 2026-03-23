# Clinica Medica - API REST

Spring Boot + Spring Data JPA + H2 | @OneToOne Fase 3 (@MapsId)

## Como executar

### Pre-requisitos
- Java 17+
- Maven 3.8+ (ou use `./mvnw`)

### Rodando o projeto
```bash
mvn spring-boot:run
```
Ou com o wrapper:
```bash
chmod +x mvnw && ./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`
H2 Console em `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./clinicadb`
- User: `sa` | Senha: (vazio)

---

## Cenarios de teste (ordem sugerida)

### 1. Criar paciente (status ATIVO automatico)
```bash
curl -X POST http://localhost:8080/api/pacientes \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Maria da Silva",
    "cpf": "12345678901",
    "email": "maria@email.com",
    "telefone": "62999990000",
    "dataNascimento": "1990-05-15",
    "sexo": "FEMININO"
  }'
```

### 2. CPF duplicado -> 409 Conflict
```bash
curl -X POST http://localhost:8080/api/pacientes \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Outro Nome",
    "cpf": "12345678901",
    "email": "outro@email.com",
    "dataNascimento": "1985-01-01",
    "sexo": "MASCULINO"
  }'
```

### 3. Criar FichaMedica e vincular ao paciente
```bash
curl -X POST http://localhost:8080/api/pacientes/1/ficha \
  -H "Content-Type: application/json" \
  -d '{
    "tipoSanguineo": "A_POS",
    "alergias": "Dipirona",
    "medicamentosUso": "Losartana 50mg",
    "historicoDoencas": "Hipertensao",
    "observacoesClinicas": "Paciente controlado"
  }'
```

### 4. Segunda FichaMedica para mesmo paciente -> 409 Conflict
```bash
curl -X POST http://localhost:8080/api/pacientes/1/ficha \
  -H "Content-Type: application/json" \
  -d '{"tipoSanguineo": "B_NEG"}'
```

### 5. Buscar paciente completo (JOIN FETCH)
```bash
curl http://localhost:8080/api/pacientes/1/completo
```

### 6. Buscar paciente simples (sem JOIN - LAZY)
```bash
curl http://localhost:8080/api/pacientes/1
```

### 7. Listar todos os pacientes
```bash
curl http://localhost:8080/api/pacientes
```

### 8. Buscar por CPF
```bash
curl http://localhost:8080/api/pacientes/cpf/12345678901
```

### 9. Atualizar dados cadastrais (CPF/dataCadastro/status sao ignorados)
```bash
curl -X PUT http://localhost:8080/api/pacientes/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Maria da Silva Santos",
    "cpf": "99999999999",
    "email": "maria.nova@email.com",
    "dataNascimento": "1990-05-15",
    "sexo": "FEMININO"
  }'
```

### 10. Atualizar ficha medica
```bash
curl -X PUT http://localhost:8080/api/pacientes/1/ficha \
  -H "Content-Type: application/json" \
  -d '{
    "tipoSanguineo": "A_POS",
    "alergias": "Dipirona, AAS",
    "medicamentosUso": "Losartana 50mg, Metformina 500mg",
    "historicoDoencas": "Hipertensao, Diabetes tipo 2",
    "observacoesClinicas": "Revisao semestral"
  }'
```

### 11. Suspender paciente
```bash
curl -X PATCH http://localhost:8080/api/pacientes/1/suspender
```

### 12. Suspender paciente INATIVO -> 409 Conflict
```bash
curl -X PATCH http://localhost:8080/api/pacientes/1/inativar
curl -X PATCH http://localhost:8080/api/pacientes/1/suspender
```

### 13. Criar ficha para paciente INATIVO -> 409 Conflict
```bash
# Cria segundo paciente
curl -X POST http://localhost:8080/api/pacientes \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Joao Inativo",
    "cpf": "98765432100",
    "email": "joao@email.com",
    "dataNascimento": "1975-03-20",
    "sexo": "MASCULINO"
  }'

# Inativa
curl -X PATCH http://localhost:8080/api/pacientes/2/inativar

# Tenta criar ficha -> 409
curl -X POST http://localhost:8080/api/pacientes/2/ficha \
  -H "Content-Type: application/json" \
  -d '{"tipoSanguineo": "O_NEG"}'
```

### 14. Ativar paciente
```bash
curl -X PATCH http://localhost:8080/api/pacientes/1/ativar
```

### 15. Remover ficha (paciente continua existindo)
```bash
curl -X DELETE http://localhost:8080/api/pacientes/1/ficha
curl http://localhost:8080/api/pacientes/1/ficha
```

### 16. Filtrar por status
```bash
curl http://localhost:8080/api/pacientes/status/ATIVO
curl http://localhost:8080/api/pacientes/status/INATIVO
curl http://localhost:8080/api/pacientes/status/SUSPENSO
```

### 17. Buscar por nome ou email (LIKE)
```bash
curl "http://localhost:8080/api/pacientes/buscar?termo=silva"
curl "http://localhost:8080/api/pacientes/buscar?termo=@email.com"
```

### 18. Listar com e sem ficha
```bash
curl http://localhost:8080/api/pacientes/com-ficha
curl http://localhost:8080/api/pacientes/sem-ficha
```

### 19. Filtrar por tipo sanguineo
```bash
curl http://localhost:8080/api/pacientes/tipo-sanguineo/A_POS
```

### 20. Soft delete (inativar via DELETE)
```bash
curl -X DELETE http://localhost:8080/api/pacientes/1
curl http://localhost:8080/api/pacientes/1
```

---

## Enums validos

**Sexo:** `MASCULINO`, `FEMININO`, `OUTRO`

**StatusPaciente:** `ATIVO`, `INATIVO`, `SUSPENSO`

**TipoSanguineo:** `A_POS`, `A_NEG`, `B_POS`, `B_NEG`, `AB_POS`, `AB_NEG`, `O_POS`, `O_NEG`

---

## Respostas HTTP

| Codigo | Situacao |
|--------|----------|
| 200 | Sucesso em operacoes de leitura/atualizacao |
| 201 | Criacao de Paciente ou FichaMedica |
| 204 | Exclusao bem-sucedida |
| 400 | Falha de validacao de campos |
| 404 | Paciente ou ficha nao encontrados |
| 409 | Violacao de regra de negocio |

---

## Estrutura do projeto

```
src/main/java/com/clinica/
├── ClinicaMedicaApplication.java
├── controller/
│   └── PacienteController.java
├── entity/
│   ├── Paciente.java
│   ├── FichaMedica.java
│   └── enums/
│       ├── Sexo.java
│       ├── StatusPaciente.java
│       └── TipoSanguineo.java
├── exception/
│   ├── ConflitoException.java
│   ├── RecursoNaoEncontradoException.java
│   └── GlobalExceptionHandler.java
├── repository/
│   ├── PacienteRepository.java
│   └── FichaMedicaRepository.java
└── service/
    └── PacienteService.java
```

## Notas sobre as fases do @OneToOne

Esta implementacao usa **Fase 3 (@MapsId)**:
- `FichaMedica.id` e PK e FK ao mesmo tempo (sem AUTO_INCREMENT proprio)
- `fichas_medicas.id` referencia `pacientes.id`
- Tabela `pacientes` NAO possui coluna `ficha_id`
- `@JsonManagedReference` em `Paciente.fichaMedica` e `@JsonBackReference` em `FichaMedica.paciente` evitam ciclo de serializacao JSON
- Todos os acessos a relacionamentos LAZY ocorrem dentro de metodos `@Transactional` no Service
