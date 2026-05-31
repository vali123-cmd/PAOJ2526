package ro.banking.model.accounts;

import ro.banking.model.enums.StatusCont;
import ro.banking.model.enums.Valuta;

import java.math.BigDecimal;

public class ContCurent extends Cont {
    private BigDecimal limitaOverdraft;

    public ContCurent(Long id, String iban, Long clientId, BigDecimal sold,
                      Valuta valuta, StatusCont status, BigDecimal limitaOverdraft) {
        super(id, iban, clientId, sold, valuta, status);
        this.limitaOverdraft = limitaOverdraft == null ? BigDecimal.ZERO : limitaOverdraft;
    }

    public BigDecimal getLimitaOverdraft() { return limitaOverdraft; }

    @Override public String tip() { return "CURENT"; }

    @Override public void retrage(BigDecimal suma) {
        // Permite overdraft pana la limita
        if (sold.add(limitaOverdraft).compareTo(suma) < 0) {
            super.retrage(suma); 
        } else {
            this.sold = this.sold.subtract(suma);
        }
    }
}
