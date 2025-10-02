# 🐳 Guia Completo: Docker com Java Spring Boot

## 📋 Índice
1. [Como Foi Construído](#como-foi-construído)
2. [Estrutura do Projeto](#estrutura-do-projeto)
3. [Comandos Docker Essenciais](#comandos-docker-essenciais)
4. [Como Rodar Aplicações no Docker](#como-rodar-aplicações-no-docker)
5. [Exemplos Práticos](#exemplos-práticos)
6. [Troubleshooting](#troubleshooting)

---

## 🏗️ Como Foi Construído

### **Passo 1: Aplicação Java Básica → Spring Boot Web**
```
Console App → REST API → Web Interface
     ↓            ↓            ↓
   Main.java → Controllers → HTML + APIs
```

### **Passo 2: Containerização Progressive**
```
Local Java → Dockerfile → Docker Compose
     ↓           ↓             ↓
  mvn clean → docker build → docker-compose up
```

### **Passo 3: Orquestração Multi-Container**
```
Java App Isolado → Java + Redis → Rede + Volumes
       ↓              ↓              ↓
   Uma aplicação → Dois containers → Comunicação interna
```

---

## 📁 Estrutura do Projeto

```
Test-Docker/
├── 🔧 CONFIGURAÇÃO
│   ├── pom.xml                     # Maven: dependências + build
│   ├── Dockerfile                  # Como criar container
│   ├── docker-compose.yml          # Orquestração multi-container
│   └── .dockerignore              # Arquivos ignorados no build
│
├── ☕ CÓDIGO JAVA
│   └── src/main/java/com/example/dockerapp/
│       ├── Main.java               # Spring Boot - ponto de entrada
│       └── controller/
│           ├── SystemController.java    # APIs sistema (/api/system/*)
│           ├── DataController.java      # CRUD completo (/api/data/*)
│           └── HomeController.java      # Página web (/)
│
├── 🌐 RECURSOS WEB
│   └── src/main/resources/
│       ├── application.yml         # Configurações Spring Boot
│       └── templates/
│           └── index.html          # Página web principal
│
├── 🏗️ BUILD MAVEN (Criada Automaticamente)
│   └── target/                     # ⚠️ NÃO EXISTE inicialmente
│       ├── classes/                # Bytecode compilado (.class)
│       ├── maven-status/           # Status da compilação Maven
│       └── docker-java-app-1.0.0.jar  # JAR executável final
│
└── 📚 DOCUMENTAÇÃO
    ├── CLAUDE.md                   # Histórico detalhado
    └── GUIA-DOCKER-JAVA.md        # Este guia
```

### 🎯 **A Pasta `target/` - Coração do Build Maven**

A pasta `target/` é **fundamental** mas **não existe** até executar Maven. Entenda seu papel:

#### **❌ Estado Inicial (Sem Build)**
```
Test-Docker/
├── src/
├── pom.xml
└── (SEM target/)  ← Pasta não existe ainda
```

#### **✅ Após Maven Build**
```bash
# Maven roda (local ou no Docker)
mvn clean package -DskipTests

# Resultado: target/ é criada
Test-Docker/
├── src/
├── pom.xml  
└── target/  ← Agora existe!
    ├── classes/com/example/dockerapp/
    │   ├── Main.class              # Main.java → bytecode
    │   └── controller/
    │       ├── SystemController.class
    │       ├── DataController.class  
    │       └── HomeController.class
    │
    └── docker-java-app-1.0.0.jar  # Aplicação completa + dependências
```

#### **🐳 Como Funciona no Docker**
```dockerfile
# Dockerfile executa:
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests  # ← Aqui target/ é criada DENTRO do container

# CMD usa o JAR da target/
CMD ["java", "-jar", "target/docker-java-app-1.0.0.jar"]
```

#### **🔄 Processo Completo Maven → Docker**
1. **Docker Build** → Maven roda **dentro do container**
2. **Maven compila** → `.java` vira `.class` em `target/classes/`
3. **Maven empacota** → Cria `target/docker-java-app-1.0.0.jar` (Fat JAR)
4. **CMD executa** → `java -jar target/docker-java-app-1.0.0.jar`
5. **Aplicação roda** → Spring Boot inicia usando bytecode da target/

---

## 🚀 Comandos Docker Essenciais

### **Comandos Básicos**
```bash
# Verificar Docker funcionando
docker --version
docker-compose --version

# Listar imagens locais
docker images

# Listar containers rodando
docker ps

# Listar todos containers (parados + rodando)
docker ps -a

# Ver uso de espaço Docker
docker system df
```

### **Build e Execução**
```bash
# Build manual da imagem
docker build -t docker-java-app .

# Executar container individual
docker run -p 8080:8080 --name meu-java-app docker-java-app

# Docker Compose - método recomendado
docker-compose up --build     # Build + iniciar com logs
docker-compose up -d --build  # Build + iniciar em background
docker-compose down           # Parar e remover containers
```

### **Monitoramento e Debug**
```bash
# Ver logs em tempo real
docker-compose logs -f java-app

# Ver logs do Redis
docker-compose logs -f redis

# Acessar shell do container
docker exec -it docker-java-app bash

# Ver recursos usados pelos containers
docker stats

# Inspecionar container em detalhes
docker inspect docker-java-app
```

### **Gerenciamento de Dados**
```bash
# Listar volumes
docker volume ls

# Ver detalhes de um volume
docker volume inspect test-docker_app-logs

# Backup de volume (logs da aplicação)
docker run --rm -v test-docker_app-logs:/source -v $(pwd):/backup alpine tar czf /backup/app-logs.tar.gz -C /source .

# Limpar volumes não utilizados
docker volume prune
```

---

## 🐳 Como Rodar Aplicações no Docker

### **Método 1: Docker Compose (Recomendado)**
```bash
# 1. Navegar para pasta do projeto
cd D:\Estudo\Java\Test-Docker

# 2. Build e iniciar todos os serviços
docker-compose up --build

# 3. Acessar aplicação
# Browser: http://localhost:8080
# APIs: http://localhost:8080/api/system/info

# 4. Parar aplicação
# Ctrl+C (se rodando em primeiro plano)
# ou
docker-compose down
```

### **Método 2: Docker Run Manual**
```bash
# 1. Build da imagem
docker build -t minha-java-app .

# 2. Criar rede para comunicação
docker network create minha-rede

# 3. Iniciar Redis
docker run -d \
  --name meu-redis \
  --network minha-rede \
  -p 6379:6379 \
  redis:7-alpine

# 4. Iniciar aplicação Java
docker run -d \
  --name minha-java-app \
  --network minha-rede \
  -p 8080:8080 \
  -e JAVA_OPTS="-Xmx512m -Xms256m" \
  -e APP_NAME="Minha App Docker" \
  minha-java-app

# 5. Verificar se está rodando
curl http://localhost:8080/api/system/health
```

### **Método 3: Desenvolvimento com Hot Reload**
```bash
# Para desenvolvimento, manter código fora do container
docker run -d \
  --name java-dev \
  -p 8080:8080 \
  -v $(pwd):/workspace \
  -w /workspace \
  openjdk:17-jdk-slim \
  ./mvnw spring-boot:run
```

---

## 💡 Exemplos Práticos

### **Exemplo 1: Aplicação Simples (Um Container)**
```bash
# Dockerfile básico
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/app.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]

# Build e run
docker build -t simples-app .
docker run -p 8080:8080 simples-app
```

### **Exemplo 2: Aplicação com Banco (Multi-Container)**
```yaml
# docker-compose.yml
version: '3.8'
services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - DATABASE_URL=jdbc:postgresql://db:5432/myapp
    depends_on:
      - db
  
  db:
    image: postgres:15
    environment:
      - POSTGRES_DB=myapp
      - POSTGRES_USER=user
      - POSTGRES_PASSWORD=pass
    volumes:
      - db-data:/var/lib/postgresql/data

volumes:
  db-data:
```

### **Exemplo 3: Aplicação com Nginx (Load Balancer)**
```yaml
# docker-compose.yml para produção
version: '3.8'
services:
  nginx:
    image: nginx:alpine
    ports:
      - "80:80"
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf
    depends_on:
      - app1
      - app2

  app1:
    build: .
    environment:
      - SERVER_PORT=8080

  app2:
    build: .
    environment:
      - SERVER_PORT=8080
```

---

## 🔧 Comandos Específicos para Este Projeto

### **Inicialização Completa**
```bash
# Clone ou navegue para o diretório
cd D:\Estudo\Java\Test-Docker

# Primeira execução (build completo)
docker-compose up --build

# Execuções seguintes (mais rápida)
docker-compose up
```

### **Desenvolvimento e Testes**
```bash
# Rodar em background para liberar terminal
docker-compose up -d

# Testar APIs com curl
curl http://localhost:8080/api/system/info
curl http://localhost:8080/api/data
curl -X POST http://localhost:8080/api/data \
  -H "Content-Type: application/json" \
  -d '{"nome": "Teste", "tipo": "Example"}'

# Ver logs da aplicação
docker-compose logs -f java-app

# Reiniciar apenas a aplicação Java (sem Redis)
docker-compose restart java-app
```

### **Manutenção e Limpeza**
```bash
# Parar tudo
docker-compose down

# Parar e remover volumes (CUIDADO: perde dados)
docker-compose down -v

# Rebuild forçado (ignora cache)
docker-compose build --no-cache
docker-compose up

# Limpeza geral do Docker
docker system prune -a
```

---

## 🌐 URLs de Acesso

### **Interface Web**
- **🏠 Página Principal**: http://localhost:8080
- **📋 Documentação Interativa**: Todos os links testáveis na página

### **APIs REST**
- **📊 Info Sistema**: http://localhost:8080/api/system/info
- **❤️ Health Check**: http://localhost:8080/api/system/health
- **📋 Listar Dados**: http://localhost:8080/api/data
- **🔍 Buscar por ID**: http://localhost:8080/api/data/1
- **📈 Estatísticas**: http://localhost:8080/api/data/stats

### **Monitoramento**
- **🔧 Spring Actuator**: http://localhost:8080/actuator
- **💊 Health Oficial**: http://localhost:8080/actuator/health
- **📊 Métricas**: http://localhost:8080/actuator/metrics

### **Ferramentas Externas**
- **🔴 Redis**: localhost:6379 (usar RedisInsight ou redis-cli)

---

## 🧪 Testando a Aplicação

### **Testes via Browser**
1. Acesse http://localhost:8080
2. Clique nos botões de teste na página
3. Veja as respostas JSON diretamente

### **Testes via cURL**
```bash
# GET - Informações do sistema
curl -s http://localhost:8080/api/system/info | jq

# GET - Listar dados
curl -s http://localhost:8080/api/data | jq

# POST - Criar novo registro
curl -X POST http://localhost:8080/api/data \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Docker Hub",
    "tipo": "Registry",
    "ativo": true
  }' | jq

# PUT - Atualizar registro
curl -X PUT http://localhost:8080/api/data/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Docker Atualizado",
    "tipo": "Container Engine",
    "ativo": true
  }' | jq

# DELETE - Remover registro
curl -X DELETE http://localhost:8080/api/data/1

# GET - Estatísticas
curl -s http://localhost:8080/api/data/stats | jq
```

### **Testes via Postman/Insomnia**
Importe esta collection:
```json
{
  "info": {"name": "Docker Java API"},
  "requests": [
    {
      "name": "System Info",
      "method": "GET",
      "url": "http://localhost:8080/api/system/info"
    },
    {
      "name": "Create Data",
      "method": "POST",
      "url": "http://localhost:8080/api/data",
      "headers": {"Content-Type": "application/json"},
      "body": "{\"nome\": \"Test\", \"tipo\": \"API\", \"ativo\": true}"
    }
  ]
}
```

---

## 🐛 Troubleshooting

### **Problema: Container não inicia**
```bash
# Verificar logs de erro
docker-compose logs java-app

# Verificar se porta está ocupada
netstat -an | findstr 8080  # Windows
lsof -i :8080               # Linux/Mac

# Forçar rebuild
docker-compose build --no-cache
```

### **Problema: Aplicação retorna 404**
```bash
# Verificar se aplicação subiu corretamente
curl http://localhost:8080/actuator/health

# Verificar endpoints disponíveis
docker-compose logs java-app | grep "Mapped"
```

### **Problema: Erro de memória**
```bash
# Aumentar memória no docker-compose.yml
environment:
  - JAVA_OPTS=-Xmx1024m -Xms512m

# Ou liberar memória do sistema
docker system prune
```

### **Problema: Containers não se comunicam**
```bash
# Verificar rede
docker network ls
docker network inspect test-docker_app-network

# Testar comunicação interna
docker exec -it docker-java-app ping redis
```

### **Problema: Volumes não persistem dados**
```bash
# Verificar volumes
docker volume ls
docker volume inspect test-docker_app-logs

# Ver conteúdo do volume
docker run --rm -it -v test-docker_app-logs:/data alpine ls -la /data
```

---

## 🎯 Cenários de Uso

### **Desenvolvimento Local**
```bash
# Hot reload com volume mount
docker run -p 8080:8080 \
  -v $(pwd):/app \
  -w /app \
  openjdk:17 \
  ./mvnw spring-boot:run
```

### **Teste/Homologação**
```bash
# Ambiente completo com dados de teste
docker-compose -f docker-compose.test.yml up -d
```

### **Produção**
```bash
# Com configurações otimizadas
docker-compose -f docker-compose.prod.yml up -d

# Com monitoramento
docker-compose -f docker-compose.yml -f docker-compose.monitoring.yml up -d
```

---

## 📚 Próximos Passos

### **Nível Básico → Intermediário**
1. **Adicionar PostgreSQL**: Substituir dados em memória por banco real
2. **Implementar autenticação**: Spring Security + JWT
3. **Criar testes**: JUnit + TestContainers
4. **Adicionar cache**: Redis integration no Spring Boot

### **Nível Intermediário → Avançado**
1. **CI/CD Pipeline**: GitHub Actions + Docker Hub
2. **Monitoramento**: Prometheus + Grafana + Jaeger
3. **Load Balancer**: Nginx + múltiplas instâncias
4. **Service Mesh**: Istio para microserviços

### **Comandos para Evoluir**
```bash
# Adicionar PostgreSQL
echo "
  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: myapp
      POSTGRES_USER: user  
      POSTGRES_PASSWORD: pass
    ports:
      - "5432:5432"
" >> docker-compose.yml

# Adicionar monitoramento
docker-compose -f docker-compose.yml -f monitoring.yml up -d
```

---

## 🎓 Conceitos Aprendidos

### **Docker Core**
- ✅ **Containers vs VMs**: Isolamento leve vs virtualização completa
- ✅ **Images vs Containers**: Template vs instância em execução
- ✅ **Dockerfile**: Como criar imagens customizadas
- ✅ **Layers**: Cache e otimização de build
- ✅ **Volumes**: Persistência de dados
- ✅ **Networks**: Comunicação entre containers

### **Docker Compose**
- ✅ **Multi-container**: Orquestração de aplicações complexas
- ✅ **Service Discovery**: Containers se encontram por nome
- ✅ **Environment Variables**: Configuração por ambiente
- ✅ **Dependencies**: Ordem de inicialização
- ✅ **Health Checks**: Monitoramento automático

### **Spring Boot + Docker**
- ✅ **Fat JAR**: Aplicação auto-contida
- ✅ **Tomcat Embutido**: Servidor web interno
- ✅ **Actuator**: Endpoints de monitoramento
- ✅ **Profiles**: Configuração por ambiente
- ✅ **Graceful Shutdown**: Finalização limpa

---

## 📦 **Entendendo a Pasta `target/` em Detalhes**

### **🚫 Por que `target/` não aparece no repositório?**

```bash
# .gitignore padrão Maven
target/          # Pasta é ignorada pelo Git
*.class         # Bytecode não vai pro repositório  
*.jar           # JARs compilados não sobem
*.log           # Logs de build não sobem

# Motivos:
# ✅ target/ é GERADA, não escrita manualmente
# ✅ Pode ter gigabytes (dependências + bytecode)
# ✅ Varia por SO (Windows/Linux/Mac podem gerar diferente)
# ✅ Build deve ser reproduzível em qualquer ambiente
```

### **🔍 Explorando `target/` no Container Docker**

```bash
# 1. Garantir que container está rodando
docker-compose up -d

# 2. Acessar shell do container
docker exec -it docker-java-app bash

# 3. Explorar estrutura completa da target/
cd /app
tree target/  # ou ls -la target/ se tree não estiver disponível

# 4. Ver tamanho dos arquivos
du -sh target/*
# Resultado esperado:
# 50M    target/docker-java-app-1.0.0.jar  ← Fat JAR com tudo
# 4K     target/classes/                    ← Bytecode das suas classes
# 1K     target/maven-status/               ← Metadata Maven

# 5. Investigar o Fat JAR
jar -tf target/docker-java-app-1.0.0.jar | head -20
# Mostra conteúdo:
# META-INF/MANIFEST.MF
# BOOT-INF/classes/com/example/dockerapp/Main.class
# BOOT-INF/lib/spring-boot-*.jar
# BOOT-INF/lib/jackson-*.jar
```

### **⚙️ Lifecycle Completo: Código → Container**

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   DESENVOLVIMENTO  │    │    DOCKER BUILD     │    │    CONTAINER       │
│                 │    │                  │    │                 │
│ Main.java       │───▶│ mvn compile      │───▶│ Main.class      │
│ Controller.java │    │ ↓                │    │ Controller.class│
│ pom.xml         │    │ target/classes/  │    │ (em memória)    │
│                 │    │ ↓                │    │                 │
│                 │    │ mvn package      │    │ java -jar       │
│                 │    │ ↓                │    │ ↓               │
│                 │    │ target/*.jar     │    │ Spring Boot     │
│                 │    │                  │    │ rodando...      │
└─────────────────┘    └──────────────────┘    └─────────────────┘
```

### **🎭 Build Time vs Runtime**

#### **BUILD TIME (durante `docker build`)**
```bash
# O que acontece DENTRO do container durante build:
FROM openjdk:17-jdk-slim  # Imagem base com Maven
WORKDIR /app
COPY pom.xml .            # Copia configuração Maven
COPY src ./src            # Copia código fonte

# AQUI É ONDE A MÁGICA ACONTECE:
RUN mvn clean package -DskipTests
# ↓ Maven executa:
# 1. Baixa dependências (Spring Boot, Jackson, etc)
# 2. Compila .java → .class em target/classes/
# 3. Empacota tudo em target/docker-java-app-1.0.0.jar
# 4. JAR contém: suas classes + todas dependências

EXPOSE 8080
CMD ["java", "-jar", "target/docker-java-app-1.0.0.jar"]
```

#### **RUNTIME (quando container roda)**
```bash
# Container inicia e executa:
java -jar target/docker-java-app-1.0.0.jar

# JVM carrega:
# 1. Main.class da target/ 
# 2. Spring Boot framework
# 3. Controllers compilados
# 4. Tomcat embutido
# 5. Aplicação fica ativa servindo HTTP
```

### **🔍 Comandos para Investigar `target/`**

```bash
# COMPARAR: Build local vs Docker
# 1. Build local (se tiver Maven instalado)
mvn clean package -DskipTests
ls -lah target/

# 2. Build Docker  
docker-compose up --build
docker exec -it docker-java-app ls -lah /app/target/

# ANALISAR: Conteúdo do Fat JAR
# Ver arquivos dentro do JAR
docker exec -it docker-java-app jar -tf /app/target/docker-java-app-1.0.0.jar | grep -E "(Main|Controller)"

# COMPARAR: Tamanhos
# JAR vs código fonte
docker exec -it docker-java-app du -sh /app/src /app/target/*.jar
# src: ~10KB (código fonte)
# jar: ~50MB (código + dependências)

# VERIFICAR: Manifest do JAR (ponto de entrada)
docker exec -it docker-java-app jar -xf /app/target/docker-java-app-1.0.0.jar META-INF/MANIFEST.MF
docker exec -it docker-java-app cat META-INF/MANIFEST.MF
# Resultado mostra:
# Main-Class: org.springframework.boot.loader.JarLauncher
# Start-Class: com.example.dockerapp.Main
```

### **🚀 Otimizações Docker com `target/`**

#### **Multi-Stage Build (Avançado)**
```dockerfile
# Build stage - Maven completo + código fonte
FROM openjdk:17-jdk-slim AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime stage - Apenas JAR final + JRE
FROM openjdk:17-jre-slim
WORKDIR /app
COPY --from=builder /app/target/docker-java-app-1.0.0.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]

# VANTAGEM: Imagem final não tem Maven, código fonte, target/classes
# Reduz de ~300MB para ~150MB
```

#### **Cache Otimizado**
```dockerfile
# Otimização: dependências primeiro, código depois
COPY pom.xml .
RUN mvn dependency:go-offline  # Baixa dependências (layer cacheada)

COPY src ./src                 # Código fonte (muda mais frequente)  
RUN mvn package -DskipTests    # Compilação (reutiliza dependências)

# VANTAGEM: Se apenas código mudar, dependências são reutilizadas do cache
```

### **🐛 Problemas Comuns com `target/`**

#### **Problema: JAR não é criado**
```bash
# Diagnóstico
docker-compose logs java-app | grep ERROR
docker exec -it docker-java-app ls -la /app/

# Possíveis causas:
# - Erro de compilação Java
# - pom.xml malformado  
# - Dependências não encontradas
# - Falta memória durante build
```

#### **Problema: `target/` existe mas está vazia**
```bash
# Verificar se Maven rodou
docker exec -it docker-java-app ls -la /app/target/

# Se vazia, Maven falhou - ver logs:
docker-compose build --no-cache
```

#### **Problema: JAR existe mas não executa**
```bash
# Testar JAR manualmente
docker exec -it docker-java-app java -jar /app/target/docker-java-app-1.0.0.jar

# Verificar Main-Class no manifest
docker exec -it docker-java-app jar -xf /app/target/docker-java-app-1.0.0.jar META-INF/MANIFEST.MF
docker exec -it docker-java-app cat META-INF/MANIFEST.MF
```

---

## 📞 Comandos de Referência Rápida

```bash
# INICIAR PROJETO
docker-compose up --build

# PARAR PROJETO  
docker-compose down

# VER LOGS
docker-compose logs -f java-app

# REBUILD FORÇADO
docker-compose build --no-cache && docker-compose up

# LIMPEZA COMPLETA
docker-compose down -v
docker system prune -a

# DEBUG CONTAINER
docker exec -it docker-java-app bash
docker inspect docker-java-app
docker stats docker-java-app

# BACKUP DADOS
docker run --rm -v test-docker_app-logs:/source -v $(pwd):/backup alpine tar czf /backup/backup.tar.gz -C /source .
```

---

**🎉 Parabéns! Você agora sabe como construir, configurar e executar aplicações Java no Docker de forma completa e profissional.**

*Documento criado em: 2025-09-09*  
*Projeto: Docker Java Web App com Spring Boot*