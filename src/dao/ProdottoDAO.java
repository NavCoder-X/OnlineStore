package dao;

import model.Categoria;
import model.Prodotto;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ProdottoDAO {
    Connection connection;

    public ProdottoDAO(Connection connection) throws SQLException {
        if(connection == null || connection.isClosed()) {
            throw new IllegalArgumentException("Connection non puo essere null");
        }
        this.connection = connection;
    }

    public Prodotto mappaResultSet(ResultSet rs) throws SQLException {
        int idProdotto = rs.getInt("idProdotto");
        String nome = rs.getString("Nome");
        String marca = rs.getString("Marca");
        String descrizione = rs.getString("Descrizione");
        int quantita = rs.getInt("Quantita");
        BigDecimal prezzo = rs.getBigDecimal("Prezzo");
        String tipo = rs.getString("Tipo");

        Categoria categoria = new Categoria(tipo);
        return new Prodotto(idProdotto, nome, marca, descrizione, quantita, prezzo, categoria);
    }
    public PreparedStatement riempiPreparedStatement(PreparedStatement ps, Prodotto prodotto) throws SQLException {
        ps.setString(1, prodotto.getNome());
        ps.setString(2, prodotto.getMarca());
        ps.setString(3, prodotto.getDescrizione());
        ps.setInt(4, prodotto.getQuantita());
        ps.setBigDecimal(5, prodotto.getPrezzo());
        ps.setString(6, prodotto.getCategoria().getTipo());
        return ps;
    }

    // aggiorna anche il suo id
    public boolean inserici(Prodotto prodotto){
        if(prodotto == null) return false;

        String sql = """
                INSERT INTO Prodotto(Nome,Marca,Descrizione,Quantita,Prezzo,Tipo)
                VALUES (?,?,?,?,?,?)
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)){
            riempiPreparedStatement(ps,prodotto);

            int rowsAffected = ps.executeUpdate();
            if(rowsAffected > 0){
                ResultSet rs = ps.getGeneratedKeys();
                if(rs.next()){
                    prodotto.setIdProdotto(rs.getInt(1));
                }
                return true;
            }
            return false;

        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

    public boolean elimina(Prodotto prodotto){
        if(prodotto == null) return false;

        String sql = """
                DELETE FROM Prodotto WHERE idProdotto = ?
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setInt(1,prodotto.getIdProdotto());
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<Prodotto> listProdotti(){
        String sql = """
                SELECT idProdotto, Nome, Marca, Descrizione, Quantita, Prezzo, Tipo
                FROM Prodotto
                ORDER BY Nome
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ResultSet rs = ps.executeQuery();
            ArrayList<Prodotto> prodotti = new ArrayList<>();
            while(rs.next()){
                Prodotto prodotto = mappaResultSet(rs);
                prodotti.add(prodotto);
            }
            return prodotti;
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }

    public boolean update(Prodotto prodotto){
        if(prodotto == null) return false;

        String sql = """
                UPDATE Prodotto
                SET Nome = ?, Marca = ?, Descrizione = ?, Quantita = ?, Prezzo = ?, Tipo = ?
                WHERE idProdotto = ?
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            riempiPreparedStatement(ps,prodotto);
            ps.setInt(7, prodotto.getIdProdotto());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

    public Prodotto find(int idProdotto){
        String sql = """
                SELECT idProdotto, Nome, Marca, Descrizione, Quantita, Prezzo, Tipo
                FROM Prodotto
                WHERE idProdotto = ?
                """;

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setInt(1,idProdotto);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                return mappaResultSet(rs);
            }else{
                return null;
            }
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }

    public ArrayList<Prodotto> find(String attribute,String tipo){
        // tipo puo essere "Nome", "Marca", "Descrizione", "Quantita", "Prezzo", "Tipo"
        String sql = """
                SELECT idProdotto, Nome, Marca, Descrizione, Quantita, Prezzo, Tipo
                FROM Prodotto
                WHERE %s = ?
                """;
        sql = sql.formatted(tipo);

        ArrayList<Prodotto> prodotti = new ArrayList<>();
        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setString(1,attribute);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                Prodotto prodotto = mappaResultSet(rs);
                prodotti.add(prodotto);
            }
            return prodotti;
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }
}
