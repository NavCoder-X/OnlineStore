package service;

import dao.CategoriaDAO;
import dao.ProdottoDAO;
import model.Categoria;
import model.Prodotto;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

public class ProdottoService {
    private final ProdottoDAO prodottoDAO;
    private final CategoriaDAO categoriaDAO;

    public ProdottoService(Connection connection) throws SQLException {
        prodottoDAO = new ProdottoDAO(connection);
        categoriaDAO = new CategoriaDAO(connection);
    }

    public boolean inserisci(Prodotto prodotto) throws SQLException {
        if (prodotto == null || !categoriaDAO.exists(prodotto.getCategoria())) return false;
        return prodottoDAO.inserisci(prodotto);
    }

    public boolean aggiorna(Prodotto prodotto) throws SQLException {
        if (prodotto == null || prodotto.getIdProdotto() <= 0
                || !categoriaDAO.exists(prodotto.getCategoria())) return false;
        return prodottoDAO.update(prodotto);
    }

    public Prodotto findById(int idProdotto) throws SQLException {
        return prodottoDAO.findById(idProdotto);
    }

    public ArrayList<Prodotto> find(String valore, String campo) throws SQLException {
        return prodottoDAO.find(valore, campo);
    }

    public ArrayList<Prodotto> listProdotti() throws SQLException {
        return prodottoDAO.listProdotti();
    }

    public ArrayList<Categoria> listCategorie() throws SQLException {
        return categoriaDAO.listCategories();
    }

    public boolean creaCategoria(Categoria categoria) throws SQLException {
        return categoriaDAO.inserisci(categoria);
    }

    public boolean aggiornaCategoria(Categoria categoriaEsistente, Categoria nuovaCategoria)
            throws SQLException {
        return categoriaDAO.update(categoriaEsistente, nuovaCategoria);
    }

    public boolean eliminaCategoria(Categoria categoria) throws SQLException {
        return categoriaDAO.elimina(categoria);
    }

    public boolean elimina(int idProdotto) throws SQLException {
        return prodottoDAO.elimina(idProdotto);
    }
}
