package dao;

import model.DettaglioFornitore;
import model.Fornitore;
import model.Prodotto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

public class DettaglioFornitoreDAO {
    private final Connection connection;
    private static final Map<String, String> COLONNE_RICERCA = Map.of(
            "iddettagliofornitore", "IDDettaglioFornitore",
            "prezzofornito", "PrezzoFornito",
            "idfornitore", "IDFornitore",
            "idprodotto", "IDProdotto"
    );

    public DettaglioFornitoreDAO(Connection connection) throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new IllegalArgumentException("Connessione non valida");
        }
        this.connection = connection;
    }

    public DettaglioFornitore mappaResultSet(ResultSet rs) throws SQLException {
        int idFornitore = rs.getInt("IDFornitore");
        int idProdotto = rs.getInt("IDProdotto");
        Fornitore fornitore = new FornitoreDAO(connection).findById(idFornitore);
        Prodotto prodotto = new ProdottoDAO(connection).findById(idProdotto);
        if (fornitore == null || prodotto == null) {
            throw new SQLException("Fornitore o prodotto associato al dettaglio non trovato");
        }
        return new DettaglioFornitore(
                rs.getInt("IDDettaglioFornitore"),
                fornitore,
                rs.getBigDecimal("PrezzoFornito"),
                prodotto
        );
    }

    public void riempiPreparedStatement(PreparedStatement ps, DettaglioFornitore dettaglio)
            throws SQLException {
        ps.setBigDecimal(1, dettaglio.getPrezzoFornito());
        ps.setInt(2, dettaglio.getFornitore().getIdFornitore());
        ps.setInt(3, dettaglio.getProdotto().getIdProdotto());
    }

    public void riempiPreaparedStatement(PreparedStatement ps, DettaglioFornitore dettaglio)
            throws SQLException {
        riempiPreparedStatement(ps, dettaglio);
    }

    public boolean inserisci(DettaglioFornitore dettaglio) throws SQLException {
        if (dettaglio == null
                || dettaglio.getFornitore().getIdFornitore() <= 0
                || dettaglio.getProdotto().getIdProdotto() <= 0) return false;

        String sql = """
                INSERT INTO DettaglioFornitore (PrezzoFornito, IDFornitore, IDProdotto)
                VALUES (?, ?, ?)
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            riempiPreparedStatement(ps, dettaglio);
            if (ps.executeUpdate() == 0) return false;
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) return false;
                dettaglio.setIdDettaglioFornitore(rs.getInt(1));
                return true;
            }
        }
    }

    public boolean elimina(int idDettaglioFornitore) throws SQLException {
        if (idDettaglioFornitore <= 0) return false;

        String sql = "DELETE FROM DettaglioFornitore WHERE IDDettaglioFornitore = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idDettaglioFornitore);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean elimina(DettaglioFornitore dettaglio) throws SQLException {
        if (dettaglio == null) return false;
        return elimina(dettaglio.getIdDettaglioFornitore());
    }

    public boolean update(DettaglioFornitore dettaglio) throws SQLException {
        if (dettaglio == null || dettaglio.getIdDettaglioFornitore() <= 0
                || dettaglio.getFornitore().getIdFornitore() <= 0
                || dettaglio.getProdotto().getIdProdotto() <= 0) return false;

        String sql = """
                UPDATE DettaglioFornitore
                SET PrezzoFornito = ?, IDFornitore = ?, IDProdotto = ?
                WHERE IDDettaglioFornitore = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            riempiPreparedStatement(ps, dettaglio);
            ps.setInt(4, dettaglio.getIdDettaglioFornitore());
            return ps.executeUpdate() > 0;
        }
    }

    public ArrayList<DettaglioFornitore> listDettaglioFornitore() throws SQLException {
        return eseguiRicerca(
                "SELECT * FROM DettaglioFornitore ORDER BY PrezzoFornito, IDDettaglioFornitore",
                null,
                null
        );
    }

    public ArrayList<DettaglioFornitore> find(String attribute, String tipo) throws SQLException {
        if (attribute == null || tipo == null) {
            throw new IllegalArgumentException("Valore e colonna di ricerca sono obbligatori");
        }
        String colonna = COLONNE_RICERCA.get(tipo.toLowerCase(Locale.ROOT));
        if (colonna == null) {
            throw new IllegalArgumentException(
                    "Colonna di ricerca DettaglioFornitore non valida: " + tipo);
        }
        return eseguiRicerca(
                "SELECT * FROM DettaglioFornitore WHERE " + colonna + " = ?",
                attribute,
                null
        );
    }

    private ArrayList<DettaglioFornitore> eseguiRicerca(String sql, String valore, Integer id)
            throws SQLException {
        ArrayList<DettaglioFornitore> dettagli = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (id != null) ps.setInt(1, id);
            else if (valore != null) ps.setString(1, valore);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    dettagli.add(mappaResultSet(rs));
                }
            }
        }
        return dettagli;
    }
}
