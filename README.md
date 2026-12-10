# Sistema de Chamados de TI — Camada de Domínio (Spring Boot + H2 + JPA/ORM)

API RESTful desenvolvida em **Java 21** com **Spring Boot 3.5**, estruturada em camadas com separação de responsabilidades (`model`, `repository`, `service` e `controller`) e persistência em banco **H2** com geração automática de esquema via **JPA / Hibernate ORM**.

## Estrutura de Pacotes

```text
src/main/java/br/edu/uea/chamadosti/
├── ChamadosTiDominioApplication.java
├── model/          # Entidades JPA (@Entity), relacionamentos ORM e enums de domínio
│   ├── Equipe.java
│   ├── Categoria.java
│   ├── Usuario.java
│   ├── Chamado.java
│   ├── PerfilUsuario.java
│   ├── Prioridade.java
│   └── StatusChamado.java
├── repository/     # Interfaces Spring Data JPA (acesso a dados)
│   ├── EquipeRepository.java
│   ├── CategoriaRepository.java
│   ├── UsuarioRepository.java
│   └── ChamadoRepository.java
├── service/        # Regras de negócio, validações e orquestração transacional
│   ├── EquipeService.java
│   ├── CategoriaService.java
│   ├── UsuarioService.java
│   └── ChamadoService.java
└── controller/     # Endpoints RESTful HTTP/JSON
    ├── EquipeController.java
    ├── CategoriaController.java
    ├── UsuarioController.java
    └── ChamadoController.java
```

## Modelo de Domínio e Mapeamento ORM

O domínio representa um **Sistema de Abertura e Acompanhamento de Chamados de Suporte de TI** com **4 entidades JPA**:

1. **`Equipe`** (`equipes`): equipes técnicas responsáveis pelo atendimento (`Suporte Nível 1`, `Redes e Conectividade`, `Sistemas Corporativos`).
2. **`Categoria`** (`categorias`): classificação dos chamados (`Hardware`, `Impressoras`, `Rede e Internet`, `Sistemas Internos`), com relacionamento `@ManyToOne` para `Equipe` (`equipe_responsavel_id`).
3. **`Usuario`** (`usuarios`): solicitantes, técnicos, atendentes e administradores (`PerfilUsuario`), com relacionamento opcional `@ManyToOne` para `Equipe` (`equipe_id`).
4. **`Chamado`** (`chamados`): solicitações de suporte com protocolo automático (`CH-YYYYMMDD-XXXX`), prioridade (`Prioridade`), ciclo de vida (`StatusChamado`) e relacionamentos `@ManyToOne` para `solicitante` (`Usuario`), `tecnico` (`Usuario`), `categoria` (`Categoria`) e `equipe` (`Equipe`).

## Banco de Dados H2

Configurado em `src/main/resources/application.properties` com geração automática de tabelas (`spring.jpa.hibernate.ddl-auto=create-drop`) e carga inicial via `src/main/resources/data.sql`:

- **Console Web H2:** `http://localhost:8081/h2-console`
- **JDBC URL:** `jdbc:h2:mem:chamadostidb`
- **User Name:** `sa`
- **Password:** *(em branco)*

## Como Executar e Testar

```bash
# Executar os testes automatizados (valida esquema H2, ORM e endpoints REST)
./mvnw test

# Iniciar a aplicação (porta 8081)
./mvnw spring-boot:run
```

## Principais Endpoints RESTful

| Recurso | Métodos | Rota Base |
| :--- | :--- | :--- |
| Equipes | `GET`, `POST`, `PUT`, `DELETE` | `/api/equipes` |
| Categorias | `GET`, `POST`, `PUT`, `DELETE` | `/api/categorias` |
| Usuários | `GET`, `POST`, `PUT`, `DELETE` | `/api/usuarios` |
| Chamados | `GET`, `POST`, `PUT`, `PATCH /status`, `DELETE` | `/api/chamados` |

### Exemplo — Abrir Chamado (`POST /api/chamados`)

```json
{
  "titulo": "Monitor secundário sem sinal de vídeo",
  "descricao": "O segundo monitor não liga após troca de mesa.",
  "equipamento": "MON-DELL-01",
  "setor": "Financeiro",
  "prioridade": "MEDIA",
  "solicitante": { "id": 3 },
  "categoria": { "id": 1 }
}
```
