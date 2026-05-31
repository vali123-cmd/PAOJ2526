package ro.banking.model.accounts;

import ro.banking.model.enums.Valuta;
import ro.banking.model.enums.StatusCont;

import java.math.BigDecimal;


public class AccountDetails {
    private BigDecimal initialBalance;
    private Valuta valuta;
    private StatusCont status;

    public AccountDetails(BigDecimal initialBalance, Valuta valuta, StatusCont status) {
        this.initialBalance = initialBalance == null ? BigDecimal.ZERO : initialBalance;
        this.valuta = valuta;
        this.status = status;
    }

    public BigDecimal getInitialBalance() { return initialBalance; }
    public Valuta getValuta() { return valuta; }
    public StatusCont getStatus() { return status; }
}

