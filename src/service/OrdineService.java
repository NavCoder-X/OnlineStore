package service;

import dao.ClienteDAO;
import dao.DettaglioOrdineDAO;
import dao.OrdineDAO;
import dao.PagamentoDAO;
import dao.ProdottoDAO;
import database.JdbcTransaction;
import model.Cliente;
import model.DettaglioOrdine;
import model.Ordine;
import model.Pagamento;
import model.Prodotto;
import model.STATO;
import model.STATO_PAGAMENTO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

public class OrdineService {
    private final OrdineDAO ordineDAO;
    private final DettaglioOrdineDAO dettaglioOrdineDAO;
    private final ProdottoDAO prodottoDAO;
    private final ClienteDAO clienteDAO;
    private final PagamentoDAO pagamentoDAO;
    private final Connection connection;

    public OrdineService(Connection connection) throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new IllegalArgumentException("Connessione non valida");
        }
        this.connection = connection;
        ordineDAO = new OrdineDAO(connection);
        dettaglioOrdineDAO = new DettaglioOrdineDAO(connection);
        prodottoDAO = new ProdottoDAO(connection);
        clienteDAO = new ClienteDAO(connection);
        pagamentoDAO = new PagamentoDAO(connection);
    }

    public boolean createOrdine(int idCliente, Map<Integer, Integer> prodotti) throws SQLException {
        if (idCliente <= 0 || prodotti == null || prodotti.isEmpty()) return false;

        Map<Integer, Integer> richieste = new TreeMap<>();
        for (Map.Entry<Integer, Integer> entry : prodotti.entrySet()) {
            if (entry.getKey() == null || entry.getKey() <= 0
                    || entry.getValue() == null || entry.getValue() <= 0) return false;
            richieste.put(entry.getKey(), entry.getValue());
        }

        try (JdbcTransaction transaction = new JdbcTransaction(connection)) {
            Cliente cliente = clienteDAO.findById(idCliente);
            if (cliente == null) return false;

            Map<Integer, Prodotto> prodottiDB = new TreeMap<>();
            for (Map.Entry<Integer, Integer> entry : richieste.entrySet()) {
                Prodotto prodotto = prodottoDAO.findByIdForUpdate(entry.getKey());
                if (prodotto == null || entry.getValue() > prodotto.getQuantita()) return false;
                prodottiDB.put(entry.getKey(), prodotto);
            }

            Ordine ordine = new Ordine(cliente);
            if (!ordineDAO.inserisci(ordine)) return false;

            BigDecimal totale = BigDecimal.ZERO;
            for (Map.Entry<Integer, Integer> entry : richieste.entrySet()) {
                Prodotto prodotto = prodottiDB.get(entry.getKey());
                int quantita = entry.getValue();
                BigDecimal prezzoStorico = prodotto.getPrezzo();
                DettaglioOrdine dettaglio =
                        new DettaglioOrdine(prodotto, quantita, prezzoStorico, ordine);
                if (!dettaglioOrdineDAO.inserisci(dettaglio)) return false;

                totale = totale.add(prezzoStorico.multiply(BigDecimal.valueOf(quantita)));
                prodotto.setQuantita(prodotto.getQuantita() - quantita);
                if (!prodottoDAO.update(prodotto)) return false;
            }

            ordine.setPrezzoTot(totale);
            if (!ordineDAO.update(ordine)) return false;

            transaction.commit();
            return true;
        }
    }

    public boolean annullaOrdine(int idOrdine) throws SQLException {
        if (idOrdine <= 0) return false;

        try (JdbcTransaction transaction = new JdbcTransaction(connection)) {
            Ordine ordine = ordineDAO.findByIdForUpdate(idOrdine);
            if (ordine == null || ordine.getStato() == STATO.ANNULLATO
                    || ordine.getStato() == STATO.CONSEGNATO) return false;

            ArrayList<Pagamento> pagamenti = pagamentoDAO.findByOrdine(idOrdine);
            for (Pagamento pagamento : pagamenti) {
                if (pagamento.getStato() == STATO_PAGAMENTO.COMPLETATO) return false;
            }

            ArrayList<DettaglioOrdine> dettagli =
                    dettaglioOrdineDAO.find(String.valueOf(idOrdine), "IDOrdine");
            for (DettaglioOrdine dettaglio : dettagli) {
                Prodotto prodotto = prodottoDAO.findByIdForUpdate(
                        dettaglio.getProdotto().getIdProdotto());
                if (prodotto == null) {
                    throw new SQLException("Prodotto dell'ordine non trovato durante l'annullamento");
                }
                prodotto.setQuantita(Math.addExact(
                        prodotto.getQuantita(), dettaglio.getQuantita()));
                if (!prodottoDAO.update(prodotto)) return false;
            }

            ordine.setAnnullato();
            if (!ordineDAO.update(ordine)) return false;

            transaction.commit();
            return true;
        }
    }

    public ArrayList<Ordine> listOrdini() throws SQLException {
        return ordineDAO.listOrdini();
    }
}
