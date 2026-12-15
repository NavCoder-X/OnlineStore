package database;

import java.sql.*;

public class DatabaseAccess implements AutoCloseable {
    private String username = "StoreServer";
    private String password = "Password123";
    private String url = "jdbc:mysql://localhost:3306/store";
    private Connection connection;

    public DatabaseAccess(){
    }

    public void close() throws SQLException {
        if(connection != null && !connection.isClosed()){
            connection.close();
        }
    }

    private String rowFormat(int n){
        String f = "";
        int span = 20;
        for (int i = 0;i < n;i++){
            f+="%-"+span+"s";
        }
        return f;
    }

    public void query(String tabel,String[] attributes,Types[] tipi) throws SQLException {
        if(tabel == null){
            throw new IllegalArgumentException("Nome tabella non valido");
        }

        if(attributes == null || tipi == null || attributes.length != tipi.length){
            throw new IllegalArgumentException("Dimensione dei attributi diversa da quelle dei tipi");
        }

        connection = getConnection(); // stabilisco conessione

        // creo la query
        String q = "SELECT ";
        int i;
        for (i = 0; i <attributes.length-1; i++) {
            q += attributes[i] + ", ";
        }
        q += attributes[i] + " FROM " + tabel;
        Statement s = connection.createStatement();
        ResultSet rs = s.executeQuery(q);

        // stampo il header
        String format = rowFormat(attributes.length);
        System.out.println(format.formatted(attributes));

        while (rs.next()){
            String[] row = new String[attributes.length]; // dentro deve avere i valori della riga ma in string
            for (int j = 0; j < attributes.length; j++) {
                row[j] = attributeToText(rs,attributes[j],tipi[j]);
            }
            System.out.println(format.formatted(row));
        }
    }

    private String attributeToText(ResultSet rs, String attribute, Types tipo) throws SQLException {
        switch (tipo){
            case CHAR, VARCHAR, LONGVARCHAR, NCHAR, NVARCHAR, LONGNVCHAR -> {
                return rs.getString(attribute);
            }
            case TINYINT, SMALLINT, INTEGER -> {
                return String.valueOf(rs.getInt(attribute));
            }
            case BIGINT -> {
                return String.valueOf(rs.getLong(attribute));
            }
            case DECIMAL, NUMERIC -> {
                return String.valueOf(rs.getBigDecimal(attribute));
            }
            case FLOAT, REAL -> {
                return String.valueOf(rs.getFloat(attribute));
            }
            case DOUBLE -> {
                return String.valueOf(rs.getDouble(attribute));
            }
            case BOOLEAN, BIT -> {
                return String.valueOf(rs.getBoolean(attribute));
            }
            case DATE -> {
                return String.valueOf(rs.getDate(attribute));
            }
            case TIME -> {
                return String.valueOf(rs.getTime(attribute));
            }
            case TIMESTAMP -> {
                return String.valueOf(rs.getTimestamp(attribute));
            }
        }
        return "";
    }

    public Connection getConnection() throws SQLException {
        if(connection != null && !connection.isClosed() && connection.isValid(2))
            return connection;

        connection = DriverManager.getConnection(url,username,password);
        return connection;
    }

    public boolean testConnection(){
        try(Connection test = DriverManager.getConnection(url,username,password)){
            return test.isValid(2);
        }catch (Exception e){
            return false;
        }

    }

    public static void main(String[] args) {
        try(DatabaseAccess da = new DatabaseAccess()){

            String table = "Prodotto";
            String[] attributes = {"Nome", "Prezzo", "Tipo"};
            Types[] tipi = {Types.VARCHAR, Types.DECIMAL,Types.VARCHAR};
            da.query(table,attributes,tipi);

        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}
