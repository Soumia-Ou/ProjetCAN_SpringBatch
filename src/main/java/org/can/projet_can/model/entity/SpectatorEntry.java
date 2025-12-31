package org.can.projet_can.model.entity;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import org.can.projet_can.model.adapter.LocalDateTimeAdapter;  // Ajouter cet import

import java.time.LocalDateTime;

@Entity
@Table(name = "spectator_entry")
@XmlRootElement(name = "spectatorEntry")
@XmlAccessorType(XmlAccessType.FIELD)
public class SpectatorEntry {

    @Id
    @Column(name = "spectator_id", length = 50)
    private String spectatorId;

    @Column(name = "match_id", nullable = false, length = 50)
    private String matchId;

    @Column(name = "entry_time", nullable = false)
    @XmlJavaTypeAdapter(LocalDateTimeAdapter.class)
    private LocalDateTime entryTime;

    @Column(name = "gate", length = 50)
    private String gate;

    @Column(name = "ticket_number", length = 100)
    private String ticketNumber;

    @Column(name = "age")
    private Integer age;

    @Column(name = "nationality", length = 100)
    private String nationality;

    @Column(name = "ticket_type", length = 50)
    private String ticketType;

    // Relation avec SeatLocation
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "seat_location_id")
    private SeatLocation seatLocation;

    // Getters & Setters (inchangés)
    public String getSpectatorId() { return spectatorId; }
    public void setSpectatorId(String spectatorId) { this.spectatorId = spectatorId; }

    public String getMatchId() { return matchId; }
    public void setMatchId(String matchId) { this.matchId = matchId; }

    public LocalDateTime getEntryTime() { return entryTime; }
    public void setEntryTime(LocalDateTime entryTime) { this.entryTime = entryTime; }

    public String getGate() { return gate; }
    public void setGate(String gate) { this.gate = gate; }

    public String getTicketNumber() { return ticketNumber; }
    public void setTicketNumber(String ticketNumber) { this.ticketNumber = ticketNumber; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public String getTicketType() { return ticketType; }
    public void setTicketType(String ticketType) { this.ticketType = ticketType; }

    public SeatLocation getSeatLocation() { return seatLocation; }
    public void setSeatLocation(SeatLocation seatLocation) { this.seatLocation = seatLocation; }
}