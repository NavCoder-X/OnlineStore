package dao;

import model.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class CategoriaDAO {
    private final Connection connection;

    public CategoriaDAO(Connection connection) throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new IllegalArgumentException("Connessione non valida");
        }
        this.connection = connection;
    }

    public boolean inserisci(Categoria categoria) throws SQLException {
        if (categoria == null) return false;

        String sql = "INSERT INTO Categoria (Tipo) VALUES (?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, categoria.getTipo());
            return ps.executeUpdate() > 0;
        }
    }

    public ArrayList<Categoria> listCategories() throws SQLException {
        String sql = "SELECT Tipo FROM Categoria ORDER BY Tipo";
        ArrayList<Categoria> categorie = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categorie.add(new Categoria(rs.getString("Tipo")));
            }
        }
        return categorie;
    }

    public boolean elimina(Categoria categoria) throws SQLException {
        if (categoria == null) return false;

        String sql = "DELETE FROM Categoria WHERE Tipo = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, categoria.getTipo());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Categoria categoriaEsistente, Categoria nuovaCategoria) throws SQLException {
        if (categoriaEsistente == null || nuovaCategoria == null) return false;

        String sql = "UPDATE Categoria SET Tipo = ? WHERE Tipo = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, nuovaCategoria.getTipo());
            ps.setString(2, categoriaEsistente.getTipo());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean exists(Categoria categoria) throws SQLException {
        if (categoria == null) return false;

        String sql = "SELECT 1 FROM Categoria WHERE Tipo = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, categoria.getTipo());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
