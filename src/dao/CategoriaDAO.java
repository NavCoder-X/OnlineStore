package dao;

import database.DatabaseAccess;
import model.Categoria;

import java.sql.*;
import java.util.ArrayList;

public class CategoriaDAO {
    private final Connection connection;

    public CategoriaDAO(Connection connection) throws SQLException {
        if(connection == null || connection.isClosed()){
            throw new IllegalArgumentException("Connessione non valida");
        }
        this.connection = connection;
    }

    public boolean inserisci(Categoria categoria){
        if(categoria == null) return false;

        String sql = """
                INSERT INTO Categoria (Tipo)
                VALUES (?)
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setString(1,categoria.getTipo());
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<Categoria> listCategories(){
        String sql = """
                SELECT Tipo FROM Categoria
                ORDER BY Tipo""";

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ResultSet rs = ps.executeQuery();
            ArrayList<Categoria> categories = new ArrayList<>();
            while(rs.next()){
                String tipo = rs.getString("Tipo");
                categories.add(new Categoria(tipo));
            }
            return categories;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
                
    }

    public boolean elimina(Categoria categoria){
        String sql = """
                DELETE FROM Categoria WHERE Tipo = ?
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setString(1, categoria.getTipo());
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean exists(Categoria categoria){
        String sql = """
                SELECT 1 FROM Categoria WHERE Tipo = ?
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setString(1, categoria.getTipo());
            ResultSet rs = ps.executeQuery();
            return rs.next(); // se esiste
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
