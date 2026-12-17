package database;

import java.sql.Connection;
import java.sql.Savepoint;
import java.sql.SQLException;

public final class JdbcTransaction implements AutoCloseable {
    private final Connection connection;
    private final boolean ownsTransaction;
    private final Savepoint savepoint;
    private boolean completed;

    public JdbcTransaction(Connection connection) throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new IllegalArgumentException("Connessione non valida");
        }
        this.connection = connection;
        this.ownsTransaction = connection.getAutoCommit();
        if (ownsTransaction) {
            connection.setAutoCommit(false);
            savepoint = null;
        } else {
            savepoint = connection.setSavepoint();
        }
    }

    public void commit() throws SQLException {
        if (completed) throw new IllegalStateException("Transazione già conclusa");
        if (ownsTransaction) connection.commit();
        else connection.releaseSavepoint(savepoint);
        completed = true;
    }

    public void rollback() throws SQLException {
        if (completed) return;
        if (ownsTransaction) {
            connection.rollback();
        } else {
            connection.rollback(savepoint);
        }
        completed = true;
        if (!ownsTransaction) connection.releaseSavepoint(savepoint);
    }

    @Override
    public void close() throws SQLException {
        SQLException failure = null;
        if (!completed) {
            try {
                rollback();
            } catch (SQLException e) {
                failure = e;
            }
        }
        if (ownsTransaction && completed) {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                if (failure == null) failure = e;
                else failure.addSuppressed(e);
            }
        }
        if (failure != null) throw failure;
    }
}
