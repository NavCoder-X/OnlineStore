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
                selectDettagliConEntita()
                        + " ORDER BY df.PrezzoFornito, df.IDDettaglioFornitore",
                null,
                null
        );
    }

    public DettaglioFornitore findByFornitoreAndProdotto(int idFornitore, int idProdotto)
            throws SQLException {
        if (idFornitore <= 0 || idProdotto <= 0) return null;
        String sql = """
                SELECT * FROM DettaglioFornitore
                WHERE IDFornitore = ? AND IDProdotto = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idFornitore);
            ps.setInt(2, idProdotto);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mappaResultSet(rs) : null;
            }
        }
    }

    public boolean existsAssociazione(int idFornitore, int idProdotto) throws SQLException {
        if (idFornitore <= 0 || idProdotto <= 0) return false;
        String sql = """
                SELECT 1 FROM DettaglioFornitore
                WHERE IDFornitore = ? AND IDProdotto = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idFornitore);
            ps.setInt(2, idProdotto);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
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
                selectDettagliConEntita() + " WHERE df." + colonna + " = ?",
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
                    dettagli.add(mappaResultSetConEntita(rs));
                }
            }
        }
        return dettagli;
    }

    private static String selectDettagliConEntita() {
        return """
                SELECT df.IDDettaglioFornitore, df.PrezzoFornito,
                       f.IDFornitore AS F_IDFornitore,
                       f.RagioneSociale AS F_RagioneSociale, f.IVA AS F_IVA,
                       f.Telefono AS F_Telefono, f.Email AS F_Email,
                       f.Indirizzo AS F_Indirizzo,
                       p.IDProdotto AS P_IDProdotto, p.Nome AS P_Nome,
                       p.Marca AS P_Marca, p.Descrizione AS P_Descrizione,
                       p.Quantita AS P_Quantita, p.Prezzo AS P_Prezzo,
                       p.Tipo AS P_Tipo
                FROM DettaglioFornitore df
                JOIN Fornitore f ON f.IDFornitore = df.IDFornitore
                JOIN Prodotto p ON p.IDProdotto = df.IDProdotto
                """;
    }

    private DettaglioFornitore mappaResultSetConEntita(ResultSet rs) throws SQLException {
        Fornitore fornitore = new Fornitore(
                rs.getInt("F_IDFornitore"),
                rs.getString("F_RagioneSociale"),
                rs.getString("F_IVA"),
                rs.getString("F_Telefono"),
                rs.getString("F_Email"),
                rs.getString("F_Indirizzo")
        );
        Prodotto prodotto = new Prodotto(
                rs.getInt("P_IDProdotto"),
                rs.getString("P_Nome"),
                rs.getString("P_Marca"),
                rs.getString("P_Descrizione"),
                rs.getInt("P_Quantita"),
                rs.getBigDecimal("P_Prezzo"),
                new model.Categoria(rs.getString("P_Tipo"))
        );
        return new DettaglioFornitore(
                rs.getInt("IDDettaglioFornitore"),
                fornitore,
                rs.getBigDecimal("PrezzoFornito"),
                prodotto
        );
    }
}
