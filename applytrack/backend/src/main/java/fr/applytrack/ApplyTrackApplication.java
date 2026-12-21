package fr.applytrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée de l'appli.
 * @SpringBootApplication = "Spring, lance tout et scanne mes packages".
 * Le main() c'est comme en cours de Java : c'est lui qui démarre tout.
 */
@SpringBootApplication
public class ApplyTrackApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApplyTrackApplication.class, args);
    }
}
