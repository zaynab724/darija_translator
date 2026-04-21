package ma.project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * DarijaTranslatorApplication — Spring Boot entry point.
 *
 * Equivalent to RestApiApplication.java with @ApplicationPath from class,
 * but Spring Boot's embedded Tomcat starts automatically — no server setup needed.
 *
 * Run with:  mvn spring-boot:run
 * Or:        java -jar target/darija-translator-rest-service-1.0-SNAPSHOT.jar
 *
 * Base URL:  http://localhost:8080/darija-translator-rest-service/api/translator/
 */
@SpringBootApplication
public class DarijaTranslatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(DarijaTranslatorApplication.class, args);
    }
}
