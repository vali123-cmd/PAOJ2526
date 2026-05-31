package ro.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Depozit {
    private Long id;
    private Long clientId;
    private BigDecimal suma;
    private int durataLuni;
    private BigDecimal dobandaAnuala;
    private LocalDate dataConstituire;

    public Depozit(Long id, Long clientId, BigDecimal suma, int durataLuni,
                   BigDecimal dobandaAnuala, LocalDate dataConstituire) {
        this.id = id; this.clientId = clientId; this.suma = suma;
        this.durataLuni = durataLuni; this.dobandaAnuala = dobandaAnuala;
        this.dataConstituire = dataConstituire == null ? LocalDate.now() : dataConstituire;
    }
    public Long getId() { return id; }
    public Long getClientId() { return clientId; }
    public BigDecimal getSuma() { return suma; }
    public int getDurataLuni() { return durataLuni; }
    public BigDecimal getDobandaAnuala() { return dobandaAnuala; }
    public LocalDate getDataConstituire() { return dataConstituire; }
}
