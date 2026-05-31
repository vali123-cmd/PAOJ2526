package ro.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Credit {
    private Long id;
    private Long clientId;
    private BigDecimal suma;
    private int durataLuni;
    private BigDecimal dobandaAnuala;
    private LocalDate dataAcordare;

    public Credit(Long id, Long clientId, BigDecimal suma, int durataLuni,
                  BigDecimal dobandaAnuala, LocalDate dataAcordare) {
        this.id = id; this.clientId = clientId; this.suma = suma;
        this.durataLuni = durataLuni; this.dobandaAnuala = dobandaAnuala;
        this.dataAcordare = dataAcordare == null ? LocalDate.now() : dataAcordare;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getClientId() { return clientId; }
    public BigDecimal getSuma() { return suma; }
    public int getDurataLuni() { return durataLuni; }
    public BigDecimal getDobandaAnuala() { return dobandaAnuala; }
    public LocalDate getDataAcordare() { return dataAcordare; }

    public BigDecimal rataLunara() {
        // formula simpla: (suma * (1 + dobanda)) / durata
        BigDecimal total = suma.multiply(BigDecimal.ONE.add(dobandaAnuala
                .multiply(BigDecimal.valueOf(durataLuni)).divide(BigDecimal.valueOf(12), java.math.RoundingMode.HALF_UP)));
        return total.divide(BigDecimal.valueOf(durataLuni), 2, java.math.RoundingMode.HALF_UP);
    }

    @Override public String toString() {
        return String.format("Credit[id=%d, client=%d, suma=%s, %d luni, dob=%s, rata=%s]",
                id, clientId, suma, durataLuni, dobandaAnuala, rataLunara());
    }
}
