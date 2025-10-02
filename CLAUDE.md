# 📋 Histórico do Projeto Docker Java Web

## 🎯 Objetivo do Projeto
Este projeto foi criado para estudar Docker com Java, evoluindo de uma aplicação console simples para uma **aplicação web completa** com Spring Boot que pode ser acessada via browser.

## 📁 Estrutura do Projeto
```
Test-Docker/
├── src/main/java/com/example/dockerapp/
│   ├── Main.java                           # Aplicação Spring Boot principal
│   └── controller/
│       ├── SystemController.java          # API para informações do sistema
│       ├── DataController.java            # CRUD completo de dados
│       └── HomeController.java            # Página inicial HTML
├── src/main/resources/
│   ├── application.yml                     # Configurações Spring Boot
│   └── templates/
│       └── index.html                      # Página web principal
├── pom.xml                                 # Maven com Spring Boot dependencies
├── Dockerfile                              # Container otimizado para web app
├── docker-compose.yml                      # Orquestração Java + Redis
├── .dockerignore                           # Exclusões do build Docker
└── CLAUDE.md                               # Este documento
```

## 🌐 Como Acessar a Aplicação Web

### 1. **Build e Inicialização**
```bash
# Build completo e iniciar todos os serviços
docker-compose up --build

# Iniciar em background (modo daemon)
docker-compose up -d --build
```

### 2. **Acessos via Browser**
- **🏠 Página Principal**: http://localhost:8080
- **📊 Info Sistema**: http://localhost:8080/api/system/info
- **❤️ Health Check**: http://localhost:8080/api/system/health
- **📋 Todos os Dados**: http://localhost:8080/api/data
- **📈 Estatísticas**: http://localhost:8080/api/data/stats
- **🔧 Actuator**: http://localhost:8080/actuator/health

### 3. **Comandos de Monitoramento**
```bash
# Ver logs em tempo real
docker-compose logs -f java-app

# Status dos containers
docker-compose ps

# Acessar container para debug
docker exec -it docker-java-app bash

# Parar todos os serviços
docker-compose down
```

## 🏗️ **ARQUITETURA DETALHADA - Como Cada Parte Funciona**

### **1. pom.xml - Gerenciador de Dependências Maven**
```xml
<!-- PAPEL: Define TODAS as bibliotecas que a aplicação precisa -->
<parent>
    <!-- Spring Boot Parent: Gerencia versões compatíveis automaticamente -->
    <!-- IMPORTÂNCIA: Evita conflitos de versão entre bibliotecas -->
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
</parent>

<!-- Spring Boot Web: Tomcat embutido + Spring MVC + JSON -->
<!-- IMPORTÂNCIA: Transforma aplicação em servidor web completo -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- Actuator: Endpoints de monitoramento automáticos -->
<!-- IMPORTÂNCIA: /actuator/health usado pelo Docker para verificar se app está viva -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```
**PAPEL NO DOCKER**: Maven baixa dependências durante `docker build`, criando JAR executável independente.

### **2. Main.java - Ponto de Entrada Spring Boot**
```java
@SpringBootApplication  // Combina @Configuration + @EnableAutoConfiguration + @ComponentScan
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);  // Inicia servidor Tomcat na porta 8080
    }
}
```
**FUNCIONAMENTO**:
1. **@SpringBootApplication**: Auto-detecta Controllers, Services, configurações
2. **SpringApplication.run()**: Inicializa container IoC, configura Tomcat, registra endpoints
3. **Container fica ativo**: Aplicação roda indefinidamente servindo HTTP requests

**PAPEL NO DOCKER**: Este é o processo principal do container - quando para, container para.

### **3. Controllers - Endpoints da API REST**

#### **SystemController** (`/api/system/*`)
```java
@RestController  // Retorna JSON automaticamente (não HTML)
@RequestMapping("/api/system")
public class SystemController {
    
    @GetMapping("/info")  // GET http://localhost:8080/api/system/info
    public ResponseEntity<Map<String, Object>> getSystemInfo() {
        // Coleta dados do Java, OS, Docker
        // Spring converte Map -> JSON automaticamente
    }
}
```
**PAPEL NO DOCKER**: Permite verificar se container está rodando corretamente, vendo hostname, variáveis de ambiente Docker.

#### **DataController** (`/api/data/*`)
```java
@RestController
@RequestMapping("/api/data")
public class DataController {
    
    @GetMapping           // GET /api/data - Lista tudo
    @GetMapping("/{id}")  // GET /api/data/1 - Item específico
    @PostMapping          // POST /api/data - Criar novo
    @PutMapping("/{id}")  // PUT /api/data/1 - Atualizar
    @DeleteMapping("/{id}") // DELETE /api/data/1 - Remover
}
```
**FUNCIONAMENTO**:
- **@PathVariable**: Extrai {id} da URL
- **@RequestBody**: Converte JSON recebido -> Object Java  
- **ResponseEntity**: Controla HTTP status (200, 201, 404)
- **Dados em memória**: Simula banco de dados para aprendizado

### **4. Dockerfile - Construção do Container**
```dockerfile
# LAYERED BUILD: Cada comando vira uma "camada" cacheável

FROM openjdk:17-jdk-slim           # Layer 1: SO + Java (reutilizada se não mudar)
WORKDIR /app                       # Layer 2: Cria diretório

COPY pom.xml .                     # Layer 3: Copia Maven config
COPY src ./src                     # Layer 4: Copia código fonte  
# OTIMIZAÇÃO: pom.xml separado permite cache se dependências não mudaram

RUN mvn clean package -DskipTests  # Layer 5: Compila aplicação Java -> JAR

EXPOSE 8080                        # Documentação: app usa porta 8080
ENV JAVA_OPTS="-Xmx512m -Xms256m" # Configuração JVM padrão

# Health Check: Docker verifica se app responde HTTP
HEALTHCHECK --interval=30s CMD curl -f http://localhost:8080/actuator/health

# Comando final: Inicia aplicação Spring Boot
CMD ["sh", "-c", "java $JAVA_OPTS -jar target/docker-java-app-1.0.0.jar"]
```

**PROCESSO BUILD**:
1. **Base Image**: Download OpenJDK 17 (se não existir)
2. **Copy Files**: Adiciona código ao container
3. **Maven Build**: Compila Java -> JAR executável
4. **Runtime Setup**: Define comando de inicialização

### **5. docker-compose.yml - Orquestração Multi-Container**
```yaml
services:
  java-app:
    build: .              # Usa Dockerfile local
    ports:
      - "8080:8080"       # CRÍTICO: Expõe aplicação para browser
    environment:
      - JAVA_OPTS=-Xmx512m  # Configuração JVM via variável
    volumes:
      - app-logs:/app/logs   # Logs persistem fora do container
    networks:
      - app-network          # Rede compartilhada com Redis
    depends_on:
      - redis               # Redis sobe antes da Java app

  redis:
    image: redis:7-alpine   # Imagem pronta (não build local)
    ports:
      - "6379:6379"        # Acesso externo ao Redis
    networks:
      - app-network         # Mesma rede - java-app acessa via "redis:6379"
    volumes:
      - redis-data:/data    # Dados Redis persistem
```

**COMUNICAÇÃO ENTRE CONTAINERS**:
- Java app pode acessar Redis via `redis:6379` (nome do service)
- Ambos na mesma rede Docker `app-network`
- Dados persistem em volumes gerenciados pelo Docker

## 💻 **Funcionalidades da Aplicação Web**

### **APIs REST Disponíveis**
1. **GET `/api/system/info`**: Informações detalhadas do sistema Java e Docker
2. **GET `/api/system/health`**: Health check customizado
3. **GET `/api/data`**: Lista todos dados (com filtro opcional `?tipo=Container`)
4. **GET `/api/data/{id}`**: Busca registro específico
5. **POST `/api/data`**: Cria novo registro (JSON no body)
6. **PUT `/api/data/{id}`**: Atualiza registro existente
7. **DELETE `/api/data/{id}`**: Remove registro
8. **GET `/api/data/stats`**: Estatísticas agregadas

### **Monitoramento Automático**
- **GET `/actuator/health`**: Health check oficial Spring Boot
- **GET `/actuator`**: Lista todos endpoints de monitoramento
- **Docker Health Check**: Verifica `/actuator/health` a cada 30s

### **Interface Web**
- **GET `/`**: Página HTML com documentação interativa
- **Links diretos**: Testa todos endpoints com um clique
- **Design responsivo**: Funciona em desktop e mobile

## 🔧 **Stack Tecnológica Completa**

### **Backend**
- **Java 17**: Linguagem moderna com recursos atuais
- **Spring Boot 3.1.5**: Framework web com auto-configuração
- **Spring MVC**: Padrão para APIs REST
- **Jackson**: Serialização/deserialização JSON automática
- **Tomcat Embutido**: Servidor web interno (não precisa instalar separado)
- **Spring Actuator**: Monitoramento e métricas prontas

### **Containerização**
- **Docker**: Isolamento da aplicação
- **Docker Compose**: Orquestração multi-container
- **Volumes**: Persistência de dados
- **Networks**: Comunicação entre containers
- **Health Checks**: Monitoramento automático

### **Infraestrutura**
- **Redis**: Cache/database em memória
- **Maven**: Build tool e gerenciamento de dependências
- **YAML**: Configurações Spring Boot
- **Thymeleaf**: Template engine para HTML

## 📝 **Logs de Mudanças**

### **2025-09-09 - EVOLUÇÃO PARA WEB APP** 🚀
- ✅ **Transformado em aplicação Spring Boot web**
- ✅ **pom.xml atualizado**: Dependências web + Actuator + DevTools
- ✅ **Controllers REST criados**: SystemController, DataController, HomeController
- ✅ **Página HTML**: Interface web interativa completa
- ✅ **application.yml**: Configurações Spring Boot detalhadas
- ✅ **Dockerfile otimizado**: Health checks + logs + comentários
- ✅ **docker-compose.yml melhorado**: Mapeamento de portas + redes + volumes
- ✅ **Documentação completa**: Cada estrutura explicada

### **2025-09-09 - Criação Inicial**
- ✅ Estrutura básica do projeto Maven criada
- ✅ Aplicação Java console implementada
- ✅ Dockerfile configurado com OpenJDK 17
- ✅ docker-compose.yml criado com serviços Java + Redis
- ✅ .dockerignore configurado

## 🎓 **Conceitos Docker Aprendidos**

### **Dockerfile Avançado**
- **FROM**: Imagem base otimizada (openjdk:17-jdk-slim)
- **WORKDIR**: Organização de arquivos no container
- **COPY (layered)**: Otimização de cache com ordem inteligente
- **RUN**: Comandos de build (Maven compile)
- **EXPOSE**: Documentação de portas
- **ENV**: Configuração via variáveis de ambiente
- **HEALTHCHECK**: Monitoramento automático da aplicação
- **CMD**: Comando de inicialização com variáveis

### **Docker Compose Produção**
- **services**: Definição de múltiplos containers
- **build vs image**: Dockerfile custom vs imagem pronta
- **ports**: Mapeamento host:container **OBRIGATÓRIO** para acesso web
- **environment**: Configuração por ambiente
- **volumes**: Persistência de logs e dados
- **networks**: Comunicação nomeada entre containers
- **depends_on**: Ordem de inicialização
- **restart policies**: Auto-restart para produção

### **Spring Boot + Docker**
- **JAR executável**: Uma única aplicação auto-contida
- **Tomcat embutido**: Servidor web interno, não precisa Apache/Nginx
- **Configuração por ambiente**: application.yml + variáveis Docker
- **Health checks**: Integração Docker + Spring Actuator
- **Logs estruturados**: Visibilidade em ambiente containerizado

## 🚀 **Como Usar Este Projeto**

### **1. Desenvolvimento Local**
```bash
# Build e run com logs visíveis
docker-compose up --build

# Acesso: http://localhost:8080
# Ctrl+C para parar
```

### **2. Produção (Background)**
```bash
# Iniciar em background
docker-compose up -d --build

# Verificar se está rodando
curl http://localhost:8080/api/system/health

# Ver logs se necessário
docker-compose logs -f java-app

# Parar quando quiser
docker-compose down
```

### **3. Testes das APIs**
```bash
# Informações do sistema
curl http://localhost:8080/api/system/info

# Listar dados
curl http://localhost:8080/api/data

# Criar novo registro
curl -X POST http://localhost:8080/api/data \
  -H "Content-Type: application/json" \
  -d '{"nome": "PostgreSQL", "tipo": "Database", "ativo": true}'

# Estatísticas
curl http://localhost:8080/api/data/stats
```

## 🐛 **Troubleshooting**

### **Container não inicia**
```bash
# Ver logs de erro
docker-compose logs java-app

# Verificar se porta está ocupada
netstat -an | findstr 8080    # Windows
lsof -i :8080                 # Linux/Mac
```

### **Aplicação não responde**
```bash
# Verificar health check
curl http://localhost:8080/actuator/health

# Verificar se container está rodando
docker ps

# Reiniciar se necessário
docker-compose restart java-app
```

### **Problemas de memória**
```bash
# Aumentar memória JVM no docker-compose.yml
environment:
  - JAVA_OPTS=-Xmx1024m -Xms512m
```

## 📋 **Próximos Passos Avançados**
- [ ] **Banco de dados**: Integrar PostgreSQL com JPA/Hibernate
- [ ] **Autenticação**: Spring Security + JWT
- [ ] **Testes**: JUnit + TestContainers
- [ ] **CI/CD**: GitHub Actions + Docker Hub
- [ ] **Monitoramento**: Prometheus + Grafana
- [ ] **Load Balancer**: Nginx + múltiplas instâncias Java

---
*Documento atualizado em: 2025-09-09 - Versão Web Completa*