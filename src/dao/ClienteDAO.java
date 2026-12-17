package dao;

import model.Cliente;
import security.PasswordHasher;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

public class ClienteDAO {
    private final Connection connection;
    private static final Map<String, String> COLONNE_RICERCA = Map.of(
            "idcliente", "IDCliente",
            "nome", "Nome",
            "cognome", "Cognome",
            "cf", "CF",
            "email", "Email",
            "telefono", "Telefono",
            "password", "`password`",
            "dataregistrazione", "DataRegistrazione"
    );

    public ClienteDAO(Connection connection) throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new IllegalArgumentException("Connessione non valida");
        }
        this.connection = connection;
    }

    public Cliente mappaResultSet(ResultSet rs) throws SQLException {
        int idCliente = rs.getInt("IDCliente");
        String nome = rs.getString("Nome");
        String cognome = rs.getString("Cognome");
        String codiceFiscale = rs.getString("CF");
        String email = rs.getString("Email");
        String telefono = rs.getString("Telefono");
        String passwordHash = rs.getString("password");
        Date dataRegistrazione = rs.getDate("DataRegistrazione");
        LocalDate data = dataRegistrazione == null ? null : dataRegistrazione.toLocalDate();
        return new Cliente(idCliente, nome, cognome, data, codiceFiscale, email, telefono, passwordHash);
    }

    public void riempiPreparedStatement(PreparedStatement ps, Cliente cliente) throws SQLException {
        ps.setString(1, cliente.getNome());
        ps.setString(2, cliente.getCognome());
        ps.setString(3, cliente.getCodiceFiscale());
        ps.setString(4, cliente.getEmail());
        ps.setString(5, cliente.getTelefono());
        ps.setString(6, cliente.getPasswordHash());
    }

    public boolean inserisci(Cliente cliente) throws SQLException {
        if (cliente == null || !PasswordHasher.isEncodedHash(cliente.getPasswordHash())) return false;

        String sql = """
                INSERT INTO Cliente (Nome, Cognome, CF, Email, Telefono, `password`)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            riempiPreparedStatement(ps, cliente);
            if (ps.executeUpdate() == 0) return false;

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) return false;
                cliente.setIdCliente(rs.getInt(1));
                return true;
            }
        }
    }

    public boolean elimina(int idCliente) throws SQLException {
        if (idCliente <= 0) return false;

        String sql = "DELETE FROM Cliente WHERE IDCliente = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            return ps.executeUpdate() > 0;
        }
    }

    public ArrayList<Cliente> listClienti() throws SQLException {
        String sql = "SELECT * FROM Cliente ORDER BY Nome, Cognome";
        return eseguiRicerca(sql, null, null);
    }

    public boolean update(Cliente cliente) throws SQLException {
        if (cliente == null || cliente.getIdCliente() <= 0
                || !PasswordHasher.isEncodedHash(cliente.getPasswordHash())) return false;

        // non modifico data inquanto dato storico
        String sql = """
                UPDATE Cliente
                SET Nome = ?, Cognome = ?, CF = ?, Email = ?, Telefono = ?, `password` = ?
                WHERE IDCliente = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            riempiPreparedStatement(ps, cliente);
            ps.setInt(7, cliente.getIdCliente());
            return ps.executeUpdate() > 0;
        }
    }

    public ArrayList<Cliente> find(String attribute, String tipo) throws SQLException {
        if (attribute == null || tipo == null) {
            throw new IllegalArgumentException("Valore e colonna di ricerca sono obbligatori");
        }
        String colonna = COLONNE_RICERCA.get(tipo.toLowerCase(Locale.ROOT));
        if (colonna == null) {
            throw new IllegalArgumentException("Colonna di ricerca Cliente non valida: " + tipo);
        }
        String sql = "SELECT * FROM Cliente WHERE " + colonna + " = ?";
        return eseguiRicerca(sql, attribute, null);
    }

    public Cliente findById(int idCliente) throws SQLException {
        if (idCliente <= 0) return null;
        ArrayList<Cliente> risultati = eseguiRicerca(
                "SELECT * FROM Cliente WHERE IDCliente = ?", null, idCliente);
        return risultati.isEmpty() ? null : risultati.get(0);
    }

    private ArrayList<Cliente> eseguiRicerca(String sql, String valore, Integer id) throws SQLException {
        ArrayList<Cliente> clienti = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (id != null) ps.setInt(1, id);
            else if (valore != null) ps.setString(1, valore);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clienti.add(mappaResultSet(rs));
                }
            }
        }
        return clienti;
    }
}
