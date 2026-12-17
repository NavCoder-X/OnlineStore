package test;

import dao.CategoriaDAO;
import dao.ClienteDAO;
import dao.OrdineDAO;
import dao.ProdottoDAO;
import database.DatabaseAccess;
import database.JdbcTransaction;
import model.Categoria;
import model.Cliente;
import model.METODO_PAGAMENTO;
import model.Ordine;
import model.Prodotto;
import model.STATO_PAGAMENTO;
import service.ClienteService;
import service.FornitoreService;
import service.OrdineService;
import service.PagamentoService;
import service.ProdottoService;
import security.PasswordHasher;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public final class BackendSelfTest {
    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    private BackendSelfTest() {
    }

    public static void main(String[] args) throws Exception {
        testPasswordHashing();
        testModelValidation();
        if (!databaseConfigurationPresent()) {
            System.out.println("Test locali superati; test DB saltati: configurare "
                    + "ONLINESTORE_DB_USERNAME e ONLINESTORE_DB_PASSWORD.");
            return;
        }
        testDatabaseServices();
        System.out.println("Test backend completati.");
    }

    private static boolean databaseConfigurationPresent() {
        String username = System.getProperty("onlinestore.db.username",
                System.getenv("ONLINESTORE_DB_USERNAME"));
        String password = System.getProperty("onlinestore.db.password",
                System.getenv("ONLINESTORE_DB_PASSWORD"));
        return username != null && !username.isBlank() && password != null && !password.isBlank();
    }

    private static void testPasswordHashing() {
        char[] password = "password-test-2026".toCharArray();
        String hash = PasswordHasher.hash(password);
        check(PasswordHasher.verify("password-test-2026".toCharArray(), hash),
                "Verifica hash password");
        check(!PasswordHasher.verify("password-errata".toCharArray(), hash),
                "Rifiuto password errata");
        check(!hash.contains("password-test-2026"), "Password non salvata in chiaro");
    }

    private static void testModelValidation() {
        check(!new model.Cheker().validCodiceFiscale("AAAAAA00A00A000AA"),
                "Rifiuto codice fiscale con caratteri extra");
        check(new model.Cheker().validCodiceFiscale("AAAAAA00A00A000A"),
                "Accettazione codice fiscale di 16 caratteri");
        expectIllegalArgument(() -> PasswordHasher.hash("corta".toCharArray()),
                "Password troppo corta");
    }

    private static void testDatabaseServices() throws Exception {
        try (DatabaseAccess database = new DatabaseAccess()) {
            Connection connection = database.getConnection();
            boolean autoCommitPrecedente = connection.getAutoCommit();
            try (JdbcTransaction transaction = new JdbcTransaction(connection)) {
                try (PreparedStatement ps = connection.prepareStatement("SELECT 1")) {
                    try (ResultSet rs = ps.executeQuery()) {
                        check(rs.next(), "Connessione disponibile");
                    }
                }
                transaction.rollback();
            }
            check(connection.getAutoCommit() == autoCommitPrecedente,
                    "Ripristino autoCommit");

            connection.setAutoCommit(false);
            try {
                eseguiScenariDatabase(connection);
            } finally {
                connection.rollback();
                connection.setAutoCommit(autoCommitPrecedente);
            }
        }
    }

    private static void eseguiScenariDatabase(Connection connection) throws Exception {
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        Categoria categoria = new Categoria("Test " + token);
        CategoriaDAO categoriaDAO = new CategoriaDAO(connection);
        check(categoriaDAO.inserisci(categoria), "Inserimento categoria");

        ClienteService clienti = new ClienteService(connection);
        String email = "test." + token + "@example.com";
        char[] password = "Password-Test-2026".toCharArray();
        Cliente cliente = clienti.registra(
                "Test", "Cliente", codiceFiscale(), email, "3331234567", password);
        check(cliente != null && cliente.getIdCliente() > 0, "Registrazione cliente");
        check(clienti.verificaPassword(email, "Password-Test-2026".toCharArray()),
                "Autenticazione cliente");
        check(!clienti.verificaPassword(email, "Password-Errata".toCharArray()),
                "Rifiuto credenziali errate");
        check(clienti.registra(
                "Test", "Duplicato", codiceFiscale(), email, "3331234567",
                "Password-Test-2026".toCharArray()) == null, "Email duplicata");

        ProdottoService prodotti = new ProdottoService(connection);
        Prodotto prodotto = new Prodotto(
                "Prodotto " + token, "Marca", "Test backend", 5,
                new BigDecimal("12.50"), categoria);
        check(prodotti.inserisci(prodotto), "Inserimento prodotto");
        prodotto.setPrezzo(new BigDecimal("15.00"));
        check(prodotti.aggiorna(prodotto), "Aggiornamento prodotto");
        check(prodotti.findById(prodotto.getIdProdotto()).getPrezzo()
                .compareTo(new BigDecimal("15.00")) == 0, "Verifica prodotto aggiornato");

        FornitoreService fornitori = new FornitoreService(connection);
        model.Fornitore fornitore = new model.Fornitore(
                "Fornitore " + token, codicePartitaIva(), "0212345678",
                "fornitore." + token + "@example.com", "Milano");
        check(fornitori.inserisci(fornitore), "Inserimento fornitore");
        check(fornitori.associaProdotto(
                fornitore.getIdFornitore(), prodotto.getIdProdotto(), new BigDecimal("10.00")),
                "Associazione prodotto-fornitore");
        check(fornitori.findProdottiForniti(fornitore.getIdFornitore()).size() == 1,
                "Ricerca prodotti del fornitore");

        OrdineService ordini = new OrdineService(connection);
        check(!ordini.createOrdine(-1, Map.of(prodotto.getIdProdotto(), 1)),
                "Rifiuto cliente inesistente");
        check(!ordini.createOrdine(cliente.getIdCliente(), Map.of(Integer.MAX_VALUE, 1)),
                "Rifiuto prodotto inesistente");
        check(!ordini.createOrdine(cliente.getIdCliente(), Map.of(prodotto.getIdProdotto(), 6)),
                "Rifiuto quantità insufficiente");

        ProdottoDAO prodottoDAO = new ProdottoDAO(connection);
        int quantitaIniziale = prodottoDAO.findById(prodotto.getIdProdotto()).getQuantita();
        check(ordini.createOrdine(cliente.getIdCliente(), Map.of(prodotto.getIdProdotto(), 2)),
                "Creazione ordine");
        Ordine ordine = ordineCliente( new OrdineDAO(connection), cliente.getIdCliente());
        check(ordine.getPrezzoTot().compareTo(new BigDecimal("30.00")) == 0,
                "Calcolo totale ordine");
        check(prodottoDAO.findById(prodotto.getIdProdotto()).getQuantita()
                == quantitaIniziale - 2, "Scarico giacenza");

        PagamentoService pagamenti = new PagamentoService(connection);
        check(!pagamenti.effettuaPagamento(ordine.getIdOrdine(),
                new BigDecimal("29.00"), METODO_PAGAMENTO.CARTA),
                "Rifiuto importo errato");
        check(pagamenti.findPagamentiByOrdine(ordine.getIdOrdine()).stream()
                .anyMatch(p -> p.getStato() == STATO_PAGAMENTO.RIFIUTATO),
                "Registrazione pagamento rifiutato");
        check(pagamenti.effettuaPagamento(ordine.getIdOrdine(), METODO_PAGAMENTO.CARTA),
                "Pagamento completato");
        check(!pagamenti.effettuaPagamento(ordine.getIdOrdine(), METODO_PAGAMENTO.CARTA),
                "Rifiuto pagamento duplicato");
        ArrayList<model.Pagamento> tentativi =
                pagamenti.findPagamentiByOrdine(ordine.getIdOrdine());
        check(tentativi.stream().filter(p -> p.getStato() == STATO_PAGAMENTO.COMPLETATO).count() == 1,
                "Un solo pagamento completato");
        check(tentativi.stream().filter(p -> p.getStato() == STATO_PAGAMENTO.RIFIUTATO).count() == 2,
                "Tentativi rifiutati conservati");

        check(ordini.createOrdine(cliente.getIdCliente(), Map.of(prodotto.getIdProdotto(), 1)),
                "Creazione ordine da annullare");
        Ordine ordineDaAnnullare = ordineCliente(
                new OrdineDAO(connection), cliente.getIdCliente(), ordine.getIdOrdine());
        int quantitaDopoOrdine = prodottoDAO.findById(prodotto.getIdProdotto()).getQuantita();
        check(ordini.annullaOrdine(ordineDaAnnullare.getIdOrdine()), "Annullamento ordine");
        check(prodottoDAO.findById(prodotto.getIdProdotto()).getQuantita()
                == quantitaDopoOrdine + 1, "Ripristino giacenza all'annullamento");
        check(!ordini.annullaOrdine(ordine.getIdOrdine()),
                "Ordine pagato non annullabile senza rimborso");

        testaRollback(connection, prodottoDAO, prodotto.getIdProdotto());
    }

    private static void testaRollback(Connection connection, ProdottoDAO prodottoDAO, int idProdotto)
            throws SQLException {
        int quantitaOriginale = prodottoDAO.findById(idProdotto).getQuantita();
        try (JdbcTransaction transaction = new JdbcTransaction(connection)) {
            Prodotto prodotto = prodottoDAO.findById(idProdotto);
            prodotto.setQuantita(quantitaOriginale + 1);
            check(prodottoDAO.update(prodotto), "Modifica preliminare per test rollback");

            try (PreparedStatement ps = connection.prepareStatement(
                    "UPDATE Prodotto SET Quantita = -1 WHERE IDProdotto = ?")) {
                ps.setInt(1, idProdotto);
                ps.executeUpdate();
                throw new AssertionError("Il vincolo Quantita >= 0 non ha rifiutato il dato");
            } catch (SQLException expected) {
                // Il close della transazione deve annullare anche la modifica precedente.
            }
            transaction.rollback();
        }
        check(prodottoDAO.findById(idProdotto).getQuantita() == quantitaOriginale,
                "Rollback modifica parziale");
    }

    private static Ordine ordineCliente(OrdineDAO dao, int idCliente) throws SQLException {
        return ordineCliente(dao, idCliente, 0);
    }

    private static Ordine ordineCliente(OrdineDAO dao, int idCliente, int idEscluso)
            throws SQLException {
        return dao.find(String.valueOf(idCliente), "IDCliente").stream()
                .filter(ordine -> ordine.getIdOrdine() != idEscluso)
                .max((a, b) -> Integer.compare(a.getIdOrdine(), b.getIdOrdine()))
                .orElseThrow(() -> new AssertionError("Ordine non trovato"));
    }

    private static String codiceFiscale() {
        int value = SEQUENCE.incrementAndGet();
        return "AAAAAA" + String.format("%02d", value % 100)
                + "A00A" + String.format("%03d", value % 1000) + "A";
    }

    private static String codicePartitaIva() {
        return String.format("%011d",
                Integer.toUnsignedLong(UUID.randomUUID().hashCode()) % 100_000_000_000L);
    }

    private static void check(boolean condizione, String nome) {
        if (!condizione) throw new AssertionError("Test fallito: " + nome);
    }

    private static void expectIllegalArgument(Runnable azione, String nome) {
        try {
            azione.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Test fallito: " + nome);
    }
}
