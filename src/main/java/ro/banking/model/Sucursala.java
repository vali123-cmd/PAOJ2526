package ro.banking.model;

public class Sucursala {
    private Long id;
    private String nume;
    private String oras;
    private String adresa;

    public Sucursala(Long id, String nume, String oras, String adresa) {
        this.id = id; this.nume = nume; this.oras = oras; this.adresa = adresa;
    }
    public Long getId() { return id; }
    public String getNume() { return nume; }
    public String getOras() { return oras; }
    public String getAdresa() { return adresa; }
    @Override public String toString() {
        return String.format("Sucursala[%s, %s]", nume, oras);
    }
}
