package dao;

import model.Fornitore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

public class FornitoreDAO {
    private final Connection connection;
    private static final Map<String, String> COLONNE_RICERCA = Map.of(
            "idfornitore", "IDFornitore",
            "ragionesociale", "RagioneSociale",
            "iva", "IVA",
            "telefono", "Telefono",
            "email", "Email",
            "indirizzo", "Indirizzo"
    );

    public FornitoreDAO(Connection connection) throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new IllegalArgumentException("Connessione non valida");
        }
        this.connection = connection;
    }

    public Fornitore mappaResultSet(ResultSet rs) throws SQLException {
        return new Fornitore(
                rs.getInt("IDFornitore"),
                rs.getString("RagioneSociale"),
                rs.getString("IVA"),
                rs.getString("Telefono"),
                rs.getString("Email"),
                rs.getString("Indirizzo")
        );
    }

    public void riempiPreparedStatement(PreparedStatement ps, Fornitore fornitore) throws SQLException {
        ps.setString(1, fornitore.getRagioneSociale());
        ps.setString(2, fornitore.getIVA());
        ps.setString(3, fornitore.getTelefono());
        ps.setString(4, fornitore.getEmail());
        ps.setString(5, fornitore.getIndirizzo());
    }

    public boolean inserisci(Fornitore fornitore) throws SQLException {
        if (fornitore == null) return false;

        String sql = """
                INSERT INTO Fornitore (RagioneSociale, IVA, Telefono, Email, Indirizzo)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            riempiPreparedStatement(ps, fornitore);
            if (ps.executeUpdate() == 0) return false;

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) return false;
                fornitore.setIdFornitore(rs.getInt(1));
                return true;
            }
        }
    }

    public boolean elimina(Fornitore fornitore) throws SQLException {
        if (fornitore == null) return false;
        return elimina(fornitore.getIdFornitore());
    }

    public boolean elimina(int idFornitore) throws SQLException {
        if (idFornitore <= 0) return false;

        String sql = "DELETE FROM Fornitore WHERE IDFornitore = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idFornitore);
            return ps.executeUpdate() > 0;
        }
    }

    public ArrayList<Fornitore> listFornitori() throws SQLException {
        return eseguiRicerca("SELECT * FROM Fornitore ORDER BY RagioneSociale", null, null);
    }

    public boolean update(Fornitore fornitore) throws SQLException {
        if (fornitore == null || fornitore.getIdFornitore() <= 0) return false;

        String sql = """
                UPDATE Fornitore
                SET RagioneSociale = ?, IVA = ?, Telefono = ?, Email = ?, Indirizzo = ?
                WHERE IDFornitore = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            riempiPreparedStatement(ps, fornitore);
            ps.setInt(6, fornitore.getIdFornitore());
            return ps.executeUpdate() > 0;
        }
    }

    public ArrayList<Fornitore> find(String attribute, String tipo) throws SQLException {
        if (attribute == null || tipo == null) {
            throw new IllegalArgumentException("Valore e colonna di ricerca sono obbligatori");
        }
        String colonna = COLONNE_RICERCA.get(tipo.toLowerCase(Locale.ROOT));
        if (colonna == null) {
            throw new IllegalArgumentException("Colonna di ricerca Fornitore non valida: " + tipo);
        }
        return eseguiRicerca("SELECT * FROM Fornitore WHERE " + colonna + " = ?", attribute, null);
    }

    public Fornitore findById(int idFornitore) throws SQLException {
        if (idFornitore <= 0) return null;
        ArrayList<Fornitore> risultati = eseguiRicerca(
                "SELECT * FROM Fornitore WHERE IDFornitore = ?", null, idFornitore);
        return risultati.isEmpty() ? null : risultati.get(0);
    }

    private ArrayList<Fornitore> eseguiRicerca(String sql, String valore, Integer id) throws SQLException {
        ArrayList<Fornitore> fornitori = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (id != null) ps.setInt(1, id);
            else if (valore != null) ps.setString(1, valore);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    fornitori.add(mappaResultSet(rs));
                }
            }
        }
        return fornitori;
    }
}
