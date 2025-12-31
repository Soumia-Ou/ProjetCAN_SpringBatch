package org.can.projet_can.batch.reader;

import org.can.projet_can.model.entity.SpectatorEntry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.batch.item.json.JacksonJsonObjectReader;
import org.springframework.batch.item.json.JsonItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class SpectatorJsonReader extends JsonItemReader<SpectatorEntry> {

    // Constructeur sans argument
    public SpectatorJsonReader() {
        super();

        // Utilisez @Value sur une méthode setter ou utilisez une valeur par défaut
        String jsonFilePath = "input/spectators.json"; // Valeur par défaut

        System.out.println("=== CHARGEMENT JSON ===");
        System.out.println("Chemin: " + jsonFilePath);

        // Test si le fichier existe
        ClassPathResource resource = new ClassPathResource(jsonFilePath);
        System.out.println("Fichier existe: " + resource.exists());
        System.out.println("Chemin absolu: " + resource.getPath());

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        JacksonJsonObjectReader<SpectatorEntry> jsonObjectReader =
                new JacksonJsonObjectReader<>(SpectatorEntry.class);
        jsonObjectReader.setMapper(objectMapper);

        this.setResource(resource);
        this.setJsonObjectReader(jsonObjectReader);
        this.setName("spectatorJsonReader");
        this.setSaveState(false);
        this.setMaxItemCount(100);

        System.out.println("Fichier JSON configuré avec succès");
    }

    @Value("${file.input.json:input/spectators.json}")
    public void setJsonFilePath(String jsonFilePath) {
        System.out.println("Configuration du chemin JSON: " + jsonFilePath);
    }
}