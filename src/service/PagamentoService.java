package service;

import dao.OrdineDAO;
import dao.PagamentoDAO;
import database.JdbcTransaction;
import model.METODO_PAGAMENTO;
import model.Ordine;
import model.Pagamento;
import model.STATO;
import model.STATO_PAGAMENTO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

public class PagamentoService {
    private final PagamentoDAO pagamentoDAO;
    private final OrdineDAO ordineDAO;
    private final Connection connection;

    public PagamentoService(Connection connection) throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new IllegalArgumentException("Connessione non valida");
        }
        this.connection = connection;
        ordineDAO = new OrdineDAO(connection);
        pagamentoDAO = new PagamentoDAO(connection);
    }

    public boolean effettuaPagamento(int idOrdine, METODO_PAGAMENTO metodoPagamento)
            throws SQLException {
        if (idOrdine <= 0 || metodoPagamento == null) {
            throw new IllegalArgumentException("ID ordine o metodo di pagamento non valido");
        }
        return registraTentativo(idOrdine, null, metodoPagamento);
    }

    public boolean effettuaPagamento(int idOrdine, BigDecimal importo,
                                     METODO_PAGAMENTO metodoPagamento) throws SQLException {
        if (idOrdine <= 0 || metodoPagamento == null
                || importo == null || importo.signum() <= 0) {
            throw new IllegalArgumentException("Ordine, importo e metodo di pagamento validi sono obbligatori");
        }
        BigDecimal importoSql;
        try {
            importoSql = importo.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("L'importo non può avere più di due decimali", e);
        }
        return registraTentativo(idOrdine, importoSql, metodoPagamento);
    }

    public boolean effettuaPagamento(Ordine ordine, METODO_PAGAMENTO metodoPagamento)
            throws SQLException {
        if (ordine == null) return false;
        return effettuaPagamento(ordine.getIdOrdine(), metodoPagamento);
    }

    public boolean efettuaPagamento(int idOrdine, METODO_PAGAMENTO metodoPagamento)
            throws SQLException {
        return effettuaPagamento(idOrdine, metodoPagamento);
    }

    public boolean efettuaPagamento(Ordine ordine, METODO_PAGAMENTO metodoPagamento)
            throws SQLException {
        return effettuaPagamento(ordine, metodoPagamento);
    }

    public ArrayList<Pagamento> findPagamentiByOrdine(int idOrdine) throws SQLException {
        return pagamentoDAO.findByOrdine(idOrdine);
    }

    public ArrayList<Pagamento> listPagamenti() throws SQLException {
        return pagamentoDAO.listPagamenti();
    }

    private boolean registraTentativo(int idOrdine, BigDecimal importoRichiesto,
                                      METODO_PAGAMENTO metodoPagamento) throws SQLException {
        try (JdbcTransaction transaction = new JdbcTransaction(connection)) {
            Ordine ordine = ordineDAO.findByIdForUpdate(idOrdine);
            if (ordine == null) return false;

            BigDecimal importo = importoRichiesto == null
                    ? ordine.getPrezzoTot() : importoRichiesto;
            boolean valido = ordine.getPrezzoTot() != null
                    && ordine.getPrezzoTot().signum() > 0
                    && importo.compareTo(ordine.getPrezzoTot()) == 0
                    && ordine.getStato() == STATO.IN_ELABORAZIONE;

            ArrayList<Pagamento> pagamenti = pagamentoDAO.findByOrdine(idOrdine);
            for (Pagamento pagamento : pagamenti) {
                if (pagamento.getStato() == STATO_PAGAMENTO.COMPLETATO) {
                    valido = false;
                    break;
                }
            }

            STATO_PAGAMENTO esito = valido
                    ? STATO_PAGAMENTO.COMPLETATO : STATO_PAGAMENTO.RIFIUTATO;
            Pagamento tentativo = new Pagamento(importo, metodoPagamento, esito, ordine);
            if (!pagamentoDAO.inserisci(tentativo)) {
                throw new SQLException("Impossibile registrare il tentativo di pagamento");
            }

            if (valido) {
                ordine.setSpedito();
                if (!ordineDAO.update(ordine)) {
                    throw new SQLException("Impossibile aggiornare lo stato dell'ordine pagato");
                }
            }

            transaction.commit();
            return valido;
        }
    }
}
