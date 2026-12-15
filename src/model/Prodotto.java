package model;

import java.math.BigDecimal;
import java.util.Formatter;
import java.util.Locale;

public class Prodotto {
    private int idProdotto;
    private String nome;
    private String marca;
    private String descrizione;
    private int quantita;
    private BigDecimal prezzo;
    private Categoria categoria;

    public Prodotto(String nome, String marca, String descrizione, int quantita, BigDecimal prezzo, Categoria categoria) {
        setNome(nome);
        setMarca(marca);
        setDescrizione(descrizione);
        setQuantita(quantita);
        setPrezzo(prezzo);
        setCategoria(categoria);
    }

    public Prodotto(int idProdotto,String nome, String marca, String descrizione, int quantita, BigDecimal prezzo, Categoria categoria){
        this(nome,marca,descrizione,quantita,prezzo,categoria);
        setIdProdotto(idProdotto);
    }

    public void setIdProdotto(int idProdotto) {
        if(idProdotto < 0)
            throw new IllegalArgumentException("idProdotto non valido");
        this.idProdotto = idProdotto;
    }

    public int getIdProdotto() {
        return idProdotto;
    }

    public String getNome() {
        return nome;
    }

    public String getMarca() {
        return marca;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public int getQuantita() {
        return quantita;
    }

    public BigDecimal getPrezzo() {
        return prezzo;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setNome(String nome) {
        if(nome == null || nome.isBlank())
            throw  new IllegalArgumentException("Nome del Prodotto sbagliato");
        this.nome = nome;
    }

    public void setMarca(String marca) {
        if(marca == null || marca.isBlank())
            throw  new IllegalArgumentException("marca del Prodotto sbagliato");
        this.marca = marca;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public void setQuantita(int quantita) {
        if(quantita < 0)
            throw  new IllegalArgumentException("Quantita negativa nel Prodotto");
        this.quantita = quantita;
    }

    public void setPrezzo(BigDecimal prezzo) {
        if(prezzo == null || prezzo.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Prezzo del prodtto non valido");
        this.prezzo = prezzo;
    }

    public void setCategoria(Categoria categoria) {
        if(categoria == null)
            throw new IllegalArgumentException("categoria non valida");
        this.categoria = categoria;
    }

    @Override
    public String toString() {
        // stampa nome e prezzo in formato tabellare e basta
        return "%-20s | %-7s$".formatted(nome,prezzo.toPlainString());
    }

    // metodi ausigliari
    public boolean isDisponibile(){
        return quantita > 0;
    }
}
