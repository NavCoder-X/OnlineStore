package model;

import java.time.LocalDate;

public class Cliente {
    private int idCliente;
    private String nome;
    private String cognome;
    private String codiceFiscale;
    private String email;
    private String telefono;
    private String passwordHash; // Hash Non la password reale
    private LocalDate dataRegistrazione; // verra gestita da sql

    private static final Cheker cheker = new Cheker();

    public Cliente(String nome, String cognome,LocalDate dataRegistrazione, String codiceFiscale, String email, String telefono, String passwordHash) {
        setNome(nome);
        setCognome(cognome);
        setCodiceFiscale(codiceFiscale);
        setEmail(email);
        setTelefono(telefono);
        setPasswordHash(passwordHash);
        this.dataRegistrazione = dataRegistrazione;
    }

    public Cliente(int idCliente,String nome, String cognome,LocalDate dataRegistrazione, String codiceFiscale, String email, String telefono, String passwordHash) {
        this(nome,cognome,dataRegistrazione,codiceFiscale,email,telefono,passwordHash);
        setIdCliente(idCliente);
    }

    public void setIdCliente(int idCliente){
        if(idCliente < 0)
            throw new IllegalArgumentException("Id cliente non valido");
        this.idCliente = idCliente;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if(nome == null || nome.isBlank())
            throw new IllegalArgumentException("Nome non valido");
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        if(cognome == null || cognome.isBlank())
            throw new IllegalArgumentException("cognome non valido");
        this.cognome = cognome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if(!cheker.validEmail(email))
            throw new IllegalArgumentException("email non valida");
        this.email = email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    public String getCodiceFiscale() {
        return codiceFiscale;
    }

    public void setCodiceFiscale(String codiceFiscale) {
        if(!cheker.validCodiceFiscale(codiceFiscale))
            throw new IllegalArgumentException("CodiceFiscale non valido");
        this.codiceFiscale = codiceFiscale.trim().toUpperCase(java.util.Locale.ROOT);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if(!cheker.validTelefono(telefono))
            throw new IllegalArgumentException("Numero di telefono non valido");
        this.telefono = telefono;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        if(passwordHash == null || passwordHash.isBlank())
            throw new IllegalArgumentException("PasswordHash non valido");
        this.passwordHash = passwordHash;
    }

    public LocalDate getDataRegistrazione() {
        return dataRegistrazione;
    }

    @Override
    public String toString() {
        // stampa codiceFiscale , nome , cognome , email
        return "%-20s | %-20s | %-20s | %-20s".formatted(codiceFiscale,nome,cognome,email);
    }

}
