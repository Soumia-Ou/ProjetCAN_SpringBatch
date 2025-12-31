package org.can.projet_can.model.dto;

public class SeatLocationDto {
    private String tribune;
    private String bloc;
    private Integer rang;
    private Integer siege;

    // Getters & Setters
    public String getTribune() { return tribune; }
    public void setTribune(String tribune) { this.tribune = tribune; }

    public String getBloc() { return bloc; }
    public void setBloc(String bloc) { this.bloc = bloc; }

    public Integer getRang() { return rang; }
    public void setRang(Integer rang) { this.rang = rang; }

    public Integer getSiege() { return siege; }
    public void setSiege(Integer siege) { this.siege = siege; }
}