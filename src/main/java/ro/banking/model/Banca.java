package ro.banking.model;

public class Banca {
    private Long id;
    private String nume;
    private String codSwift;

    private final Sucursala headOffice;

    public Banca(Long id, String nume, String codSwift) {
        this.id = id; this.nume = nume; this.codSwift = codSwift;

        this.headOffice = new Sucursala(id == null ? -1L : id, nume + " - Sediu Central", "N/A", "N/A");
    }
    public Long getId() { return id; }
    public String getNume() { return nume; }
    public String getCodSwift() { return codSwift; }

    public Sucursala getHeadOffice() { return headOffice; }
    @Override public String toString() { return nume + " (" + codSwift + ")"; }
}
