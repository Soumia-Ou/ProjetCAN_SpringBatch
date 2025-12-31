package org.can.projet_can.model.adapter;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class LocalDateTimeAdapter extends XmlAdapter<String, LocalDateTime> {

    // Formatter pour ISO 8601
    private final DateTimeFormatter isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    // Formatter alternatif pour format sans secondes
    private final DateTimeFormatter noSecondsFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Override
    public LocalDateTime unmarshal(String value) throws Exception {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        String trimmedValue = value.trim();

        try {
            // Essayer le format ISO complet avec secondes
            return LocalDateTime.parse(trimmedValue, isoFormatter);
        } catch (DateTimeParseException e1) {
            try {
                // Essayer sans secondes
                if (trimmedValue.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}$")) {
                    return LocalDateTime.parse(trimmedValue, noSecondsFormatter);
                }
                // Essayer sans "T"
                else if (trimmedValue.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}")) {
                    trimmedValue = trimmedValue.replace(" ", "T");
                    return LocalDateTime.parse(trimmedValue, isoFormatter);
                }
            } catch (DateTimeParseException e2) {
                throw new IllegalArgumentException(
                        "Impossible de parser la date: " + value +
                                ". Format attendu: yyyy-MM-dd'T'HH:mm:ss ou yyyy-MM-dd'T'HH:mm", e2);
            }
        }

        throw new IllegalArgumentException("Format de date non supporté: " + value);
    }

    @Override
    public String marshal(LocalDateTime value) throws Exception {
        if (value == null) {
            return null;
        }
        return value.format(isoFormatter);
    }
}
