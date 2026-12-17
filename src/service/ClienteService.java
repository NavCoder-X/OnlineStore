package service;

import dao.ClienteDAO;
import model.Cliente;
import security.PasswordHasher;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;

public class ClienteService {
    private final ClienteDAO clienteDAO;

    public ClienteService(Connection connection) throws SQLException {
        clienteDAO = new ClienteDAO(connection);
    }

    public Cliente registra(String nome, String cognome, String codiceFiscale,
                            String email, String telefono, char[] password) throws SQLException {
        if (password == null) throw new IllegalArgumentException("La password è obbligatoria");
        try {
            if (password.length == 0) {
                throw new IllegalArgumentException("La password è obbligatoria");
            }
            if (esisteCliente(email, codiceFiscale, 0)) return null;
            Cliente cliente = new Cliente(nome, cognome, null, codiceFiscale, email, telefono,
                    PasswordHasher.hash(password));
            if (!clienteDAO.inserisci(cliente)) return null;
            return cliente;
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    public boolean aggiorna(Cliente cliente) throws SQLException {
        if (cliente == null || cliente.getIdCliente() <= 0) return false;
        if (esisteCliente(cliente.getEmail(), cliente.getCodiceFiscale(), cliente.getIdCliente())) {
            return false;
        }
        return clienteDAO.update(cliente);
    }

    public boolean cambiaPassword(int idCliente, char[] nuovaPassword) throws SQLException {
        if (nuovaPassword == null) throw new IllegalArgumentException("La password è obbligatoria");
        try {
            if (idCliente <= 0 || nuovaPassword.length == 0) {
                throw new IllegalArgumentException("Cliente o password non validi");
            }
            Cliente cliente = clienteDAO.findById(idCliente);
            if (cliente == null) return false;
            cliente.setPasswordHash(PasswordHasher.hash(nuovaPassword));
            return clienteDAO.update(cliente);
        } finally {
            Arrays.fill(nuovaPassword, '\0');
        }
    }

    public boolean verificaPassword(String email, char[] password) throws SQLException {
        if (password == null) return false;
        try {
            if (email == null || email.isBlank()) return false;
            ArrayList<Cliente> risultati = clienteDAO.find(email.trim(), "Email");
            return !risultati.isEmpty()
                    && PasswordHasher.verify(password, risultati.get(0).getPasswordHash());
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    public Cliente findById(int idCliente) throws SQLException {
        return clienteDAO.findById(idCliente);
    }

    public ArrayList<Cliente> findByEmail(String email) throws SQLException {
        return clienteDAO.find(email, "Email");
    }

    public ArrayList<Cliente> listClienti() throws SQLException {
        return clienteDAO.listClienti();
    }

    public boolean elimina(int idCliente) throws SQLException {
        return clienteDAO.elimina(idCliente);
    }

    private boolean esisteCliente(String email, String codiceFiscale, int idEscluso)
            throws SQLException {
        if (email != null) {
            for (Cliente trovato : clienteDAO.find(email.trim(), "Email")) {
                if (trovato.getIdCliente() != idEscluso) return true;
            }
        }
        if (codiceFiscale != null) {
            for (Cliente trovato : clienteDAO.find(codiceFiscale.trim(), "CF")) {
                if (trovato.getIdCliente() != idEscluso) return true;
            }
        }
        return false;
    }
}
