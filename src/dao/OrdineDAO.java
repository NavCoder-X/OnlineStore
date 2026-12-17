package dao;

import model.Cliente;
import model.Ordine;
import model.STATO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

public class OrdineDAO {
    private final Connection connection;
    private static final Map<String, String> COLONNE_RICERCA = Map.of(
            "idordine", "IDOrdine",
            "stato", "Stato",
            "time_stamp", "Time_stamp",
            "timestamp", "Time_stamp",
            "prezzotot", "PrezzoTot",
            "idcliente", "IDCliente"
    );

    public OrdineDAO(Connection connection) throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new IllegalArgumentException("Connessione non valida");
        }
        this.connection = connection;
    }

    public Ordine mappaResultSet(ResultSet rs) throws SQLException {
        int idOrdine = rs.getInt("IDOrdine");
        STATO stato = STATO.valueOf(rs.getString("Stato").replace(' ', '_').toUpperCase(Locale.ROOT));
        Timestamp timestamp = rs.getTimestamp("Time_stamp");
        BigDecimal prezzoTot = rs.getBigDecimal("PrezzoTot");
        int idCliente = rs.getInt("IDCliente");

        Cliente cliente = new ClienteDAO(connection).findById(idCliente);
        if (cliente == null) {
            throw new SQLException("Cliente " + idCliente + " associato all'ordine non trovato");
        }
        if (timestamp == null) {
            throw new SQLException("Timestamp mancante per l'ordine " + idOrdine);
        }
        return new Ordine(idOrdine, cliente, prezzoTot, stato, timestamp.toLocalDateTime());
    }

    public void riempiPreparedStatement(PreparedStatement ps, Ordine ordine) throws SQLException {
        ps.setString(1, valoreSql(ordine.getStato()));
        if (ordine.getTimeStamp() == null) ps.setTimestamp(2, null);
        else ps.setTimestamp(2, Timestamp.valueOf(ordine.getTimeStamp()));
        ps.setBigDecimal(3, ordine.getPrezzoTot());
        ps.setInt(4, ordine.getCliente().getIdCliente());
    }

    public boolean inserisci(Ordine ordine) throws SQLException {
        if (ordine == null || ordine.getCliente().getIdCliente() <= 0) return false;

        String sql;
        if (ordine.getTimeStamp() == null) {
            sql = "INSERT INTO Ordine (Stato, PrezzoTot, IDCliente) VALUES (?, ?, ?)";
        } else {
            sql = "INSERT INTO Ordine (Stato, Time_stamp, PrezzoTot, IDCliente) VALUES (?, ?, ?, ?)";
        }

        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            if (ordine.getTimeStamp() == null) {
                ps.setString(1, valoreSql(ordine.getStato()));
                ps.setBigDecimal(2, ordine.getPrezzoTot());
                ps.setInt(3, ordine.getCliente().getIdCliente());
            } else {
                riempiPreparedStatement(ps, ordine);
            }

            if (ps.executeUpdate() == 0) return false;
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) return false;
                ordine.setIdOrdine(rs.getInt(1));
            }
        }

        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT Time_stamp FROM Ordine WHERE IDOrdine = ?")) {
            ps.setInt(1, ordine.getIdOrdine());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Impossibile rileggere il timestamp dell'ordine inserito");
                }
                Timestamp timestamp = rs.getTimestamp("Time_stamp");
                if (timestamp != null) ordine.setTimeStamp(timestamp.toLocalDateTime());
            }
        }
        return true;
    }

    public boolean elimina(int idOrdine) throws SQLException {
        if (idOrdine <= 0) return false;

        String sql = "DELETE FROM Ordine WHERE IDOrdine = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idOrdine);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Ordine ordine) throws SQLException {
        if (ordine == null || ordine.getIdOrdine() <= 0
                || ordine.getCliente().getIdCliente() <= 0) return false;

        String sql;
        if (ordine.getTimeStamp() == null) {
            sql = """
                    UPDATE Ordine
                    SET Stato = ?, PrezzoTot = ?, IDCliente = ?
                    WHERE IDOrdine = ?
                    """;
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, valoreSql(ordine.getStato()));
                ps.setBigDecimal(2, ordine.getPrezzoTot());
                ps.setInt(3, ordine.getCliente().getIdCliente());
                ps.setInt(4, ordine.getIdOrdine());
                return ps.executeUpdate() > 0;
            }
        }

        sql = """
                UPDATE Ordine
                SET Stato = ?, Time_stamp = ?, PrezzoTot = ?, IDCliente = ?
                WHERE IDOrdine = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            riempiPreparedStatement(ps, ordine);
            ps.setInt(5, ordine.getIdOrdine());
            return ps.executeUpdate() > 0;
        }
    }

    public ArrayList<Ordine> listOrdini() throws SQLException {
        return eseguiRicerca(selectOrdiniConCliente()
                + " ORDER BY o.Time_stamp DESC, o.IDOrdine DESC", null, null);
    }

    public ArrayList<Ordine> find(String attribute, String tipo) throws SQLException {
        if (attribute == null || tipo == null) {
            throw new IllegalArgumentException("Valore e colonna di ricerca sono obbligatori");
        }
        String colonna = COLONNE_RICERCA.get(tipo.toLowerCase(Locale.ROOT));
        if (colonna == null) {
            throw new IllegalArgumentException("Colonna di ricerca Ordine non valida: " + tipo);
        }
        return eseguiRicerca(selectOrdiniConCliente() + " WHERE o." + colonna + " = ?",
                attribute, null);
    }

    public Ordine findById(int idOrdine) throws SQLException {
        if (idOrdine <= 0) return null;
        ArrayList<Ordine> risultati = eseguiRicerca(
                selectOrdiniConCliente() + " WHERE o.IDOrdine = ?", null, idOrdine);
        return risultati.isEmpty() ? null : risultati.get(0);
    }

    private ArrayList<Ordine> eseguiRicerca(String sql, String valore, Integer id) throws SQLException {
        ArrayList<Ordine> ordini = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (id != null) ps.setInt(1, id);
            else if (valore != null) ps.setString(1, valore);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ordini.add(mappaResultSetConCliente(rs));
                }
            }
        }
        return ordini;
    }

    private static String selectOrdiniConCliente() {
        return """
                SELECT o.IDOrdine, o.Stato, o.Time_stamp, o.PrezzoTot,
                       c.IDCliente AS C_IDCliente, c.Nome AS C_Nome,
                       c.Cognome AS C_Cognome, c.CF AS C_CF,
                       c.Email AS C_Email, c.Telefono AS C_Telefono,
                       c.`password` AS C_Password, c.DataRegistrazione AS C_DataRegistrazione
                FROM Ordine o
                JOIN Cliente c ON c.IDCliente = o.IDCliente
                """;
    }

    private Ordine mappaResultSetConCliente(ResultSet rs) throws SQLException {
        java.sql.Date dataRegistrazione = rs.getDate("C_DataRegistrazione");
        Cliente cliente = new Cliente(
                rs.getInt("C_IDCliente"),
                rs.getString("C_Nome"),
                rs.getString("C_Cognome"),
                dataRegistrazione == null ? null : dataRegistrazione.toLocalDate(),
                rs.getString("C_CF"),
                rs.getString("C_Email"),
                rs.getString("C_Telefono"),
                rs.getString("C_Password")
        );
        java.sql.Timestamp timestamp = rs.getTimestamp("Time_stamp");
        if (timestamp == null) {
            throw new SQLException("Timestamp mancante per l'ordine " + rs.getInt("IDOrdine"));
        }
        return new Ordine(
                rs.getInt("IDOrdine"),
                cliente,
                rs.getBigDecimal("PrezzoTot"),
                STATO.valueOf(rs.getString("Stato").replace(' ', '_').toUpperCase(Locale.ROOT)),
                timestamp.toLocalDateTime()
        );
    }

    private static String valoreSql(STATO stato) {
        return stato.name().replace('_', ' ').charAt(0)
                + stato.name().replace('_', ' ').substring(1).toLowerCase(Locale.ROOT);
    }

    public Ordine findByIdForUpdate(int idOrdine) throws SQLException {
        if (idOrdine <= 0) return null;
        String sql = selectOrdiniConCliente() + " WHERE o.IDOrdine = ? FOR UPDATE";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idOrdine);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mappaResultSetConCliente(rs);
                return null;
            }
        }
    }
}
