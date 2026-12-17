package dao;

import model.METODO_PAGAMENTO;
import model.Ordine;
import model.Pagamento;
import model.STATO_PAGAMENTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

public class PagamentoDAO {
    private final Connection connection;
    // Le colonne dinamiche sono ammesse solo tramite questa lista di allowlist.
    private static final Map<String, String> COLONNE_RICERCA = Map.of(
            "idpagamento", "IDPagamento",
            "time_stamp", "Time_stamp",
            "timestamp", "Time_stamp",
            "importo", "Importo",
            "metodo", "Metodo",
            "stato", "Stato",
            "idordine", "IDOrdine"
    );

    public PagamentoDAO(Connection connection) throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new IllegalArgumentException("Connessione non valida");
        }
        this.connection = connection;
    }

    public Pagamento mappaResultSet(ResultSet rs) throws SQLException {
        int idPagamento = rs.getInt("IDPagamento");
        Timestamp timestamp = rs.getTimestamp("Time_stamp");
        Ordine ordine = new OrdineDAO(connection).findById(rs.getInt("IDOrdine"));
        if (ordine == null) {
            throw new SQLException("Ordine associato al pagamento " + idPagamento + " non trovato");
        }
        return new Pagamento(
                idPagamento,
                timestamp == null ? null : timestamp.toLocalDateTime(),
                rs.getBigDecimal("Importo"),
                METODO_PAGAMENTO.valueOf(
                        rs.getString("Metodo").replace(' ', '_').toUpperCase(Locale.ROOT)),
                STATO_PAGAMENTO.valueOf(
                        rs.getString("Stato").replace(' ', '_').toUpperCase(Locale.ROOT)),
                ordine
        );
    }

    public void riempiPreparedStatement(PreparedStatement ps, Pagamento pagamento) throws SQLException {
        ps.setBigDecimal(1, pagamento.getImporto());
        ps.setString(2, valoreSql(pagamento.getMetodo().name()));
        ps.setString(3, valoreSql(pagamento.getStato().name()));
        ps.setInt(4, pagamento.getOrdine().getIdOrdine());
    }

    public boolean inserisci(Pagamento pagamento) throws SQLException {
        if (pagamento == null || pagamento.getOrdine().getIdOrdine() <= 0) return false;

        String sql = """
                INSERT INTO Pagamento (Importo, Metodo, Stato, IDOrdine)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            riempiPreparedStatement(ps, pagamento);
            if (ps.executeUpdate() == 0) return false;
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) return false;
                pagamento.setIdPagamento(rs.getInt(1));
            }
        }

        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT Time_stamp FROM Pagamento WHERE IDPagamento = ?")) {
            ps.setInt(1, pagamento.getIdPagamento());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Impossibile rileggere il timestamp del pagamento inserito");
                }
                Timestamp timestamp = rs.getTimestamp("Time_stamp");
                if (timestamp != null) pagamento.setTimeStamp(timestamp.toLocalDateTime());
            }
        }
        return true;
    }

    public boolean elimina(int idPagamento) throws SQLException {
        if (idPagamento <= 0) return false;

        String sql = "DELETE FROM Pagamento WHERE IDPagamento = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idPagamento);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Pagamento pagamento) throws SQLException {
        if (pagamento == null || pagamento.getIdPagamento() <= 0
                || pagamento.getOrdine().getIdOrdine() <= 0) return false;

        String sql = """
                UPDATE Pagamento
                SET Importo = ?, Metodo = ?, Stato = ?, IDOrdine = ?
                WHERE IDPagamento = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            riempiPreparedStatement(ps, pagamento);
            ps.setInt(5, pagamento.getIdPagamento());
            return ps.executeUpdate() > 0;
        }
    }

    public ArrayList<Pagamento> listPagamenti() throws SQLException {
        return eseguiRicerca(
                selectPagamentiConOrdine()
                        + " ORDER BY p.Time_stamp DESC, p.IDPagamento DESC",
                null,
                null
        );
    }

    public ArrayList<Pagamento> find(String attribute, String tipo) throws SQLException {
        if (attribute == null || tipo == null) {
            throw new IllegalArgumentException("Valore e colonna di ricerca sono obbligatori");
        }
        String colonna = COLONNE_RICERCA.get(tipo.toLowerCase(Locale.ROOT));
        if (colonna == null) {
            throw new IllegalArgumentException("Colonna di ricerca Pagamento non valida: " + tipo);
        }
        return eseguiRicerca(
                selectPagamentiConOrdine() + " WHERE p." + colonna + " = ?", attribute, null);
    }

    public Pagamento findById(int idPagamento) throws SQLException {
        if (idPagamento <= 0) return null;
        ArrayList<Pagamento> risultati = eseguiRicerca(
                selectPagamentiConOrdine() + " WHERE p.IDPagamento = ?", null, idPagamento);
        return risultati.isEmpty() ? null : risultati.get(0);
    }

    public ArrayList<Pagamento> findByOrdine(int idOrdine) throws SQLException {
        if (idOrdine <= 0) return new ArrayList<>();
        return eseguiRicerca(
                selectPagamentiConOrdine()
                        + " WHERE p.IDOrdine = ? ORDER BY p.Time_stamp DESC, p.IDPagamento DESC",
                null,
                idOrdine
        );
    }

    private ArrayList<Pagamento> eseguiRicerca(String sql, String valore, Integer id)
            throws SQLException {
        ArrayList<Pagamento> pagamenti = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (id != null) ps.setInt(1, id);
            else if (valore != null) ps.setString(1, valore);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pagamenti.add(mappaResultSetConOrdine(rs));
                }
            }
        }
        return pagamenti;
    }

    private static String selectPagamentiConOrdine() {
        return """
                SELECT p.IDPagamento, p.Time_stamp, p.Importo, p.Metodo, p.Stato,
                       o.IDOrdine AS O_IDOrdine, o.Stato AS O_Stato,
                       o.Time_stamp AS O_Time_stamp, o.PrezzoTot AS O_PrezzoTot,
                       c.IDCliente AS C_IDCliente, c.Nome AS C_Nome,
                       c.Cognome AS C_Cognome, c.CF AS C_CF,
                       c.Email AS C_Email, c.Telefono AS C_Telefono,
                       c.`password` AS C_Password, c.DataRegistrazione AS C_DataRegistrazione
                FROM Pagamento p
                JOIN Ordine o ON o.IDOrdine = p.IDOrdine
                JOIN Cliente c ON c.IDCliente = o.IDCliente
                """;
    }

    private Pagamento mappaResultSetConOrdine(ResultSet rs) throws SQLException {
        java.sql.Date dataRegistrazione = rs.getDate("C_DataRegistrazione");
        model.Cliente cliente = new model.Cliente(
                rs.getInt("C_IDCliente"),
                rs.getString("C_Nome"),
                rs.getString("C_Cognome"),
                dataRegistrazione == null ? null : dataRegistrazione.toLocalDate(),
                rs.getString("C_CF"),
                rs.getString("C_Email"),
                rs.getString("C_Telefono"),
                rs.getString("C_Password")
        );
        Timestamp ordineTimestamp = rs.getTimestamp("O_Time_stamp");
        if (ordineTimestamp == null) {
            throw new SQLException("Timestamp mancante per l'ordine " + rs.getInt("O_IDOrdine"));
        }
        Ordine ordine = new Ordine(
                rs.getInt("O_IDOrdine"),
                cliente,
                rs.getBigDecimal("O_PrezzoTot"),
                model.STATO.valueOf(
                        rs.getString("O_Stato").replace(' ', '_').toUpperCase(Locale.ROOT)),
                ordineTimestamp.toLocalDateTime()
        );
        Timestamp pagamentoTimestamp = rs.getTimestamp("Time_stamp");
        return new Pagamento(
                rs.getInt("IDPagamento"),
                pagamentoTimestamp == null ? null : pagamentoTimestamp.toLocalDateTime(),
                rs.getBigDecimal("Importo"),
                METODO_PAGAMENTO.valueOf(
                        rs.getString("Metodo").replace(' ', '_').toUpperCase(Locale.ROOT)),
                STATO_PAGAMENTO.valueOf(
                        rs.getString("Stato").replace(' ', '_').toUpperCase(Locale.ROOT)),
                ordine
        );
    }

    private static String valoreSql(String enumName) {
        if (enumName.equals("PAYPAL")) return "PayPal";
        String label = enumName.replace('_', ' ').toLowerCase(Locale.ROOT);
        return Character.toUpperCase(label.charAt(0)) + label.substring(1);
    }
}
