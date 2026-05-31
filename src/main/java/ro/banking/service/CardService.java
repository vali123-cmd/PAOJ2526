package ro.banking.service;

import ro.banking.dao.CardDAO;
import ro.banking.exception.InvalidInputException;
import ro.banking.model.Card;
import ro.banking.repository.BankRepository;
import ro.banking.model.accounts.Cont;
import ro.banking.service.ContService;

import java.time.LocalDate;
import java.util.Random;

public class CardService {
    private final CardDAO dao = CardDAO.getInstance();
    private final BankRepository repo = BankRepository.getInstance();
    private final ContService contService = new ContService();

    public Card emiteCard(Long contId, String tip) {
        if (contId == null) throw new InvalidInputException("Cont invalid.");
        if (!tip.equalsIgnoreCase("DEBIT") && !tip.equalsIgnoreCase("CREDIT"))
            throw new InvalidInputException("Tip card invalid (DEBIT/CREDIT).");
        Card c = new Card(null, generateNumar(), contId, LocalDate.now().plusYears(4), tip.toUpperCase());
        dao.save(c);
        repo.carduri().add(c);
        return c;
    }

    public Card emiteCard(String iban, String tip) {
        if (iban == null || iban.isBlank()) throw new IllegalArgumentException("IBAN invalid.");
        Cont cont = contService.gasesteDupaIban(iban);
        return emiteCard(cont.getId(), tip);
    }

    private static String generateNumar() {
        StringBuilder sb = new StringBuilder();
        Random r = new Random();
        for (int i = 0; i < 16; i++) sb.append(r.nextInt(10));
        return sb.toString();
    }
}
