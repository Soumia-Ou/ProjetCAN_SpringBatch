package org.can.projet_can.batch.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.can.projet_can.batch.processor.SpectatorProcessor;
import org.can.projet_can.batch.writer.SpectatorEntryWriter;
import org.can.projet_can.model.entity.SeatLocation;
import org.can.projet_can.model.entity.SpectatorEntry;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.json.JacksonJsonObjectReader;
import org.springframework.batch.item.json.JsonItemReader;
import org.springframework.batch.item.xml.StaxEventItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.transaction.PlatformTransactionManager;
import jakarta.xml.bind.annotation.adapters.XmlAdapter;
import org.can.projet_can.model.adapter.LocalDateTimeAdapter;
import java.util.Map;
import java.util.HashMap;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.List;

@Configuration
public class JobConfig {

    @Autowired
    private SpectatorProcessor spectatorProcessor;

    @Autowired
    private SpectatorEntryWriter spectatorEntryWriter;

    @Value("${file.input.json}")
    private String jsonFilePath;

    @Value("${file.input.xml}")
    private String xmlFilePath;

    // JOB PRINCIPAL
    @Bean
    public Job importSpectatorJob(JobRepository jobRepository,
                                  Step importJsonStep,
                                  Step importXmlStep) {
        System.out.println("*** CONFIGURATION DU JOB BATCH ***");
        System.out.println("Chemin JSON: " + jsonFilePath);
        System.out.println("Chemin XML: " + xmlFilePath);

        return new JobBuilder("importSpectatorJob", jobRepository)
                .start(importJsonStep)
                .next(importXmlStep)
                .build();
    }

    // STEP POUR JSON
    @Bean
    public Step importJsonStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager,
                               JsonItemReader<SpectatorEntry> jsonItemReader) {
        System.out.println("=== CONFIGURATION STEP JSON ===");

        return new StepBuilder("importJsonStep", jobRepository)
                .<SpectatorEntry, SpectatorEntry>chunk(10, transactionManager)
                .reader(jsonItemReader)
                .processor(spectatorProcessor)
                .writer(spectatorEntryWriter)

                .faultTolerant()
                .retry(Exception.class)
                .retryLimit(3)
                .skip(Exception.class)
                .skipLimit(10)

                .build();
    }


    // STEP POUR XML
    @Bean
    public Step importXmlStep(JobRepository jobRepository,
                              PlatformTransactionManager transactionManager,
                              StaxEventItemReader<SpectatorEntry> xmlItemReader) {
        System.out.println("=== CONFIGURATION STEP XML ===");

        return new StepBuilder("importXmlStep", jobRepository)
                .<SpectatorEntry, SpectatorEntry>chunk(10, transactionManager)
                .reader(xmlItemReader)
                .processor(spectatorProcessor)
                .writer(spectatorEntryWriter)

                .faultTolerant()
                .retry(Exception.class)
                .retryLimit(3)
                .skip(Exception.class)
                .skipLimit(10)

                .build();
    }


    // READER JSON
    @Bean
    @StepScope
    public JsonItemReader<SpectatorEntry> jsonItemReader() {
        System.out.println("=== CREATION JSON READER ===");
        System.out.println("Chemin configuré: " + jsonFilePath);

        // Recherche du fichier
        Resource resource = findResource(jsonFilePath, "JSON");
        if (resource == null) {
            throw new RuntimeException("Fichier JSON introuvable: " + jsonFilePath +
                    "\nRecherché dans: input/, classpath:, src/main/resources/");
        }

        System.out.println("Fichier JSON trouvé: " + getResourceInfo(resource));

        // Configuration de l'ObjectMapper
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

        // Création du JsonObjectReader
        JacksonJsonObjectReader<SpectatorEntry> jsonObjectReader =
                new JacksonJsonObjectReader<>(SpectatorEntry.class);
        jsonObjectReader.setMapper(objectMapper);

        // Création du JsonItemReader
        JsonItemReader<SpectatorEntry> reader = new JsonItemReader<>();
        reader.setResource(resource);
        reader.setJsonObjectReader(jsonObjectReader);
        reader.setName("jsonItemReader");
        reader.setSaveState(true);
        reader.setMaxItemCount(100);
        reader.setCurrentItemCount(0);

        // Test de la lecture
        testJsonReader(resource, objectMapper);

        System.out.println("JSON Reader créé avec succès ✓");
        return reader;
    }

    // READER XML

    @Bean
    @StepScope
    public StaxEventItemReader<SpectatorEntry> xmlItemReader() {
        System.out.println("=== CREATION XML READER (JAXB avec adaptateur) ===");
        System.out.println("Chemin configuré: " + xmlFilePath);

        // Recherche du fichier
        Resource resource = findResource(xmlFilePath, "XML");
        if (resource == null) {
            throw new RuntimeException("Fichier XML introuvable: " + xmlFilePath);
        }

        System.out.println("Fichier XML trouvé: " + getResourceInfo(resource));

        // Configuration du marshaller JAXB AVEC ADAPTATEUR
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setClassesToBeBound(SpectatorEntry.class, SeatLocation.class);

        // Créer un tableau d'adaptateurs (CORRECTION ICI)
        XmlAdapter<?, ?>[] adaptersArray = new XmlAdapter<?, ?>[]{
                new LocalDateTimeAdapter()
        };

        // Configurer les propriétés JAXB
        Map<String, Object> jaxbProperties = new HashMap<>();
        jaxbProperties.put(jakarta.xml.bind.Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);

        // Passer les adaptateurs au marshaller (CORRECT)
        marshaller.setAdapters(adaptersArray);
        marshaller.setMarshallerProperties(jaxbProperties);

        try {
            marshaller.afterPropertiesSet(); // Initialisation obligatoire
            System.out.println("Marshaller JAXB avec adaptateur initialisé ✓");
        } catch (Exception e) {
            System.err.println("Erreur initialisation marshaller: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur initialisation marshaller XML", e);
        }

        // Création du StaxEventItemReader
        StaxEventItemReader<SpectatorEntry> reader = new StaxEventItemReader<>();
        reader.setResource(resource);
        reader.setFragmentRootElementName("spectatorEntry"); // Doit correspondre à @XmlRootElement
        reader.setUnmarshaller(marshaller);
        reader.setName("xmlItemReader");
        reader.setSaveState(true);
        reader.setMaxItemCount(100);

        // Ajouter un listener pour debug
        reader.setStrict(false); // Moins strict sur la validation XML

        System.out.println("XML Reader avec JAXB+Adaptateur créé avec succès ✓");

        // Test de validation
        testXmlStructure(resource);

        return reader;
    }

    // ========== MÉTHODES UTILITAIRES ==========

    /**
     * Teste la structure du fichier XML pour debug
     */
    private void testXmlStructure(Resource resource) {
        try {
            System.out.println("\nTest structure XML...");
            String content = new String(resource.getInputStream().readAllBytes());

            // Afficher les 500 premiers caractères pour debug
            System.out.println("Extrait XML (500 premiers caractères):");
            System.out.println(content.substring(0, Math.min(content.length(), 500)));

            // Vérifier la présence des balises clés
            if (content.contains("<spectatorEntry>")) {
                System.out.println("✓ Balise <spectatorEntry> trouvée");
            } else {
                System.err.println("✗ BALISE <spectatorEntry> NON TROUVÉE!");
                System.err.println("La balise racine devrait être <spectatorEntry>");
            }

            if (content.contains("entryTime")) {
                System.out.println("✓ Champ entryTime trouvé");
                // Trouver un exemple de date
                int dateStart = content.indexOf("entryTime") + 10;
                int dateEnd = content.indexOf("</", dateStart);
                if (dateStart < dateEnd && dateStart > 0) {
                    String dateExample = content.substring(dateStart, dateEnd).replace(">", "");
                    System.out.println("✓ Exemple de date: " + dateExample);
                }
            }

        } catch (Exception e) {
            System.err.println("Erreur test XML: " + e.getMessage());
        }
    }
    /**
     * Recherche un fichier dans plusieurs emplacements possibles
     */
    private Resource findResource(String filePath, String fileType) {
        System.out.println("\nRecherche du fichier " + fileType + "...");

        // Liste des emplacements à tester
        List<String> locations = Arrays.asList(
                filePath,                                  // Chemin exact
                "input/" + filePath,                       // Dans dossier input
                "src/main/resources/" + filePath,          // Dans resources
                "src/main/resources/input/" + filePath,    // Dans resources/input
                "classpath:" + filePath,                   // Classpath direct
                "classpath:input/" + filePath              // Classpath input
        );

        for (String location : locations) {
            try {
                Resource resource;

                if (location.startsWith("classpath:")) {
                    resource = new ClassPathResource(location.substring(10));
                } else if (new File(location).exists()) {
                    resource = new FileSystemResource(location);
                } else {
                    resource = new ClassPathResource(location);
                }

                if (resource.exists()) {
                    System.out.println("✓ Trouvé à: " + location);
                    return resource;
                } else {
                    System.out.println("✗ Non trouvé: " + location);
                }
            } catch (Exception e) {
                // Ignorer et continuer
            }
        }

        return null;
    }

    /**
     * Obtient les informations d'une ressource
     */
    private String getResourceInfo(Resource resource) {
        try {
            StringBuilder info = new StringBuilder();
            info.append("\n  - Existe: ").append(resource.exists());

            if (resource.exists()) {
                if (resource.isFile()) {
                    info.append("\n  - Type: Fichier système");
                }
                if (resource.isReadable()) {
                    info.append("\n  - Lisible: OUI");
                }
                try {
                    info.append("\n  - URI: ").append(resource.getURI());
                    info.append("\n  - Taille: ").append(resource.contentLength()).append(" octets");
                } catch (Exception e) {
                    info.append("\n  - Erreur info: ").append(e.getMessage());
                }
            }
            return info.toString();
        } catch (Exception e) {
            return "Erreur récupération info: " + e.getMessage();
        }
    }

    /**
     * Teste la lecture JSON pour vérifier que le fichier est valide
     */
    private void testJsonReader(Resource resource, ObjectMapper objectMapper) {
        try {
            System.out.println("\nTest de lecture JSON...");

            if (!resource.exists()) {
                System.err.println("ERREUR: Le fichier n'existe pas!");
                return;
            }

            if (!resource.isReadable()) {
                System.err.println("ERREUR: Le fichier n'est pas lisible!");
                return;
            }

            // Essayer de lire le fichier
            SpectatorEntry[] entries = objectMapper.readValue(
                    resource.getInputStream(),
                    SpectatorEntry[].class
            );

            System.out.println("✓ Test JSON réussi!");
            System.out.println("✓ Fichier contient " + entries.length + " entrée(s)");

            if (entries.length > 0) {
                SpectatorEntry first = entries[0];
                System.out.println("✓ Exemple première entrée:");
                System.out.println("  - ID: " + first.getSpectatorId());
                System.out.println("  - Match: " + first.getMatchId());
                System.out.println("  - Date: " + first.getEntryTime());
            }

        } catch (Exception e) {
            System.err.println("✗ ERREUR test JSON: " + e.getMessage());
            System.err.println("  Cause: " + (e.getCause() != null ? e.getCause().getMessage() : "null"));

            // Afficher plus de détails pour le débogage
            System.err.println("\nDétails du fichier JSON:");
            try {
                String content = new String(resource.getInputStream().readAllBytes());
                System.err.println("Contenu (premiers 500 caractères):");
                System.err.println(content.substring(0, Math.min(content.length(), 500)));
            } catch (Exception ex) {
                System.err.println("Impossible de lire le contenu: " + ex.getMessage());
            }

            throw new RuntimeException("Fichier JSON invalide", e);
        }
    }
}