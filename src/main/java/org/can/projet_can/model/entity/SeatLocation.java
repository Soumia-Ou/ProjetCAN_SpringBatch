package org.can.projet_can.model.entity;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@Entity
@Table(name = "seat_location")
@XmlRootElement(name = "seatLocation")
@XmlAccessorType(XmlAccessType.FIELD)
public class SeatLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tribune", length = 50)
    private String tribune;

    @Column(name = "bloc", length = 10)
    private String bloc;

    @Column(name = "rang")
    private Integer rang;

    @Column(name = "siege")
    private Integer siege;

    // Getters & Setters
    public Long getId() { return id; }

    public String getTribune() { return tribune; }
    public void setTribune(String tribune) {
        this.tribune = tribune;
    }

    public String getBloc() {
        return bloc;
    }
    public void setBloc(String bloc) {
        this.bloc = bloc;
    }

    public Integer getRang() {
        return rang;
    }
    public void setRang(Integer rang) {
        this.rang = rang;
    }

    public Integer getSiege() {
        return siege;
    }
    public void setSiege(Integer siege) {
        this.siege = siege;
    }
}
