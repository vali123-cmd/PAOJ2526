package ro.banking.repository;

import ro.banking.model.Card;
import ro.banking.model.Client;
import ro.banking.model.Tranzactie;
import ro.banking.model.accounts.Cont;

import java.util.*;


public class BankRepository {
    private static BankRepository instance;


    private final Map<String, Client> clientiByCnp = new HashMap<>();

    private final List<Tranzactie> tranzactii = new ArrayList<>();

    private final Set<Card> carduri = new HashSet<>();

    private final TreeMap<String, Cont> conturiByIban = new TreeMap<>();

    private final TreeSet<Cont> conturiDupaSold = new TreeSet<>(
            Comparator.comparing(Cont::getSold).reversed().thenComparing(Cont::getIban));

    private BankRepository() {}

    public static synchronized BankRepository getInstance() {
        if (instance == null) instance = new BankRepository();
        return instance;
    }

    public Map<String, Client> clientiByCnp() { return clientiByCnp; }
    public List<Tranzactie> tranzactii() { return tranzactii; }
    public Set<Card> carduri() { return carduri; }
    public TreeMap<String, Cont> conturiByIban() { return conturiByIban; }
    public TreeSet<Cont> conturiDupaSold() { return conturiDupaSold; }

    public void indexCont(Cont c) {
        conturiByIban.put(c.getIban(), c);
        conturiDupaSold.remove(c);
        conturiDupaSold.add(c);
    }
}
