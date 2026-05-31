package ro.banking.service;

import ro.banking.dao.ClientDAO;
import ro.banking.exception.EntityNotFoundException;
import ro.banking.exception.InvalidInputException;
import ro.banking.model.Client;
import ro.banking.repository.BankRepository;

import java.time.LocalDate;
import java.util.List;

public class ClientService {
    private final ClientDAO dao = ClientDAO.getInstance();
    private final BankRepository repo = BankRepository.getInstance();

    public Client adaugaClient(String nume, String prenume, String cnp, LocalDate dataNasterii,
                               String email, String telefon) {
        if (nume == null || nume.isBlank()) throw new InvalidInputException("Nume invalid.");
        if (prenume == null || prenume.isBlank()) throw new InvalidInputException("Prenume invalid.");
        if (cnp == null || !cnp.matches("\\d{13}")) throw new InvalidInputException("CNP invalid (13 cifre).");
        if (dao.findByCnp(cnp).isPresent()) throw new InvalidInputException("CNP existent.");
        Client c = new Client(null, nume, prenume, cnp, dataNasterii, email, telefon);
        dao.save(c);
        repo.clientiByCnp().put(cnp, c);
        return c;
    }

    public List<Client> listeazaClienti() { return dao.findAll(); }

    public Client cautaDupaCnp(String cnp) {
        return dao.findByCnp(cnp).orElseThrow(
                () -> new EntityNotFoundException("Clientul cu CNP " + cnp + " nu exista."));
    }
}
