package ro.banking.model;

import java.time.LocalDate;
import java.util.Objects;


public abstract class Persoana {
    protected Long id;
    protected String nume;
    protected String prenume;
    protected String cnp;
    protected LocalDate dataNasterii;

    protected Persoana(Long id, String nume, String prenume, String cnp, LocalDate dataNasterii) {
        this.id = id;
        this.nume = nume;
        this.prenume = prenume;
        this.cnp = cnp;
        this.dataNasterii = dataNasterii;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNume() { return nume; }
    public String getPrenume() { return prenume; }
    public String getCnp() { return cnp; }
    public LocalDate getDataNasterii() { return dataNasterii; }

    public String numeComplet() { return prenume + " " + nume; }

    public abstract String rol();

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Persoana p)) return false;
        return Objects.equals(cnp, p.cnp);
    }
    @Override public int hashCode() { return Objects.hash(cnp); }
}
