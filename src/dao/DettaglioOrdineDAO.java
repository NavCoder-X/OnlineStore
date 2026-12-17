package dao;

import model.DettaglioOrdine;
import model.Cliente;
import model.Categoria;
import model.Ordine;
import model.Prodotto;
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
                selectDettagliConEntita()
                        + " ORDER BY d.IDOrdine, d.IDDettaglioOrdine", null, null);
    }

    public ArrayList<DettaglioOrdine> find(String attribute, String tipo) throws SQLException {
        if (attribute == null || tipo == null) {
            throw new IllegalArgumentException("Valore e colonna di ricerca sono obbligatori");
        }
        String colonna = COLONNE_RICERCA.get(tipo.toLowerCase(Locale.ROOT));
        if (colonna == null) {
            throw new IllegalArgumentException("Colonna di ricerca DettaglioOrdine non valida: " + tipo);
        }
        return eseguiRicerca(
                selectDettagliConEntita() + " WHERE d." + colonna + " = ?", attribute, null);
    }

    private ArrayList<DettaglioOrdine> eseguiRicerca(String sql, String valore, Integer id)
            throws SQLException {
        ArrayList<DettaglioOrdine> dettagli = new ArrayList<>();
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
                SELECT d.IDDettaglioOrdine, d.Quantita, d.PrezzoUnitario,
                       p.IDProdotto AS P_IDProdotto, p.Nome AS P_Nome,
                       p.Marca AS P_Marca, p.Descrizione AS P_Descrizione,
                       p.Quantita AS P_Quantita, p.Prezzo AS P_Prezzo,
                       p.Tipo AS P_Tipo,
                       o.IDOrdine AS O_IDOrdine, o.Stato AS O_Stato,
                       o.Time_stamp AS O_Time_stamp, o.PrezzoTot AS O_PrezzoTot,
                       c.IDCliente AS C_IDCliente, c.Nome AS C_Nome,
                       c.Cognome AS C_Cognome, c.CF AS C_CF,
                       c.Email AS C_Email, c.Telefono AS C_Telefono,
                       c.`password` AS C_Password, c.DataRegistrazione AS C_DataRegistrazione
                FROM DettaglioOrdine d
                JOIN Prodotto p ON p.IDProdotto = d.IDProdotto
                JOIN Ordine o ON o.IDOrdine = d.IDOrdine
                JOIN Cliente c ON c.IDCliente = o.IDCliente
                """;
    }

    private DettaglioOrdine mappaResultSetConEntita(ResultSet rs) throws SQLException {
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
        Timestamp ordineTimestamp = rs.getTimestamp("O_Time_stamp");
        if (ordineTimestamp == null) {
            throw new SQLException("Timestamp mancante per l'ordine " + rs.getInt("O_IDOrdine"));
        }
        Ordine ordine = new Ordine(
                rs.getInt("O_IDOrdine"),
                cliente,
                rs.getBigDecimal("O_PrezzoTot"),
                STATO.valueOf(rs.getString("O_Stato").replace(' ', '_').toUpperCase(Locale.ROOT)),
                ordineTimestamp.toLocalDateTime()
        );
        Prodotto prodotto = new Prodotto(
                rs.getInt("P_IDProdotto"),
                rs.getString("P_Nome"),
                rs.getString("P_Marca"),
                rs.getString("P_Descrizione"),
                rs.getInt("P_Quantita"),
                rs.getBigDecimal("P_Prezzo"),
                new Categoria(rs.getString("P_Tipo"))
        );
        return new DettaglioOrdine(
                rs.getInt("IDDettaglioOrdine"),
                prodotto,
                rs.getInt("Quantita"),
                rs.getBigDecimal("PrezzoUnitario"),
                ordine
        );
    }
}
