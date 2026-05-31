package ro.banking.service;

import ro.banking.dao.TranzactieDAO;
import ro.banking.exception.InvalidInputException;
import ro.banking.model.Tranzactie;
import ro.banking.model.accounts.Cont;
import ro.banking.model.enums.TipTranzactie;
import ro.banking.repository.BankRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class TranzactieService {
    private final TranzactieDAO dao = TranzactieDAO.getInstance();
    private final ContService contService = new ContService();
    private final BankRepository repo = BankRepository.getInstance();

    public Tranzactie depune(String iban, BigDecimal suma) {
        Cont c = contService.gasesteDupaIban(iban);
        c.depune(suma);
        contService.salveazaSold(c);
        return persist(new Tranzactie(null, null, c.getId(), suma, TipTranzactie.DEPUNERE,
                LocalDateTime.now(), "Depunere numerar"));
    }

    public Tranzactie retrage(String iban, BigDecimal suma) {
        Cont c = contService.gasesteDupaIban(iban);
        c.retrage(suma);
        contService.salveazaSold(c);
        return persist(new Tranzactie(null, c.getId(), null, suma, TipTranzactie.RETRAGERE,
                LocalDateTime.now(), "Retragere numerar"));
    }

    public Tranzactie transfer(String ibanSursa, String ibanDest, BigDecimal suma) {
        if (ibanSursa.equals(ibanDest))
            throw new InvalidInputException("Sursa si destinatia coincid.");
        Cont s = contService.gasesteDupaIban(ibanSursa);
        Cont d = contService.gasesteDupaIban(ibanDest);
        s.retrage(suma);
        d.depune(suma);
        contService.salveazaSold(s);
        contService.salveazaSold(d);
        return persist(new Tranzactie(null, s.getId(), d.getId(), suma, TipTranzactie.TRANSFER,
                LocalDateTime.now(), "Transfer " + ibanSursa + " -> " + ibanDest));
    }

    public List<Tranzactie> filtreazaDupaTip(TipTranzactie tip) { return dao.findByTip(tip); }
    public List<Tranzactie> toate() { return dao.findAll(); }

    private Tranzactie persist(Tranzactie t) {
        dao.save(t);
        repo.tranzactii().add(t);
        return t;
    }
}
