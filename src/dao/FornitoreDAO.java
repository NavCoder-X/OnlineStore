package dao;

import model.Fornitore;

import java.nio.file.FileAlreadyExistsException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class FornitoreDAO {
    Connection connection;

    public FornitoreDAO(Connection connection) throws SQLException {
        if(connection == null || connection.isClosed()){
            throw new IllegalArgumentException("Connessione non valida");
        }

        this.connection = connection;
    }

    public Fornitore mappaResultSet(ResultSet rs) throws SQLException {
        int idFornitore = rs.getInt(1);
        String ragioneSociale = rs.getString(2);
        String IVA = rs.getString(3);
        String telefono = rs.getString(4);
        String email = rs.getString(5);
        String indirizzo = rs.getString(6);
        return new Fornitore(idFornitore,ragioneSociale,IVA,telefono,email,indirizzo);
    }

    public PreparedStatement riempiPreparedStatement( PreparedStatement ps,Fornitore fornitore) throws SQLException {
        ps.setString(1, fornitore.getRagioneSociale());
        ps.setString(2, fornitore.getIVA());
        ps.setString(3, fornitore.getTelefono());
        ps.setString(4, fornitore.getEmail());
        ps.setString(5, fornitore.getIndirizzo());
        return ps;
    }

    public boolean inserisci(Fornitore fornitore){
        if(fornitore == null) return false;

        String sql = """
                INSERT INTO Fornitore(RagioneSociale,IVA,Telefono,Email,Indirizzo)
                VALUES (?,?,?,?,?)
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            riempiPreparedStatement(ps,fornitore);
            int rowsAffected = ps.executeUpdate();
            if(rowsAffected > 0){
                try(ResultSet rs = ps.getGeneratedKeys()){
                    if(rs.next()){
                        fornitore.setIdFornitore(rs.getInt(1));
                        return true;
                    }
                }
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean elimina(Fornitore fornitore){
        if(fornitore == null) return false;

        String sql = """
                DELETE FROM Fornitore WHERE IDFornitore = ?
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setInt(1,fornitore.getIdFornitore());
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<Fornitore> listFornitori(){
        String sql = """
                SELECT * FROM Fornitore
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ResultSet rs = ps.executeQuery();
            ArrayList<Fornitore> fornitori = new ArrayList<>();

            while(rs.next()){
                Fornitore fornitore = mappaResultSet(rs);
                fornitori.add(fornitore);
            }

            return fornitori;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean update(Fornitore fornitore){
        if(fornitore == null) return false;

        String sql = """
                UPDATE Fornitore 
                SET RagioneSociale = ? , IVA = ? , Telefono = ? , Email = ? , Indirizzo = ?
                WHERE IDFornitore = ?
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            riempiPreparedStatement(ps,fornitore);
            ps.setInt(6,fornitore.getIdFornitore());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<Fornitore> find(String attribute,String tipo){
        String sql = """
                SELECT * FROM Fornitore
                WHERE %s = ?
                """;

        sql = sql.formatted(tipo);

        ArrayList<Fornitore> fornitori = new ArrayList<>();
        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setString(1,attribute);
            ResultSet rs = ps.executeQuery();

            while (rs.next()){
                Fornitore fornitore = mappaResultSet(rs);
                fornitori.add(fornitore);
            }

            return fornitori;
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }


}
