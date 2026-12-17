package service;

import dao.DettaglioFornitoreDAO;
import dao.FornitoreDAO;
import dao.ProdottoDAO;
import model.DettaglioFornitore;
import model.Fornitore;
import model.Prodotto;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

public class FornitoreService {
    private final FornitoreDAO fornitoreDAO;
    private final DettaglioFornitoreDAO dettaglioDAO;
    private final ProdottoDAO prodottoDAO;

    public FornitoreService(Connection connection) throws SQLException {
        fornitoreDAO = new FornitoreDAO(connection);
        dettaglioDAO = new DettaglioFornitoreDAO(connection);
        prodottoDAO = new ProdottoDAO(connection);
    }

    public boolean inserisci(Fornitore fornitore) throws SQLException {
        return fornitoreDAO.inserisci(fornitore);
    }

    public boolean aggiorna(Fornitore fornitore) throws SQLException {
        return fornitoreDAO.update(fornitore);
    }

    public boolean elimina(int idFornitore) throws SQLException {
        return fornitoreDAO.elimina(idFornitore);
    }

    public ArrayList<Fornitore> listFornitori() throws SQLException {
        return fornitoreDAO.listFornitori();
    }

    public boolean associaProdotto(int idFornitore, int idProdotto, BigDecimal prezzoFornito)
            throws SQLException {
        if (idFornitore <= 0 || idProdotto <= 0
                || prezzoFornito == null || prezzoFornito.signum() <= 0) {
            return false;
        }

        Fornitore fornitore = fornitoreDAO.findById(idFornitore);
        Prodotto prodotto = prodottoDAO.findById(idProdotto);
        if (fornitore == null || prodotto == null
                || dettaglioDAO.existsAssociazione(idFornitore, idProdotto)) {
            return false;
        }
        return dettaglioDAO.inserisci(new DettaglioFornitore(
                fornitore,
                prezzoFornito,
                prodotto));
    }

    public boolean aggiornaAssociazione(DettaglioFornitore dettaglio) throws SQLException {
        return dettaglioDAO.update(dettaglio);
    }

    public boolean rimuoviAssociazione(int idDettaglioFornitore) throws SQLException {
        return dettaglioDAO.elimina(idDettaglioFornitore);
    }

    public ArrayList<Prodotto> findProdottiForniti(int idFornitore) throws SQLException {
        if (idFornitore <= 0) return new ArrayList<>();
        return prodottoDAO.findByFornitore(idFornitore);
    }

    public ArrayList<DettaglioFornitore> findAssociazioni(int idFornitore) throws SQLException {
        return dettaglioDAO.find(String.valueOf(idFornitore), "IDFornitore");
    }
}
