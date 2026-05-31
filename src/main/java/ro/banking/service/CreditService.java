package ro.banking.service;

import ro.banking.dao.CreditDAO;
import ro.banking.exception.InvalidInputException;
import ro.banking.model.Credit;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CreditService {
    private final CreditDAO dao = CreditDAO.getInstance();

    public Credit acordaCredit(Long clientId, BigDecimal suma, int luni, BigDecimal dobanda) {
        if (clientId == null) throw new InvalidInputException("Client invalid.");
        if (suma == null || suma.signum() <= 0) throw new InvalidInputException("Suma invalida.");
        if (luni < 1 || luni > 360) throw new InvalidInputException("Durata invalida (1-360 luni).");
        if (dobanda == null || dobanda.signum() < 0) throw new InvalidInputException("Dobanda invalida.");
        Credit c = new Credit(null, clientId, suma, luni, dobanda, LocalDate.now());
        return dao.save(c);
    }

    public List<Credit> toate() { return dao.findAll(); }
}
