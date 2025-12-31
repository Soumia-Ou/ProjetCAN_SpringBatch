package org.can.projet_can.batch.reader;

import org.can.projet_can.model.entity.SpectatorEntry;
import org.springframework.batch.item.xml.StaxEventItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.stereotype.Component;

@Component
public class SpectatorXmlReader extends StaxEventItemReader<SpectatorEntry> {

    // Constructeur sans argument
    public SpectatorXmlReader() {
        super();

        // Valeur par défaut
        String xmlFilePath = "input/spectators.xml";

        System.out.println("=== CHARGEMENT XML ===");
        System.out.println("Chemin: " + xmlFilePath);

        // Test si le fichier existe
        ClassPathResource resource = new ClassPathResource(xmlFilePath);
        System.out.println("Fichier existe: " + resource.exists());
        System.out.println("Chemin absolu: " + resource.getPath());

        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setClassesToBeBound(SpectatorEntry.class);

        this.setResource(resource);
        this.setFragmentRootElementName("spectatorEntry");
        this.setUnmarshaller(marshaller);
        this.setName("spectatorXmlReader");
        this.setSaveState(false);
        this.setMaxItemCount(100);

        System.out.println("Fichier XML configuré avec succès");
    }

    @Value("${file.input.xml:input/spectators.xml}")
    public void setXmlFilePath(String xmlFilePath) {
        System.out.println("Configuration du chemin XML: " + xmlFilePath);
    }
}