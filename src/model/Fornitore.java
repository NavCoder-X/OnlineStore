package model;

public class Fornitore {
    private int idFornitore;
    private String ragioneSociale;
    private String IVA;
    private String telefono;
    private String email;
    private String indirizzo;

    private static final Cheker cheker = new Cheker();

    public Fornitore(int idFornitore, String ragioneSociale, String IVA, String telefono, String email, String indirizzo) {
        setIdFornitore(idFornitore);
        setRagioneSociale(ragioneSociale);
        setIVA(IVA);
        setTelefono(telefono);
        setEmail(email);
        setIndirizzo(indirizzo);
    }

    public Fornitore(String ragioneSociale, String IVA, String telefono, String email, String indirizzo) {
        this(0,ragioneSociale,IVA,telefono,email,indirizzo);
    }

    public int getIdFornitore() {
        return idFornitore;
    }

    public String getRagioneSociale() {
        return ragioneSociale;
    }

    public String getIVA() {
        return IVA;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getEmail() {
        return email;
    }

    public String getIndirizzo() {
        return indirizzo;
    }

    public void setRagioneSociale(String ragioneSociale) {
        if(ragioneSociale == null || ragioneSociale.isBlank())
            throw new IllegalArgumentException("ragione sociale non valido");
        this.ragioneSociale = ragioneSociale;
    }

    public void setTelefono(String telefono) {
        if(!cheker.validTelefono(telefono))
            throw new IllegalArgumentException("Numero di telefono non valido");
        this.telefono = telefono;
    }

    public void setIVA(String IVA) {
        if(!cheker.validIVA(IVA))
            throw new IllegalArgumentException("paritita IVA non valida");
        this.IVA = IVA.trim();
    }

    public void setEmail(String email) {
        if(!cheker.validEmail(email))
            throw new IllegalArgumentException("email non valida");
        this.email = email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    public void setIndirizzo(String indirizzo) {
        if(indirizzo == null || indirizzo.isBlank())
            throw new IllegalArgumentException("indirizzo non valido");
        this.indirizzo = indirizzo;
    }

    @Override
    public String toString() {
        // stampa idFornitore, telefono , mail
        return "%-6d | %-20s | %-20s ".formatted(idFornitore,telefono,email);
    }

    public void setIdFornitore(int idFornitore) {
        if(idFornitore < 0)
            throw new IllegalArgumentException("IdFornitore non valido");
        this.idFornitore = idFornitore;
    }
}
