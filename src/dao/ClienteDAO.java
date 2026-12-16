package dao;

import com.sun.management.UnixOperatingSystemMXBean;
import model.Cliente;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class ClienteDAO {
    private Connection connection;

    public ClienteDAO(Connection connection){
        if(connection == null)
            throw new IllegalArgumentException("Conessione non valida");

        this.connection = connection;
    }

    public Cliente mappaResultSet(ResultSet rs) throws SQLException {
        int idCliente = rs.getInt(1);
        String nome = rs.getString(2);
        String cognome = rs.getString(3);
        String codiceFiscale = rs.getString(4);
        String email = rs.getString(5);
        String telefono = rs.getString(6);
        String passwordHash = rs.getString(7);
        Date dataRegistrazione = rs.getDate(8);
        LocalDate data = dataRegistrazione.toLocalDate();
        return new Cliente(idCliente,nome,cognome,data,codiceFiscale,email,telefono,passwordHash);
    }

    public void riempiPreaparedStatement(PreparedStatement ps, Cliente cliente) throws SQLException {
        ps.setString(1, cliente.getNome());
        ps.setString(2, cliente.getCognome());
        ps.setString(3, cliente.getCodiceFiscale());
        ps.setString(4, cliente.getEmail());
        ps.setString(5, cliente.getTelefono());
        ps.setString(6, cliente.getPasswordHash());
    }

    public boolean inserisci(Cliente cliente) throws SQLException {
        if(cliente == null) return false;

        String sql = """
                INSERT INTO Cliente(Nome,Cognome,CF,Email,Telefono,password)
                VALUES (?,?,?,?,?,?)
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql,PreparedStatement.RETURN_GENERATED_KEYS)){
            riempiPreaparedStatement(ps,cliente);
            int rowsAffected = ps.executeUpdate();
            if(rowsAffected > 0){
                try(ResultSet rs = ps.getGeneratedKeys()){
                    if(rs.next()){
                        cliente.setIdCliente(rs.getInt(1));
                        return true;
                    }
                }
            }
            return false;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

    public boolean elimina(Cliente cliente){
        if(cliente == null) return false;

        String sql = """
        DELETE FROM Cliente WHERE IDCliente = ?
        """;

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setInt(1,cliente.getIdCliente());
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<Cliente> listClienti(){
        String sql = """
                SELECT * FROM Cliente ORDER BY Nome
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ResultSet rs = ps.executeQuery();
            ArrayList<Cliente> clienti = new ArrayList<>();

            while(rs.next()){
                Cliente cliente = mappaResultSet(rs);
                clienti.add(cliente);
            }
            return clienti;
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }

    public boolean update(Cliente cliente) throws SQLException {
        if(cliente == null || connection.isClosed()) return false;

        String sql = """
                UPDATE Cliente
                SET Nome = ? , Cognome = ? , CF = ? , Email = ? , Telefono = ? , password = ?, DataRegistrazione = ?
                WHERE IDCliente = ?
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            riempiPreaparedStatement(ps,cliente);
            ps.setDate(7,Date.valueOf(cliente.getDataRegistrazione()));
            ps.setInt(8,cliente.getIdCliente());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<Cliente> find(String attribute,String tipo){
        String sql = """
                SELECT * FROM Cliente
                WHERE %s = ?
                """;

        sql = sql.formatted(tipo);

        ArrayList<Cliente> clienti = new ArrayList<>();
        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setString(1,attribute);
            ResultSet rs = ps.executeQuery();

            while (rs.next()){
                Cliente cliente = mappaResultSet(rs);
                clienti.add(cliente);
            }

            return clienti;
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }
}
