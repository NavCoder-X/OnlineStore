package dao;

import model.Categoria;
import model.Prodotto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

public class ProdottoDAO {
    private final Connection connection;
    private static final Map<String, String> COLONNE_RICERCA = Map.of(
            "idprodotto", "IDProdotto",
            "nome", "Nome",
            "marca", "Marca",
            "descrizione", "Descrizione",
            "quantita", "Quantita",
            "prezzo", "Prezzo",
            "tipo", "Tipo"
    );

    public ProdottoDAO(Connection connection) throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new IllegalArgumentException("Connessione non valida");
        }
        this.connection = connection;
    }

    public Prodotto mappaResultSet(ResultSet rs) throws SQLException {
        Categoria categoria = new Categoria(rs.getString("Tipo"));
        return new Prodotto(
                rs.getInt("IDProdotto"),
                rs.getString("Nome"),
                rs.getString("Marca"),
                rs.getString("Descrizione"),
                rs.getInt("Quantita"),
                rs.getBigDecimal("Prezzo"),
                categoria
        );
    }

    public PreparedStatement riempiPreparedStatement(PreparedStatement ps, Prodotto prodotto)
            throws SQLException {
        ps.setString(1, prodotto.getNome());
        ps.setString(2, prodotto.getMarca());
        ps.setString(3, prodotto.getDescrizione());
        ps.setInt(4, prodotto.getQuantita());
        ps.setBigDecimal(5, prodotto.getPrezzo());
        ps.setString(6, prodotto.getCategoria().getTipo());
        return ps;
    }

    public boolean inserisci(Prodotto prodotto) throws SQLException {
        if (prodotto == null) return false;

        String sql = """
                INSERT INTO Prodotto (Nome, Marca, Descrizione, Quantita, Prezzo, Tipo)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            riempiPreparedStatement(ps, prodotto);
            if (ps.executeUpdate() == 0) return false;

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) return false;
                prodotto.setIdProdotto(rs.getInt(1));
                return true;
            }
        }
    }

    public boolean inserici(Prodotto prodotto) throws SQLException {
        return inserisci(prodotto);
    }

    public boolean elimina(Prodotto prodotto) throws SQLException {
        if (prodotto == null) return false;
        return elimina(prodotto.getIdProdotto());
    }

    public boolean elimina(int idProdotto) throws SQLException {
        if (idProdotto <= 0) return false;

        String sql = "DELETE FROM Prodotto WHERE IDProdotto = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idProdotto);
            return ps.executeUpdate() > 0;
        }
    }

    public ArrayList<Prodotto> listProdotti() throws SQLException {
        String sql = """
                SELECT IDProdotto, Nome, Marca, Descrizione, Quantita, Prezzo, Tipo
                FROM Prodotto
                ORDER BY Nome, IDProdotto
                """;
        return eseguiRicerca(sql, null, null);
    }

    public boolean update(Prodotto prodotto) throws SQLException {
        if (prodotto == null || prodotto.getIdProdotto() <= 0) return false;

        String sql = """
                UPDATE Prodotto
                SET Nome = ?, Marca = ?, Descrizione = ?, Quantita = ?, Prezzo = ?, Tipo = ?
                WHERE IDProdotto = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            riempiPreparedStatement(ps, prodotto);
            ps.setInt(7, prodotto.getIdProdotto());
            return ps.executeUpdate() > 0;
        }
    }

    public ArrayList<Prodotto> find(String attribute, String tipo) throws SQLException {
        if (attribute == null || tipo == null) {
            throw new IllegalArgumentException("Valore e colonna di ricerca sono obbligatori");
        }
        String colonna = COLONNE_RICERCA.get(tipo.toLowerCase(Locale.ROOT));
        if (colonna == null) {
            throw new IllegalArgumentException("Colonna di ricerca Prodotto non valida: " + tipo);
        }
        return eseguiRicerca(
                "SELECT IDProdotto, Nome, Marca, Descrizione, Quantita, Prezzo, Tipo " +
                        "FROM Prodotto WHERE " + colonna + " = ?",
                attribute,
                null
        );
    }

    public Prodotto findById(int idProdotto) throws SQLException {
        if (idProdotto <= 0) return null;
        ArrayList<Prodotto> risultati = eseguiRicerca(
                "SELECT IDProdotto, Nome, Marca, Descrizione, Quantita, Prezzo, Tipo " +
                        "FROM Prodotto WHERE IDProdotto = ?",
                null,
                idProdotto
        );
        return risultati.isEmpty() ? null : risultati.get(0);
    }

    private ArrayList<Prodotto> eseguiRicerca(String sql, String valore, Integer id) throws SQLException {
        ArrayList<Prodotto> prodotti = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (id != null) ps.setInt(1, id);
            else if (valore != null) ps.setString(1, valore);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    prodotti.add(mappaResultSet(rs));
                }
            }
        }
        return prodotti;
    }


    // permette di bloccare la riga del prodtto dopo averlo ottenuto finche non subira un update e non sara ottenibile finche non accade cio
    public Prodotto findByIdForUpdate(int idProdotto) throws SQLException {
        if (idProdotto <= 0) return null;

        String sql = """
                SELECT * FROM Prodotto
                WHERE IDProdotto = ?
                FOR UPDATE
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idProdotto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mappaResultSet(rs);
                return null;
            }
        }
    }

    public Prodotto findByidForUpdate(int idProdotto) throws SQLException {
        return findByIdForUpdate(idProdotto);
    }

    public ArrayList<Prodotto> findByFornitore(int idFornitore) throws SQLException {
        if (idFornitore <= 0) return new ArrayList<>();

        String sql = """
                SELECT p.IDProdotto, p.Nome, p.Marca, p.Descrizione, p.Quantita, p.Prezzo, p.Tipo
                FROM Prodotto p
                JOIN DettaglioFornitore df ON df.IDProdotto = p.IDProdotto
                WHERE df.IDFornitore = ?
                ORDER BY p.Nome, p.IDProdotto
                """;
        ArrayList<Prodotto> prodotti = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idFornitore);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) prodotti.add(mappaResultSet(rs));
            }
        }
        return prodotti;
    }
}
