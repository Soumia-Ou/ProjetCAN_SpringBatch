package org.can.projet_can.model.entity;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.time.LocalDateTime;

@Entity
@Table(name = "spectator_stats")
@XmlRootElement(name = "SpectatorStats")
@XmlAccessorType(XmlAccessType.FIELD)
public class SpectatorStats {

    @Id
    @Column(name = "spectator_id", length = 50)
    private String spectatorId;

    @Column(name = "total_matches")
    private int totalMatches;

    @Column(name = "behaviour_category", length = 50)
    private String behaviourCategory;

    @Column(name = "nationality", length = 100)
    private String nationality;

    @Column(name = "ticket_type", length = 50)
    private String ticketType;

    @Column(name = "avg_arrival_minutes")
    private Integer averageArrivalMinutes;

    @Column(name = "min_arrival")
    private Integer minArrivalMinutes;

    @Column(name = "max_arrival")
    private Integer maxArrivalMinutes;

    @Column(name = "first_match_date")
    private LocalDateTime firstMatchDate;

    @Column(name = "last_match_date")
    private LocalDateTime lastMatchDate;

    @Column(name = "gate_most_used", length = 50)
    private String gateMostUsed;

    @Column(name = "tribune_most_used", length = 50)
    private String tribuneMostUsed;

    @Column(name = "fidelity_rate")
    private Double fidelityRate;

    @Column(name = "ranking_position")
    private Integer rankingPosition;

    // Constructeurs
    public SpectatorStats() {}

    public SpectatorStats(String spectatorId) {
        this.spectatorId = spectatorId;
    }

    // Getters & Setters
    public String getSpectatorId() { return spectatorId; }
    public void setSpectatorId(String spectatorId) { this.spectatorId = spectatorId; }

    public int getTotalMatches() { return totalMatches; }
    public void setTotalMatches(int totalMatches) { this.totalMatches = totalMatches; }

    public String getBehaviourCategory() {
        if (behaviourCategory == null) {
            return calculateBehaviourCategory();
        }
        return behaviourCategory;
    }

    public void setBehaviourCategory(String behaviourCategory) {
        this.behaviourCategory = behaviourCategory;
    }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public String getTicketType() { return ticketType; }
    public void setTicketType(String ticketType) { this.ticketType = ticketType; }

    public Integer getAverageArrivalMinutes() { return averageArrivalMinutes; }
    public void setAverageArrivalMinutes(Integer averageArrivalMinutes) { this.averageArrivalMinutes = averageArrivalMinutes; }

    public Integer getMinArrivalMinutes() { return minArrivalMinutes; }
    public void setMinArrivalMinutes(Integer minArrivalMinutes) { this.minArrivalMinutes = minArrivalMinutes; }

    public Integer getMaxArrivalMinutes() { return maxArrivalMinutes; }
    public void setMaxArrivalMinutes(Integer maxArrivalMinutes) { this.maxArrivalMinutes = maxArrivalMinutes; }

    public LocalDateTime getFirstMatchDate() { return firstMatchDate; }
    public void setFirstMatchDate(LocalDateTime firstMatchDate) { this.firstMatchDate = firstMatchDate; }

    public LocalDateTime getLastMatchDate() { return lastMatchDate; }
    public void setLastMatchDate(LocalDateTime lastMatchDate) { this.lastMatchDate = lastMatchDate; }

    public String getGateMostUsed() { return gateMostUsed; }
    public void setGateMostUsed(String gateMostUsed) { this.gateMostUsed = gateMostUsed; }

    public String getTribuneMostUsed() { return tribuneMostUsed; }
    public void setTribuneMostUsed(String tribuneMostUsed) { this.tribuneMostUsed = tribuneMostUsed; }

    public Double getFidelityRate() { return fidelityRate; }
    public void setFidelityRate(Double fidelityRate) { this.fidelityRate = fidelityRate; }

    public Integer getRankingPosition() { return rankingPosition; }
    public void setRankingPosition(Integer rankingPosition) { this.rankingPosition = rankingPosition; }

    // Méthode de calcul de la catégorie comportementale
    private String calculateBehaviourCategory() {
        if (totalMatches == 0) return "Inconnu";
        if (totalMatches == 1) return "Première visite";
        if (totalMatches <= 3) return "Spectateur occasionnel";
        if (totalMatches <= 6) return "Spectateur régulier";
        return "Super fan";
    }

    // Méthode pour mettre à jour la catégorie
    public void updateBehaviourCategory() {
        this.behaviourCategory = calculateBehaviourCategory();
    }
}