package ro.banking.model.accounts;

import ro.banking.exception.InsufficientFundsException;
import ro.banking.exception.InvalidInputException;
import ro.banking.model.enums.StatusCont;
import ro.banking.model.enums.Valuta;
import ro.banking.ui.Printable;

import java.math.BigDecimal;
import java.util.Objects;


public abstract class Cont implements Printable {
    protected Long id;
    protected String iban;
    protected Long clientId;
    protected BigDecimal sold;
    protected Valuta valuta;
    protected StatusCont status;


    private final AccountDetails details;

    protected Cont(Long id, String iban, Long clientId, BigDecimal sold,
                   Valuta valuta, StatusCont status) {
        this.id = id;
        this.iban = iban;
        this.clientId = clientId;
        this.sold = sold == null ? BigDecimal.ZERO : sold;
        this.valuta = valuta;
        this.status = status;

        this.details = new AccountDetails(this.sold, this.valuta, this.status);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIban() { return iban; }
    public Long getClientId() { return clientId; }
    public BigDecimal getSold() { return sold; }
    public void setSold(BigDecimal sold) { this.sold = sold; }
    public Valuta getValuta() { return valuta; }
    public StatusCont getStatus() { return status; }
    public void setStatus(StatusCont s) { this.status = s; }


    public AccountDetails getDetails() { return details; }

    public abstract String tip();

    public void depune(BigDecimal suma) {
        if (suma == null || suma.signum() <= 0)
            throw new InvalidInputException("Suma de depunere trebuie sa fie pozitiva.");
        if (status != StatusCont.ACTIV)
            throw new InvalidInputException("Contul nu este activ.");
        this.sold = this.sold.add(suma);
    }

    public void retrage(BigDecimal suma) {
        if (suma == null || suma.signum() <= 0)
            throw new InvalidInputException("Suma de retragere trebuie sa fie pozitiva.");
        if (status != StatusCont.ACTIV)
            throw new InvalidInputException("Contul nu este activ.");
        if (sold.compareTo(suma) < 0)
            throw new InsufficientFundsException("Fonduri insuficiente in contul " + iban);
        this.sold = this.sold.subtract(suma);
    }

    @Override public String prettyPrint() {
        return String.format("[%s] %s | client=%d | sold=%s %s | %s",
                tip(), iban, clientId, sold, valuta, status);
    }

    @Override public String toString() { return prettyPrint(); }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cont c)) return false;
        return Objects.equals(iban, c.iban);
    }
    @Override public int hashCode() { return Objects.hash(iban); }
}
