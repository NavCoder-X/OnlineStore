package dao;

import model.DettaglioFornitore;
import model.Fornitore;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DettaglioFornitoreDAO {
    Connection connection;

    public  DettaglioFornitoreDAO(Connection connection) throws SQLException {
        if(connection == null || connection.isClosed())
            throw new IllegalArgumentException("Conessione non valida");

        this.connection = connection;
    }

    public DettaglioFornitore mappaResultSet(ResultSet rs) throws SQLException {
        int idDettaglioFornitore = rs.getInt(1);
        BigDecimal prezzoFornito = rs.getBigDecimal(2);

    }
}
