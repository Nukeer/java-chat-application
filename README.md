# 🚀 Chat Application - Spring Boot + WebSocket

Um sistema completo de chat em tempo real com autenticação JWT, salas de conversa e mensagens privadas, desenvolvido com Spring Boot e WebSocket.

## 📋 Índice

- [Sobre o Projeto](#sobre-o-projeto)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Funcionalidades](#funcionalidades)
- [Pré-requisitos](#pré-requisitos)
- [Instalação e Configuração](#instalação-e-configuração)
- [Documentação da API](#documentação-da-api)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Endpoints Disponíveis](#endpoints-disponíveis)
- [WebSocket](#websocket)
- [Próximos Passos](#próximos-passos)
- [Contribuição](#contribuição)

## 🎯 Sobre o Projeto

Este é um sistema de chat em tempo real que combina:
- **Backend robusto** com Spring Boot, segurança JWT e WebSocket
- **Banco de dados PostgreSQL** para persistência de mensagens e usuários
- **Documentação Swagger** completa da API
- **Preparação para Angular 17** no frontend

O projeto está pronto para produção com autenticação segura, comunicação em tempo real e arquitetura escalável.

## 🛠️ Tecnologias

### Backend
- **Java 17** - Linguagem principal
- **Spring Boot 3.5.x** - Framework principal
- **Spring Security** - Segurança e autenticação
- **Spring WebSocket** - Comunicação em tempo real
- **PostgreSQL** - Banco de dados relacional
- **JWT** - Tokens de autenticação
- **Swagger/OpenAPI** - Documentação da API
- **Maven** - Gerenciamento de dependências

### Ferramentas
- **Git** - Controle de versão
- **Docker** - Containerização (opcional)
- **IntelliJ IDEA** - IDE recomendada

### Camadas do Backend
- **Controller Layer** - Endpoints REST e WebSocket
- **Service Layer** - Lógica de negócios
- **Repository Layer** - Acesso a dados
- **Security Layer** - Autenticação e autorização
- **WebSocket Layer** - Comunicação em tempo real

## ✨ Funcionalidades

### ✅ Implementadas
- [x] **Autenticação JWT** com cookies HTTP-only
- [x] **Registro e login** de usuários
- [x] **WebSocket** para mensagens em tempo real
- [x] **Salas de conversa** (públicas e privadas)
- [x] **Mensagens privadas** entre usuários
- [x] **Histórico de mensagens** com paginação
- [x] **Documentação Swagger** completa
- [x] **Tratamento de erros** global
- [x] **CORS** configurado para Angular

### 🔄 Em Desenvolvimento
- [ ] **Indicador de "usuário digitando"**
- [ ] **Notificações de mensagens**
- [ ] **Upload de arquivos** em mensagens

## 📦 Pré-requisitos

### Obrigatórios
- **Java 17** ou superior
- **Maven 3.8+**
- **PostgreSQL 12+**


### Opcionais
- **Docker** e Docker Compose
- **Postman** ou Insomnia para testes
- **Git** para controle de versão

## 🔧 Instalação e Configuração

### 1. Clone o repositório
```bash
git clone https://github.com/Nukeer/java-chat-application.git
cd java-chat-application
```

### 2. Configure o banco de dados PostgreSQL
```bash
# Criar banco de dados
createdb chat_db

# Configurar usuário (opcional)
createuser -P chat_user
```

### 3. Configure o application.properties
Edite o arquivo `src/main/resources/application.properties`:
```properties
# Banco de dados
spring.datasource.url=jdbc:postgresql://localhost:5432/chat_db
spring.datasource.username=seu_usuario
spring.datasource.password=sua_senha
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# JWT
app.jwt.secret=sua_chave_secreta_super_segura_aqui_minimo_256_bits
app.jwt.expiration=86400000

# WebSocket
spring.websocket.message-size-limit=65536
spring.websocket.send-time-limit=20000

# Swagger
springdoc.api-docs.path=/v3/api-docs
springdoc.swagger-ui.path=/swagger-ui/index.html

# Servidor
server.port=8080
```

### 4. Compile e execute a aplicação
```bash
# Compilar
mvn clean install

# Executar
mvn spring-boot:run

# Ou usar o wrapper
./mvnw spring-boot:run        # Linux/Mac
./mvnw.cmd spring-boot:run   # Windows
```

### 5. Verifique se está funcionando
```bash
# Testar conexão
curl http://localhost:8080/api/auth/validate

# Testar WebSocket
curl http://localhost:8080/ws-connect/info
```

## 📚 Documentação da API

### Swagger UI
Acesse a documentação interativa da API:
- **URL**: http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

### Endpoints Principais
- **Autenticação**: `/api/auth/**`
- **Usuários**: `/api/user/**`
- **Mensagens**: `/api/messages/**`
- **Salas**: `/api/rooms/**`
- **WebSocket**: `/ws-connect`

## 📁 Estrutura do Projeto

```
src/
├── main/
│   ├── java/com/felipebaehr/Chat/
│   │   ├── config/          # Configurações (Security, WebSocket, Swagger)
│   │   ├── controller/      # Controllers REST e WebSocket
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── entity/         # Entidades JPA
│   │   ├── exception/      # Exceções e handlers
│   │   ├── repository/     # Repositórios Spring Data
│   │   ├── security/       # Configurações de segurança
│   │   ├── service/        # Lógica de negócios
│   │   └── util/           # Utilitários (JWT, Cookies)
│   └── resources/
│       ├── application.properties
│       └── static/         # Arquivos estáticos (se houver)
└── test/                   # Testes unitários e integração
```

## 🔌 Endpoints Disponíveis

### 🔐 Autenticação
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/auth/register` | Registrar novo usuário |
| POST | `/api/auth/login` | Fazer login (retorna cookies) |
| POST | `/api/auth/logout` | Fazer logout (limpa cookies) |
| POST | `/api/auth/refresh` | Renovar token JWT |
| GET | `/api/auth/validate` | Validar token atual |

### 👤 Usuários
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/user/profile` | Obter perfil do usuário autenticado |
| GET | `/api/user/search` | Buscar usuários por nome/email |

### 💬 Mensagens
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/messages/history/{roomId}` | Histórico de mensagens da sala |
| GET | `/api/messages/private/{userId}` | Mensagens privadas com usuário |
| POST | `/api/messages/send` | Enviar mensagem (via REST) |

### 🏠 Salas
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/rooms` | Listar salas disponíveis |
| GET | `/api/rooms/{roomId}` | Detalhes da sala |
| POST | `/api/rooms` | Criar nova sala |
| POST | `/api/rooms/{roomId}/join` | Entrar na sala |
| POST | `/api/rooms/{roomId}/leave` | Sair da sala |

## 🌐 WebSocket

### Configuração
O WebSocket está configurado com STOMP sobre SockJS para máxima compatibilidade.

### Endpoints de Conexão
- **WebSocket**: `ws://localhost:8080/ws-connect`
- **SockJS**: `http://localhost:8080/ws-connect`

### Destinos WebSocket
- **Aplicação**: `/app/chat.send`, `/app/chat.private`
- **Tópicos**: `/topic/room/{roomId}`, `/topic/user/{userId}`
- **Fila privada**: `/user/queue/messages`
- **Status**: `/topic/status`, `/user/queue/status`

### Exemplo de Mensagem STOMP
```json
{
  "roomId": "1",
  "content": "Olá, mundo!",
  "type": "CHAT",
  "senderId": "123",
  "timestamp": "2024-01-01T12:00:00"
}
```

### Destinos WebSocket
- **Aplicação**: `/app/chat.send`, `/app/chat.private`
- **Tópicos**: `/topic/room/{roomId}`, `/topic/user/{userId}`
- **Fila privada**: `/user/queue/messages`
- **Status**: `/topic/status`, `/user/queue/status`

## 🚀 Próximos Passos

### Melhorias Futuras
- [ ] **Upload de arquivos** em mensagens
- [ ] **Reações** a mensagens (like, emoji)
- [ ] **Edição e exclusão** de mensagens
- [ ] **Notificações push** (PWA)
- [ ] **Temas** claro/escuro
- [ ] **Internacionalização** (i18n)
- [ ] **Docker** containerização completa
- [ ] **Testes** automatizados (unitários e integração)

## 🤝 Contribuição

1. Fork o projeto
2. Crie sua feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

### Diretrizes de Código
- Seguir padrões RESTful
- Manter cobertura de testes > 80%
- Documentar novos endpoints
- Usar commits semânticos

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.

## 👥 Autores

- **Felipe Baehr** - *Desenvolvimento inicial* - [felipebaehr](https://github.com/Nukeer)

## 📞 Suporte

Para suporte, abra uma issue no GitHub ou entre em contato:
- Email: felipebaehr@gmail.com
- LinkedIn: [felipebaehr](https://linkedin.com/in/felipebaehr)

**⭐ Se este projeto foi útil, considere dar uma estrela no GitHub!**