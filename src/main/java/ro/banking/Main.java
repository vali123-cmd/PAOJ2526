package ro.banking;

import ro.banking.audit.AuditService;
import ro.banking.exception.EntityNotFoundException;
import ro.banking.exception.InsufficientFundsException;
import ro.banking.exception.InvalidInputException;
import ro.banking.model.Card;
import ro.banking.model.Client;
import ro.banking.model.Credit;
import ro.banking.model.Tranzactie;
import ro.banking.model.accounts.Cont;
import ro.banking.model.enums.TipTranzactie;
import ro.banking.model.enums.Valuta;
import ro.banking.service.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;


public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final ClientService clientService = new ClientService();
    private static final ContService contService = new ContService();
    private static final TranzactieService txService = new TranzactieService();
    private static final CardService cardService = new CardService();
    private static final CreditService creditService = new CreditService();
    private static final AuditService audit = AuditService.getInstance();

    public static void main(String[] args) {
        System.out.println(" Sistem Bancar ");
        while (true) {
            printMenu();
            String opt = sc.nextLine().trim();
            try {
                switch (opt) {
                    case "1" -> { audit.log("ADAUGA_CLIENT"); adaugaClient(); }
                    case "2" -> { audit.log("LISTEAZA_CLIENTI"); listeazaClienti(); }
                    case "3" -> { audit.log("CAUTA_CLIENT_CNP"); cautaClient(); }
                    case "4" -> { audit.log("DESCHIDE_CONT"); deschideCont(); }
                    case "5" -> { audit.log("LISTEAZA_CONTURI_CLIENT"); listeazaConturiClient(); }
                    case "6" -> { audit.log("DEPUNERE"); depunere(); }
                    case "7" -> { audit.log("RETRAGERE"); retragere(); }
                    case "8" -> { audit.log("TRANSFER"); transfer(); }
                    case "9" -> { audit.log("EMITE_CARD"); emiteCard(); }
                    case "10" -> { audit.log("ACORDA_CREDIT"); acordaCredit(); }
                    case "11" -> { audit.log("TOP_CONTURI_DUPA_SOLD"); topConturi(); }
                    case "12" -> { audit.log("FILTREAZA_TRANZACTII"); filtreazaTranzactii(); }
                    case "0" -> { System.out.println("La revedere!"); return; }
                    default -> System.out.println("Optiune necunoscuta.");
                }
            } catch (InvalidInputException | EntityNotFoundException | InsufficientFundsException e) {
                System.out.println("Eroare: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Eroare neasteptata: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("""
               
                 1. Adauga client
                 2. Listeaza clienti
                 3. Cauta client dupa CNP
                 4. Deschide cont
                 5. Listeaza conturi pentru un client
                 6. Depunere
                 7. Retragere
                 8. Transfer intre conturi
                 9. Emite card
                10. Acorda credit
                11. Top conturi dupa sold
                12. Filtreaza tranzactii dupa tip
                 0. Iesire
                ---------------------------------------
                Alege optiune: """);
    }

    private static String prompt(String label) {
        System.out.print(label + ": ");
        return sc.nextLine().trim();
    }

    private static void adaugaClient() {
        String nume = prompt("Nume");
        String prenume = prompt("Prenume");
        String cnp = prompt("CNP (13 cifre)");
        String dn = prompt("Data nasterii (YYYY-MM-DD, gol = skip)");
        LocalDate d = dn.isBlank() ? null : LocalDate.parse(dn);
        String email = prompt("Email");
        String tel = prompt("Telefon");
        Client c = clientService.adaugaClient(nume, prenume, cnp, d, email, tel);
        System.out.println("Adaugat: " + c);
    }

    private static void listeazaClienti() {
        List<Client> all = clientService.listeazaClienti();
        if (all.isEmpty()) System.out.println("(niciun client)");
        else all.forEach(System.out::println);
    }

    private static void cautaClient() {
        Client c = clientService.cautaDupaCnp(prompt("CNP"));
        System.out.println(c.prettyPrint());
    }

    private static void deschideCont() {
        String cnp = prompt("CNP client");
        Long clientId = clientService.cautaDupaCnp(cnp).getId();
        String tip = prompt("Tip cont (CURENT/ECONOMII)");
        Valuta v = Valuta.valueOf(prompt("Valuta (RON/EUR/USD/GBP)").toUpperCase());
        String extraStr = prompt("Extra (overdraft pentru CURENT, dobanda pentru ECONOMII; gol = default)");
        BigDecimal extra = extraStr.isBlank() ? null : new BigDecimal(extraStr);
        Cont c = contService.deschideCont(clientId, tip, v, extra);
        System.out.println("Deschis: " + c);
    }

    private static void listeazaConturiClient() {
        String cnp = prompt("CNP client");
        Long clientId = clientService.cautaDupaCnp(cnp).getId();
        List<Cont> conturi = contService.listeazaConturiClient(clientId);
        if (conturi.isEmpty()) System.out.println("(niciun cont)");
        else conturi.forEach(System.out::println);
    }

    private static void depunere() {
        String iban = prompt("IBAN");
        BigDecimal suma = new BigDecimal(prompt("Suma"));
        Tranzactie t = txService.depune(iban, suma);
        System.out.println("OK: " + t);
    }

    private static void retragere() {
        String iban = prompt("IBAN");
        BigDecimal suma = new BigDecimal(prompt("Suma"));
        Tranzactie t = txService.retrage(iban, suma);
        System.out.println("OK: " + t);
    }

    private static void transfer() {
        String s = prompt("IBAN sursa");
        String d = prompt("IBAN destinatie");
        BigDecimal suma = new BigDecimal(prompt("Suma"));
        Tranzactie t = txService.transfer(s, d, suma);
        System.out.println("OK: " + t);
    }

    private static void emiteCard() {
        String iban = prompt("IBAN cont");
        String tip = prompt("Tip card (DEBIT/CREDIT)");
        Card c = cardService.emiteCard(iban, tip);
        System.out.println("Emis: " + c);
    }

    private static void acordaCredit() {
        String cnp = prompt("CNP client");
        Long clientId = clientService.cautaDupaCnp(cnp).getId();
        BigDecimal suma = new BigDecimal(prompt("Suma"));
        int luni = Integer.parseInt(prompt("Durata (luni)"));
        BigDecimal dob = new BigDecimal(prompt("Dobanda anuala (ex 0.08)"));
        Credit c = creditService.acordaCredit(clientId, suma, luni, dob);
        System.out.println("Acordat: " + c);
    }

    private static void topConturi() {
        int n = Integer.parseInt(prompt("Cate (top N)"));
        contService.topConturiDupaSold(n).forEach(System.out::println);
    }

    private static void filtreazaTranzactii() {
        String t = prompt("Tip (DEPUNERE/RETRAGERE/TRANSFER/PLATA_CARD/COMISION/DOBANDA)");
        List<Tranzactie> list = txService.filtreazaDupaTip(TipTranzactie.valueOf(t.toUpperCase()));
        if (list.isEmpty()) System.out.println("(nicio tranzactie)");
        else list.forEach(System.out::println);
    }
}
