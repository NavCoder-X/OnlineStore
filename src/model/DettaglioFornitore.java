package model;

import java.math.BigDecimal;

public class DettaglioFornitore {
    private int idDettaglioFornitore;
    private BigDecimal prezzoFornito;
    private Fornitore fornitore;
    private Prodotto prodotto;

    public DettaglioFornitore(int idDettaglioFornitore, Fornitore fornitore, BigDecimal prezzoFornito, Prodotto prodotto) {
        setIdDettaglioFornitore(idDettaglioFornitore);
        setPrezzoFornito(prezzoFornito);
        setFornitore(fornitore);
        setProdotto(prodotto);
    }

    public DettaglioFornitore(Fornitore fornitore, BigDecimal prezzoFornito, Prodotto prodotto) {
        this(0,fornitore,prezzoFornito,prodotto);
    }

    public int getIdDettaglioFornitore() {
        return idDettaglioFornitore;
    }

    public BigDecimal getPrezzoFornito() {
        return prezzoFornito;
    }

    public Fornitore getFornitore() {
        return fornitore;
    }

    public Prodotto getProdotto() {
        return prodotto;
    }

    public void setPrezzoFornito(BigDecimal prezzoFornito) {
        if(prezzoFornito == null || prezzoFornito.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Prezzo del fornitore non valido");
        this.prezzoFornito = prezzoFornito;
    }

    public void setFornitore(Fornitore fornitore) {
        if(fornitore == null)
            throw new IllegalArgumentException("Fornitore non valido");
        this.fornitore = fornitore;
    }

    public void setProdotto(Prodotto prodotto) {
        if(prodotto == null)
            throw new IllegalArgumentException("Prodotto non valido");
        this.prodotto = prodotto;
    }

    @Override
    public String toString() {
        // stampa prodotto prezzo
        return "%-15s | %-7s$ ".formatted(prodotto.getNome(),prezzoFornito.toPlainString());
    }

    public void setIdDettaglioFornitore(int idDettaglioFornitore) {
        if(idDettaglioFornitore < 0)
            throw new IllegalArgumentException("IdDettaglioFornitore non valido");
        this.idDettaglioFornitore = idDettaglioFornitore;
    }
}
