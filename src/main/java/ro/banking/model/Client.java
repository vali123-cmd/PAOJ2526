package ro.banking.model;

import ro.banking.ui.Printable;
import ro.banking.model.accounts.Cont;

import java.time.LocalDate;

public class Client extends Persoana implements Printable {
    private String email;
    private String telefon;

    private Cont contPrincipal;

    public Client(Long id, String nume, String prenume, String cnp, LocalDate dataNasterii,
                  String email, String telefon) {
        super(id, nume, prenume, cnp, dataNasterii);
        this.email = email;
        this.telefon = telefon;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }


    public Cont getContPrincipal() { return contPrincipal; }
    public void setContPrincipal(Cont contPrincipal) { this.contPrincipal = contPrincipal; }

    @Override public String rol() { return "CLIENT"; }

    @Override public String prettyPrint() {
        return String.format("Client[id=%s, %s, CNP=%s, email=%s, tel=%s]",
                id, numeComplet(), cnp, email, telefon);
    }

    @Override public String toString() { return prettyPrint(); }
}
