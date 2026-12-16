package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Ordine {
    private int idOrdine;
    private LocalDateTime timeStamp;
    private BigDecimal prezzoTot;
    private STATO stato;
    private Cliente cliente;

    public Ordine(Cliente cliente) {
        setCliente(cliente);
        this.timeStamp = null; // timestamp sarà generato dal database
        this.stato = STATO.IN_ELABORAZIONE;
        this.prezzoTot = BigDecimal.ZERO;
        idOrdine = 0; // idOrdine sarà generato dal database
    }

    private void setCliente(Cliente cliente) {
        if (cliente == null)
            throw new IllegalArgumentException("Cliente non valido");
        this.cliente = cliente;
    }

    public Ordine(int idOrdine,Cliente cliente, BigDecimal prezzoTot, STATO stato, LocalDateTime timeStamp) {
        if(timeStamp == null)
            throw new IllegalArgumentException("TimeStamp non valido");
        this.timeStamp = timeStamp;
        setPrezzoTot(prezzoTot);
        if(stato == null)
            throw new IllegalArgumentException("Stato non valido");
        this.stato = stato;
        setCliente(cliente);
        setIdOrdine(idOrdine);
    }

    public int getIdOrdine() {
        return idOrdine;
    }

    public LocalDateTime getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(LocalDateTime timeStamp) {
        if (timeStamp == null)
            throw new IllegalArgumentException("TimeStamp non valido");
        this.timeStamp = timeStamp;
    }

    public BigDecimal getPrezzoTot() {
        return prezzoTot;
    }

    public STATO getStato() {
        return stato;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setPrezzoTot(BigDecimal prezzoTot) {
        if(prezzoTot == null || prezzoTot.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("prezzoTot non valido");
        this.prezzoTot = prezzoTot;
    }

    // setter di stato
    public void setCompletato() {
        this.stato = STATO.CONSEGNATO;
    }

    public void setAnnullato() {
        this.stato = STATO.ANNULLATO;
    }

    public void setSpedito() {
        this.stato = STATO.SPEDITO;
    }

    public void setInElaborazione() {
        this.stato = STATO.IN_ELABORAZIONE;
    }

    @Override
    public String toString() {
        // stampa idOrdine, prezzoTot, stato
        return "%-6d | %-7s$ | %-15s".formatted(idOrdine,prezzoTot.toPlainString(), stato);
    }

    public void setIdOrdine(int idOrdine) {
        if(idOrdine < 0)
            throw new IllegalArgumentException("IDOrdine non valido");

        this.idOrdine = idOrdine;
    }
}
