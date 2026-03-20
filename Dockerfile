# Estágio de compilação (Pesado)
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
# Baixar dependências primeiro acelera o cache do build nas próximas vezes
COPY pom.xml .
RUN mvn dependency:go-offline

# Copia projeto e cria o pacote final .JAR
COPY src src
RUN mvn clean package -DskipTests

# Estágio de Execução (Leve)
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Copio apenas o JAR (sem código fonte Java) do estágio "build" 
COPY --from=build /app/target/exercicio3-1.0-SNAPSHOT-jar-with-dependencies.jar ./app.jar

# Para o exercício, devemos permitir que o código leia fisicamente a pasta de resources
COPY --from=build /app/src/main/resources ./src/main/resources

EXPOSE 6789

# Comando para ligar a nossa plataforma
CMD ["java", "-jar", "app.jar"]
