package ro.banking.model;

import ro.banking.model.enums.TipTranzactie;
import ro.banking.ui.Printable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Tranzactie implements Printable {
    private Long id;
    private Long contSursaId;     
    private Long contDestinatieId; 
    private BigDecimal suma;
    private TipTranzactie tip;
    private LocalDateTime timestamp;
    private String descriere;

    public Tranzactie(Long id, Long contSursaId, Long contDestinatieId, BigDecimal suma,
                      TipTranzactie tip, LocalDateTime timestamp, String descriere) {
        this.id = id;
        this.contSursaId = contSursaId;
        this.contDestinatieId = contDestinatieId;
        this.suma = suma;
        this.tip = tip;
        this.timestamp = timestamp == null ? LocalDateTime.now() : timestamp;
        this.descriere = descriere;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getContSursaId() { return contSursaId; }
    public Long getContDestinatieId() { return contDestinatieId; }
    public BigDecimal getSuma() { return suma; }
    public TipTranzactie getTip() { return tip; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDescriere() { return descriere; }

    @Override public String prettyPrint() {
        return String.format("Tx[%d, %s, %s, sursa=%s, dest=%s, suma=%s, %s]",
                id, tip, timestamp, contSursaId, contDestinatieId, suma, descriere);
    }
    @Override public String toString() { return prettyPrint(); }
}
