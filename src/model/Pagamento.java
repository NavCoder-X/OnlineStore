package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Pagamento {
    private int idPagamento;
    private LocalDateTime timeStamp; // generato da sql
    private BigDecimal importo;
    private METODO_PAGAMENTO metodo;
    private STATO_PAGAMENTO stato;
    private Ordine ordine;

    public Pagamento(int idPagamento, LocalDateTime timeStamp, BigDecimal importo, METODO_PAGAMENTO metodo, STATO_PAGAMENTO stato, Ordine ordine) {
        if(idPagamento < 0)
            throw new IllegalArgumentException("idPagamento non valido");
        this.idPagamento = idPagamento;
        this.timeStamp = timeStamp;
        setImporto(importo);
        setMetodo(metodo);
        setStato(stato);
        setOrdine(ordine);
    }

    public Pagamento(BigDecimal importo, METODO_PAGAMENTO metodo, STATO_PAGAMENTO stato, Ordine ordine) {
        this(0,null,importo,metodo,stato,ordine);
    }

    public int getIdPagamento() {
        return idPagamento;
    }

    public void setIdPagamento(int idPagamento) {
        if (idPagamento < 0)
            throw new IllegalArgumentException("idPagamento non valido");
        this.idPagamento = idPagamento;
    }

    public LocalDateTime getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(LocalDateTime timeStamp) {
        if (timeStamp == null)
            throw new IllegalArgumentException("TimeStamp non valido");
        this.timeStamp = timeStamp;
    }

    public BigDecimal getImporto() {
        return importo;
    }

    public METODO_PAGAMENTO getMetodo() {
        return metodo;
    }

    public STATO_PAGAMENTO getStato() {
        return stato;
    }

    public Ordine getOrdine() {
        return ordine;
    }

    public void setOrdine(Ordine ordine) {
        if(ordine == null)
            throw new IllegalArgumentException("Ordine non valido");
        this.ordine = ordine;
    }

    public void setImporto(BigDecimal importo) {
        if(importo == null || importo.compareTo(BigDecimal.ZERO) <=0)
            throw new IllegalArgumentException("Importo non valido");
        this.importo = importo;
    }

    public void setMetodo(METODO_PAGAMENTO metodo) {
        if(metodo == null)
            throw new IllegalArgumentException("Metodo non valido");
        this.metodo = metodo;
    }

    public void setStato(STATO_PAGAMENTO stato) {
        if(stato == null)
            throw new IllegalArgumentException("Stato non valido");
        this.stato = stato;
    }

    @Override
    public String toString() {
        // stampa idPagamento , nome cliente e totale
        return "%-6d | %-20s | %-8s$".formatted(idPagamento,ordine.getCliente().getNome(),importo);
    }
}
