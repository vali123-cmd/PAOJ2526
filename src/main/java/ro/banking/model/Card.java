package ro.banking.model;

import java.time.LocalDate;
import java.util.Objects;

public class Card {
    private Long id;
    private String numar;          // 16 cifre
    private Long contId;
    private LocalDate dataExpirare;
    private String tip;            // DEBIT / CREDIT

    public Card(Long id, String numar, Long contId, LocalDate dataExpirare, String tip) {
        this.id = id; this.numar = numar; this.contId = contId;
        this.dataExpirare = dataExpirare; this.tip = tip;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumar() { return numar; }
    public Long getContId() { return contId; }
    public LocalDate getDataExpirare() { return dataExpirare; }
    public String getTip() { return tip; }

    @Override public String toString() {
        return String.format("Card[%s, cont=%d, exp=%s, %s]",
                numar.substring(0,4) + "********" + numar.substring(12), contId, dataExpirare, tip);
    }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Card c)) return false;
        return Objects.equals(numar, c.numar);
    }
    @Override public int hashCode() { return Objects.hash(numar); }
}
