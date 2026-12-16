package model;

import java.math.BigDecimal;

public class DettaglioOrdine {
    private int idDettaglioOrdine;
    private int quantita;
    private BigDecimal prezzoUnitario;
    private Prodotto prodotto;
    private Ordine ordine;

    public DettaglioOrdine(Prodotto prodotto,int quantita, BigDecimal prezzoUnitario,Ordine ordine) {
        setPrezzoUnitario(prezzoUnitario);
        setQuantita(quantita);
        setProdotto(prodotto);
        setOrdine(ordine);
    }

    public DettaglioOrdine(int idDettaglioOrdine, Prodotto prodotto,int quantita, BigDecimal prezzoUnitario,Ordine ordine) {
        this(prodotto,quantita,prezzoUnitario,ordine);

        setIdDettaglioOrdine(idDettaglioOrdine);
    }

    public int getIdDettaglioOrdine() {
        return idDettaglioOrdine;
    }

    public void setIdDettaglioOrdine(int idDettaglioOrdine) {
        if (idDettaglioOrdine < 0)
            throw new IllegalArgumentException("idDettaglioOrdine non valido");
        this.idDettaglioOrdine = idDettaglioOrdine;
    }

    public int getQuantita() {
        return quantita;
    }

    public BigDecimal getPrezzoUnitario() {
        return prezzoUnitario;
    }

    public Prodotto getProdotto() {
        return prodotto;
    }

    public Ordine getOrdine() {
        return ordine;
    }

    private void setQuantita(int quantita) {
        if(quantita <= 0)
            throw new IllegalArgumentException("quantita non valida");
        this.quantita = quantita;
    }

    private void setPrezzoUnitario(BigDecimal prezzoUnitario) {
        if(prezzoUnitario == null || prezzoUnitario.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("prezzoUnitario non valido");
        this.prezzoUnitario = prezzoUnitario;
    }

    private void setProdotto(Prodotto prodotto) {
        if(prodotto == null)
            throw new IllegalArgumentException("prodotto non valido");
        this.prodotto = prodotto;
    }

    public void setOrdine(Ordine ordine) {
        if(ordine == null)
            throw new IllegalArgumentException("ordine non valido");
        this.ordine = ordine;
    }

    public BigDecimal calcolaTotale() {
        return prezzoUnitario.multiply(BigDecimal.valueOf(quantita));
    }

    @Override
    public String toString() {
        // stampa idOrdine , prodotto prezzo unitario quantita
        return "%-6d | %-15s | %-10s$ | %-6d".formatted(ordine.getIdOrdine(), prodotto.getNome(), prezzoUnitario.toPlainString(), quantita);
    }

}
