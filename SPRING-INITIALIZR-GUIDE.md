# 🚀 Guia Spring Initializr - Criação Automática de Projetos

## 📋 Índice
1. [Spring Initializr via Site](#spring-initializr-via-site)
2. [Via Linha de Comando](#via-linha-de-comando)
3. [Via IDEs](#via-ides)
4. [Comparação Manual vs Automático](#comparação-manual-vs-automático)
5. [Estratégia Híbrida](#estratégia-híbrida-recomendada)
6. [Outras Ferramentas](#outras-ferramentas-úteis)
7. [Template Pronto](#template-pronto)
8. [Comandos Rápidos](#comandos-rápidos)

---

## 🌐 **Spring Initializr via Site (Método Mais Simples)**

### **URL Oficial**
```
https://start.spring.io/
```

### **Configuração para Replicar Nosso Projeto**
```
Project:        Maven
Language:       Java  
Spring Boot:    3.1.x (ou mais recente)
Group:          com.example
Artifact:       docker-java-app
Name:           docker-java-app
Package name:   com.example.dockerapp
Packaging:      Jar
Java:           17
```

### **Dependências Essenciais**
- ✅ **Spring Web** → APIs REST + Tomcat embutido
- ✅ **Spring Boot Actuator** → Endpoints de monitoramento
- ✅ **Thymeleaf** → Templates HTML dinâmicos
- ✅ **Spring Boot DevTools** → Hot reload para desenvolvimento

### **Processo**
1. Acesse https://start.spring.io/
2. Configure os campos acima
3. Selecione as dependências
4. **Clique "Generate"** → baixa arquivo ZIP
5. Extraia o ZIP → projeto pronto!

---

## 🖥️ **Via Linha de Comando**

### **Usando cURL (Linux/Mac/WSL)**
```bash
# Gerar projeto completo
curl https://start.spring.io/starter.zip \
  -d type=maven-project \
  -d language=java \
  -d bootVersion=3.1.5 \
  -d baseDir=docker-java-app \
  -d groupId=com.example \
  -d artifactId=docker-java-app \
  -d name=docker-java-app \
  -d description="Docker+Java+Spring+Boot" \
  -d packageName=com.example.dockerapp \
  -d packaging=jar \
  -d javaVersion=17 \
  -d dependencies=web,actuator,thymeleaf,devtools \
  -o docker-java-app.zip

# Extrair e usar
unzip docker-java-app.zip
cd docker-java-app
```

### **Usando PowerShell (Windows)**
```powershell
# Download do projeto
Invoke-WebRequest -Uri "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=3.1.5&baseDir=docker-java-app&groupId=com.example&artifactId=docker-java-app&name=docker-java-app&description=Docker+Java+Spring+Boot&packageName=com.example.dockerapp&packaging=jar&javaVersion=17&dependencies=web,actuator,thymeleaf,devtools" -OutFile "docker-java-app.zip"

# Extrair
Expand-Archive -Path "docker-java-app.zip" -DestinationPath "."
cd docker-java-app
```

---

## 💻 **Via IDEs**

### **IntelliJ IDEA**
1. **File** → **New** → **Project**
2. Selecione **Spring Initializr**
3. Configure:
   - Server URL: `https://start.spring.io`
   - Group: `com.example`
   - Artifact: `docker-java-app`
   - Type: `Maven`
   - Language: `Java`
   - Packaging: `Jar`
   - Java Version: `17`
4. **Next** → Selecione dependências:
   - Spring Web
   - Spring Boot Actuator  
   - Thymeleaf
   - Spring Boot DevTools
5. **Next** → **Finish**

### **Visual Studio Code**
1. Instalar extensão **"Spring Boot Extension Pack"**
2. **Ctrl+Shift+P** → **"Spring Initializr: Generate a Maven Project"**
3. Siga o wizard:
   - Selecione versão Spring Boot
   - Configure Group ID, Artifact ID
   - Selecione dependências
   - Escolha pasta de destino

### **Eclipse/Spring Tool Suite**
1. **File** → **New** → **Spring Starter Project**
2. Configure dados do projeto
3. **Next** → Selecione dependências
4. **Finish**

---

## 🔄 **Comparação: Manual vs Automático**

### **✅ Vantagens Spring Initializr**
```
✅ Gera estrutura Maven correta automaticamente
✅ pom.xml com dependências compatíveis (sem conflitos)
✅ application.properties/application.yml base
✅ Classe Main com @SpringBootApplication configurada
✅ Estrutura de testes unitários básicos
✅ .gitignore Maven padrão (ignora target/, *.class, etc)
✅ README.md com instruções básicas
✅ Zero configuração - funciona imediatamente
✅ Garante compatibilidade entre versões
✅ Atualizado com práticas atuais Spring Boot
```

### **❌ Desvantagens vs Manual**
```
❌ Menos controle granular
❌ Pode incluir dependências desnecessárias
❌ Estrutura "engessada" (padrão Spring Boot)
❌ Menos aprendizado sobre configurações internas
```

### **✅ Vantagens Projeto Manual (como fizemos)**
```
✅ Controle total de cada dependência
✅ Entendimento profundo de cada configuração
✅ Aprendizado completo do Maven + Spring Boot
✅ Flexibilidade total na estrutura
✅ Conhecimento de troubleshooting
```

### **❌ Desvantagens Manual**
```
❌ Muito mais trabalhoso
❌ Risco de incompatibilidade entre versões
❌ Precisa conhecer todas as dependências necessárias
❌ Configuração manual propensa a erros
❌ Tempo gasto em configuração vs desenvolvimento
```

---

## 🎯 **Estratégia Híbrida (Recomendada)**

### **Para Aprendizado**
```
1. Crie 1-2 projetos MANUALMENTE (como fizemos)
   ↓ Entende Maven + Spring Boot + Docker profundamente
   
2. Use Spring Initializr para próximos projetos
   ↓ Foca no desenvolvimento, não na configuração
   
3. Customize conforme necessário
   ↓ Adiciona Docker, Controllers específicos, etc.
```

### **Processo Híbrido**
```bash
# 1. Gerar base com Spring Initializr
curl "https://start.spring.io/starter.zip?..." -o base-project.zip
unzip base-project.zip

# 2. Adicionar estrutura Docker do projeto atual
cp Dockerfile base-project/
cp docker-compose.yml base-project/
cp .dockerignore base-project/

# 3. Copiar Controllers específicos
cp -r src/main/java/*/controller base-project/src/main/java/*/

# 4. Adaptar configurações
cp src/main/resources/application.yml base-project/src/main/resources/
cp src/main/resources/templates/* base-project/src/main/resources/templates/
```

---

## 🛠️ **Outras Ferramentas Úteis**

### **Spring Boot CLI**
```bash
# Instalar via SDKMAN
curl -s "https://get.sdkman.io" | bash
sdk install springboot

# Criar projeto
spring init --dependencies=web,actuator,thymeleaf \
  --java-version=17 \
  --type=maven-project \
  --group-id=com.example \
  --artifact-id=docker-java-app \
  docker-java-app

cd docker-java-app
```

### **Maven Archetype**
```bash
# Gerar estrutura básica Maven
mvn archetype:generate \
  -DgroupId=com.example \
  -DartifactId=docker-java-app \
  -DarchetypeArtifactId=maven-archetype-quickstart \
  -DinteractiveMode=false

cd docker-java-app
# Depois adicionar dependências Spring Boot manualmente no pom.xml
```

### **JHipster (Para Aplicações Complexas)**
```bash
# Instalar JHipster
npm install -g generator-jhipster

# Criar aplicação full-stack
mkdir minha-app
cd minha-app
jhipster

# Gera: Backend + Frontend + Docker + Banco + Testes + CI/CD
```

### **Spring Boot Docker Images Oficiais**
```bash
# Usar imagem base Spring Boot
FROM springio/gs-spring-boot-docker

# Ou Maven + Spring Boot helper
FROM maven:3.8.6-openjdk-17-slim AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-jre-slim
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

---

## 📋 **Template Pronto - Configuração Exata**

### **URL Direta (Copy & Paste)**
```
https://start.spring.io/#!type=maven-project&language=java&platformVersion=3.1.5&packaging=jar&jvmVersion=17&groupId=com.example&artifactId=docker-java-app&name=docker-java-app&description=Docker%20Java%20Web%20App&packageName=com.example.dockerapp&dependencies=web,actuator,thymeleaf,devtools
```

### **Configuração Manual no Site**
```
Project:            Maven
Language:           Java
Spring Boot:        3.1.5
Project Metadata:
├── Group:          com.example
├── Artifact:       docker-java-app
├── Name:           docker-java-app
├── Description:    Docker Java Web App
├── Package name:   com.example.dockerapp
├── Packaging:      Jar
└── Java:           17

Dependencies:
├── Spring Web              (Starter for building web apps)
├── Spring Boot Actuator    (Production-ready features)
├── Thymeleaf              (Modern server-side template engine)
└── Spring Boot DevTools    (Developer tools for fast app restarts)
```

### **Estrutura Gerada**
```
docker-java-app/
├── src/
│   ├── main/
│   │   ├── java/com/example/dockerapp/
│   │   │   └── DockerJavaAppApplication.java  # Classe principal
│   │   └── resources/
│   │       ├── application.properties         # Configurações
│   │       ├── static/                       # CSS, JS, imagens
│   │       └── templates/                    # Templates Thymeleaf
│   └── test/
│       └── java/com/example/dockerapp/
│           └── DockerJavaAppApplicationTests.java
├── pom.xml                                   # Dependências Maven
├── .gitignore                               # Git ignore padrão
└── README.md                                # Documentação básica
```

---

## 🚀 **Comandos Rápidos para Próximos Projetos**

### **Comando All-in-One (Linux/Mac/WSL)**
```bash
#!/bin/bash
# Script para criar projeto Spring Boot + Docker rapidamente

PROJECT_NAME="meu-novo-projeto"
GROUP_ID="com.exemplo"
PACKAGE_NAME="com.exemplo.meunovoprojeto"

# 1. Gerar base Spring Boot
curl "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=3.1.5&baseDir=${PROJECT_NAME}&groupId=${GROUP_ID}&artifactId=${PROJECT_NAME}&name=${PROJECT_NAME}&packageName=${PACKAGE_NAME}&packaging=jar&javaVersion=17&dependencies=web,actuator,thymeleaf,devtools" -o ${PROJECT_NAME}.zip

# 2. Extrair
unzip ${PROJECT_NAME}.zip
cd ${PROJECT_NAME}

# 3. Criar Dockerfile
cat > Dockerfile << 'EOF'
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apt-get update && apt-get install -y maven && \
    mvn clean package -DskipTests && \
    apt-get clean && rm -rf /var/lib/apt/lists/*
EXPOSE 8080
CMD ["java", "-jar", "target/*.jar"]
EOF

# 4. Criar docker-compose.yml
cat > docker-compose.yml << 'EOF'
version: '3.8'
services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
EOF

# 5. Pronto para usar!
echo "✅ Projeto ${PROJECT_NAME} criado!"
echo "🚀 Para executar: docker-compose up --build"
echo "🌐 Acesse: http://localhost:8080"
```

### **PowerShell (Windows)**
```powershell
# Função para criar projeto rapidamente
function New-SpringProject {
    param(
        [string]$ProjectName = "novo-projeto",
        [string]$GroupId = "com.exemplo"
    )
    
    $PackageName = $GroupId + "." + $ProjectName.Replace("-", "")
    $Url = "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=3.1.5&baseDir=$ProjectName&groupId=$GroupId&artifactId=$ProjectName&name=$ProjectName&packageName=$PackageName&packaging=jar&javaVersion=17&dependencies=web,actuator,thymeleaf,devtools"
    
    # Download
    Invoke-WebRequest -Uri $Url -OutFile "$ProjectName.zip"
    
    # Extrair
    Expand-Archive -Path "$ProjectName.zip" -DestinationPath "."
    Set-Location $ProjectName
    
    # Criar Dockerfile
    @"
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apt-get update && apt-get install -y maven && \
    mvn clean package -DskipTests
EXPOSE 8080
CMD ["java", "-jar", "target/*.jar"]
"@ | Out-File -FilePath "Dockerfile" -Encoding UTF8
    
    Write-Host "✅ Projeto $ProjectName criado!" -ForegroundColor Green
    Write-Host "🚀 Para executar: docker-compose up --build" -ForegroundColor Blue
}

# Usar: New-SpringProject -ProjectName "minha-app" -GroupId "com.minhaempresa"
```

---

## 🎓 **Recomendações por Cenário**

### **👨‍🎓 Para Estudantes (Aprendizado)**
```
1ª vez:  Manual completo (como fizemos)
2ª vez:  Spring Initializr + customização manual
3ª vez+: Spring Initializr sempre
```

### **👨‍💼 Para Projetos Profissionais**
```
Sempre:     Spring Initializr
Empresa:    Templates internos da empresa
Full-stack: JHipster ou equivalente
```

### **🏢 Para Empresas**
```
Criar templates corporativos baseados em Spring Initializr
+ Dependências internas
+ Configurações de segurança
+ Padrões de código
+ Docker/Kubernetes configurados
```

---

## 🔗 **Links Úteis**

- **Spring Initializr**: https://start.spring.io/
- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **Spring Boot Starters**: https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/#using.build-systems.starters
- **JHipster**: https://www.jhipster.tech/
- **Spring Boot CLI**: https://docs.spring.io/spring-boot/docs/current/reference/html/cli.html

---

## 💡 **Dicas Finais**

### **✅ Use Spring Initializr quando:**
- Começar projeto novo
- Precisar de setup rápido
- Trabalhar em equipe (padronização)
- Focar no desenvolvimento vs configuração

### **✅ Configure manualmente quando:**
- Aprender Spring Boot profundamente
- Precisar de controle granular
- Ter requisitos muito específicos
- Trabalhar com versões antigas/customizadas

### **🎯 Melhor Prática:**
**Spring Initializr para começar rápido + customização manual conforme necessário = Produtividade máxima! 🚀**

---

*Documento criado em: 2025-09-09*  
*Baseado no projeto: Docker Java Web App*