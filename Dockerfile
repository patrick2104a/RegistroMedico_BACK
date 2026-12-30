# ---- Etapa de build ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Copiamos primero solo lo necesario para resolver dependencias: si el código fuente cambia pero
# el pom.xml no, Docker reusa esta capa cacheada en vez de volver a descargar todo Maven Central.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
# git en Windows no siempre preserva el bit de ejecución de mvnw — se fuerza acá en vez de
# depender de que el archivo lo traiga bien puesto al clonarlo en un builder Linux (ej. Render).
RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline -B

COPY src ./src
RUN ./mvnw clean package -DskipTests -B

# ---- Etapa de runtime ----
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app

# Usuario no-root: si alguien compromete la app, no corre como root dentro del contenedor
RUN addgroup --system spring && adduser --system --ingroup spring spring
USER spring:spring

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
