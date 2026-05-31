package ro.banking.service;

import ro.banking.dao.ContDAO;
import ro.banking.exception.EntityNotFoundException;
import ro.banking.exception.InvalidInputException;
import ro.banking.model.accounts.*;
import ro.banking.model.enums.StatusCont;
import ro.banking.model.enums.Valuta;
import ro.banking.repository.BankRepository;

import java.math.BigDecimal;
import java.util.*;

public class ContService {
    private final ContDAO dao = ContDAO.getInstance();
    private final BankRepository repo = BankRepository.getInstance();

    public Cont deschideCont(Long clientId, String tip, Valuta valuta, BigDecimal extra) {
        if (clientId == null) throw new InvalidInputException("Client invalid.");
        if (valuta == null) throw new InvalidInputException("Valuta invalida.");
        String iban = generateIban();
        Cont c = switch (tip.toUpperCase()) {
            case "ECONOMII" -> new ContEconomii(null, iban, clientId, BigDecimal.ZERO, valuta,
                    StatusCont.ACTIV, extra == null ? new BigDecimal("0.05") : extra);
            case "CURENT" -> new ContCurent(null, iban, clientId, BigDecimal.ZERO, valuta,
                    StatusCont.ACTIV, extra == null ? BigDecimal.ZERO : extra);
            default -> throw new InvalidInputException("Tip cont necunoscut: " + tip);
        };
        dao.save(c);
        repo.indexCont(c);
        return c;
    }

    public List<Cont> listeazaConturiClient(Long clientId) { return dao.findByClientId(clientId); }

    public Cont gasesteDupaIban(String iban) {
        return dao.findByIban(iban).orElseThrow(
                () -> new EntityNotFoundException("Contul " + iban + " nu exista."));
    }

    public List<Cont> topConturiDupaSold(int limit) {

        List<Cont> all = new ArrayList<>(dao.findAll());
        all.sort(Comparator.comparing(Cont::getSold).reversed());
        return all.subList(0, Math.min(limit, all.size()));
    }

    public void salveazaSold(Cont c) { dao.update(c); repo.indexCont(c); }

    private static String generateIban() {
        StringBuilder sb = new StringBuilder("RO49AAAA1B");
        Random r = new Random();
        for (int i = 0; i < 14; i++) sb.append(r.nextInt(10));
        return sb.toString();
    }
}
