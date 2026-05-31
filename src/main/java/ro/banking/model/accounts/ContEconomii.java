package ro.banking.model.accounts;

import ro.banking.model.enums.StatusCont;
import ro.banking.model.enums.Valuta;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ContEconomii extends Cont {
    private BigDecimal dobandaAnuala; 

    public ContEconomii(Long id, String iban, Long clientId, BigDecimal sold,
                        Valuta valuta, StatusCont status, BigDecimal dobandaAnuala) {
        super(id, iban, clientId, sold, valuta, status);
        this.dobandaAnuala = dobandaAnuala == null ? BigDecimal.ZERO : dobandaAnuala;
    }

    public BigDecimal getDobandaAnuala() { return dobandaAnuala; }

    @Override public String tip() { return "ECONOMII"; }

    public BigDecimal calculeazaDobandaLunara() {
        return sold.multiply(dobandaAnuala).divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
    }
}
