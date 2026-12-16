package dao;

import model.DettaglioOrdine;
import model.Ordine;
import model.Prodotto;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

public class DettaglioOrdineDAO {
    private final Connection connection;
    private static final Map<String, String> COLONNE_RICERCA = Map.of(
            "iddettaglioordine", "IDDettaglioOrdine",
            "quantita", "Quantita",
            "prezzounitario", "PrezzoUnitario",
            "idprodotto", "IDProdotto",
            "idordine", "IDOrdine"
    );

    public DettaglioOrdineDAO(Connection connection) throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new IllegalArgumentException("Connessione non valida");
        }
        this.connection = connection;
    }

    public DettaglioOrdine mappaResultSet(ResultSet rs) throws SQLException {
        int idDettaglioOrdine = rs.getInt("IDDettaglioOrdine");
        int quantita = rs.getInt("Quantita");
        BigDecimal prezzoUnitario = rs.getBigDecimal("PrezzoUnitario");
        int idOrdine = rs.getInt("IDOrdine");
        int idProdotto = rs.getInt("IDProdotto");

        Prodotto prodotto = new ProdottoDAO(connection).findById(idProdotto);
        Ordine ordine = new OrdineDAO(connection).findById(idOrdine);
        if (prodotto == null || ordine == null) {
            throw new SQLException("Prodotto o ordine associato al dettaglio non trovato");
        }
        return new DettaglioOrdine(idDettaglioOrdine, prodotto, quantita, prezzoUnitario, ordine);
    }

    public void riempiPreparedStatement(PreparedStatement ps, DettaglioOrdine dettaglio)
            throws SQLException {
        ps.setInt(1, dettaglio.getQuantita());
        ps.setBigDecimal(2, dettaglio.getPrezzoUnitario());
        ps.setInt(3, dettaglio.getProdotto().getIdProdotto());
        ps.setInt(4, dettaglio.getOrdine().getIdOrdine());
    }

    public boolean inserisci(DettaglioOrdine dettaglio) throws SQLException {
        if (dettaglio == null
                || dettaglio.getProdotto().getIdProdotto() <= 0
                || dettaglio.getOrdine().getIdOrdine() <= 0) return false;

        String sql = """
                INSERT INTO DettaglioOrdine (Quantita, PrezzoUnitario, IDProdotto, IDOrdine)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            riempiPreparedStatement(ps, dettaglio);
            if (ps.executeUpdate() == 0) return false;
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) return false;
                dettaglio.setIdDettaglioOrdine(rs.getInt(1));
                return true;
            }
        }
    }

    public boolean elimina(int idDettaglioOrdine) throws SQLException {
        if (idDettaglioOrdine <= 0) return false;

        String sql = "DELETE FROM DettaglioOrdine WHERE IDDettaglioOrdine = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idDettaglioOrdine);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(DettaglioOrdine dettaglio) throws SQLException {
        if (dettaglio == null || dettaglio.getIdDettaglioOrdine() <= 0
                || dettaglio.getProdotto().getIdProdotto() <= 0
                || dettaglio.getOrdine().getIdOrdine() <= 0) return false;

        String sql = """
                UPDATE DettaglioOrdine
                SET Quantita = ?, PrezzoUnitario = ?, IDProdotto = ?, IDOrdine = ?
                WHERE IDDettaglioOrdine = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            riempiPreparedStatement(ps, dettaglio);
            ps.setInt(5, dettaglio.getIdDettaglioOrdine());
            return ps.executeUpdate() > 0;
        }
    }

    public ArrayList<DettaglioOrdine> listDettaglioOrdine() throws SQLException {
        return eseguiRicerca(
                "SELECT * FROM DettaglioOrdine ORDER BY IDOrdine, IDDettaglioOrdine", null, null);
    }

    public ArrayList<DettaglioOrdine> find(String attribute, String tipo) throws SQLException {
        if (attribute == null || tipo == null) {
            throw new IllegalArgumentException("Valore e colonna di ricerca sono obbligatori");
        }
        String colonna = COLONNE_RICERCA.get(tipo.toLowerCase(Locale.ROOT));
        if (colonna == null) {
            throw new IllegalArgumentException("Colonna di ricerca DettaglioOrdine non valida: " + tipo);
        }
        return eseguiRicerca("SELECT * FROM DettaglioOrdine WHERE " + colonna + " = ?", attribute, null);
    }

    private ArrayList<DettaglioOrdine> eseguiRicerca(String sql, String valore, Integer id)
            throws SQLException {
        ArrayList<DettaglioOrdine> dettagli = new ArrayList<>();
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
