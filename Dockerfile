# DOCKERFILE COMENTADO - Cada comando explicado
# ================================================

# FROM: Define imagem base do container
# IMPORTÂNCIA: openjdk:17-jdk-slim = Java 17 + Sistema Linux mínimo (~180MB)
# - "slim" = versão otimizada sem pacotes desnecessários
# - Escolha da versão Java deve combinar com pom.xml
FROM openjdk:17-jdk-slim

# WORKDIR: Define diretório padrão dentro do container
# IMPORTÂNCIA: Todos os comandos seguintes executam neste diretório
# - Organização: mantém arquivos da aplicação em local específico
# - Security: evita misturar com arquivos do sistema
WORKDIR /app

# COPY: Copia arquivos do host para o container
# IMPORTÂNCIA: Ordem otimizada para aproveitar cache do Docker
# - pom.xml primeiro: se dependências não mudaram, reutiliza layer cached
# - src depois: código muda mais frequente, invalida apenas layers necessárias
COPY pom.xml .
COPY src ./src

# RUN: Executa comandos durante BUILD do container
# IMPORTÂNCIA: Instala Maven e limpa cache para reduzir tamanho da imagem
# - apt-get update: atualiza lista de pacotes
# - apt-get install -y maven: instala Maven (sem interação)
# - apt-get clean + rm: remove cache para reduzir tamanho final
RUN apt-get update && \
    apt-get install -y maven && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

# RUN: Compila aplicação Java dentro do container
# IMPORTÂNCIA: Build acontece no ambiente final, garantindo compatibilidade
# - mvn clean: remove compilações anteriores
# - package: gera JAR executável
# - -DskipTests: pula testes (já rodaram no CI/CD idealmente)
RUN mvn clean package -DskipTests

# EXPOSE: Documenta que aplicação usa porta 8080
# IMPORTÂNCIA: Não publica porta automaticamente, é apenas documentação
# - Docker Compose ou docker run -p ainda precisam mapear porta
# - Facilita para outros desenvolvedores entenderem que porta usar
EXPOSE 8080

# Criar diretório para logs (será mapeado como volume)
# IMPORTÂNCIA: Persistência de logs fora do container
RUN mkdir -p /app/logs

# ENV: Define variáveis de ambiente padrão
# IMPORTÂNCIA: Configuração que pode ser sobrescrita no docker-compose
# - JAVA_OPTS: controla memória da JVM (-Xmx=máxima, -Xms=inicial)
# - APP_NAME: usado pela aplicação Spring Boot
ENV JAVA_OPTS="-Xmx512m -Xms256m"
ENV APP_NAME="Docker Java Web App"

# HEALTHCHECK: Define como Docker verifica se container está saudável
# IMPORTÂNCIA: Docker pode reiniciar container automaticamente se não passar
# - curl: faz requisição HTTP para endpoint de health
# - interval: verifica a cada 30s
# - timeout: aguarda 10s por resposta
# - retries: 3 tentativas antes de marcar como unhealthy
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# Instalar curl para health check
RUN apt-get update && apt-get install -y curl && apt-get clean

# CMD: Comando padrão quando container inicia
# IMPORTÂNCIA: Inicia aplicação Spring Boot
# - java -jar: executa JAR Spring Boot
# - $JAVA_OPTS: aplica configurações de memória definidas em ENV
# - target/docker-java-app-1.0.0.jar: JAR gerado pelo Maven
CMD ["sh", "-c", "java $JAVA_OPTS -jar target/docker-java-app-1.0.0.jar"]