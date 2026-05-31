package ro.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Angajat extends Persoana {
    private String functie;
    private BigDecimal salariu;
    private Long sucursalaId;

    private Sucursala sucursalaRef;

    public Angajat(Long id, String nume, String prenume, String cnp, LocalDate dataNasterii,
                   String functie, BigDecimal salariu, Long sucursalaId) {
        super(id, nume, prenume, cnp, dataNasterii);
        this.functie = functie;
        this.salariu = salariu;
        this.sucursalaId = sucursalaId;
    }

    public String getFunctie() { return functie; }
    public BigDecimal getSalariu() { return salariu; }
    public Long getSucursalaId() { return sucursalaId; }


    public Sucursala getSucursalaRef() { return sucursalaRef; }
    public void setSucursalaRef(Sucursala sucursalaRef) { this.sucursalaRef = sucursalaRef; }

    @Override public String rol() { return "ANGAJAT"; }

    @Override public String toString() {
        return String.format("Angajat[%s, functie=%s, salariu=%s]", numeComplet(), functie, salariu);
    }
}
