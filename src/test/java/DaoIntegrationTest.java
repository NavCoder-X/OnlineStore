package test;

import dao.CategoriaDAO;
import dao.ClienteDAO;
import dao.DettaglioFornitoreDAO;
import dao.DettaglioOrdineDAO;
import dao.FornitoreDAO;
import dao.OrdineDAO;
import dao.PagamentoDAO;
import dao.ProdottoDAO;
import database.DatabaseAccess;
import model.Categoria;
import model.Cliente;
import model.DettaglioFornitore;
import model.DettaglioOrdine;
import model.Fornitore;
import model.METODO_PAGAMENTO;
import model.Ordine;
import model.Pagamento;
import model.Prodotto;
import model.STATO_PAGAMENTO;
import security.PasswordHasher;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class DaoIntegrationTest {
    public static void main(String[] args) throws Exception {
        String runId = UUID.randomUUID().toString().substring(0, 8);
        Categoria categoria = new Categoria("Categoria test " + runId);
        Cliente cliente = new Cliente(
                "Mario", "Rossi", LocalDate.of(1990, 5, 12),
                creaCodiceFiscale(), "cliente." + runId + "@example.com",
                "3331234567", PasswordHasher.hash("Password-Test-2026".toCharArray())
        );
        Fornitore fornitore = new Fornitore(
                "Fornitore " + runId, creaNumero(11),
                creaNumero(10), "fornitore." + runId + "@example.com", "Milano"
        );
        Prodotto prodotto = new Prodotto(
                "Prodotto " + runId, "Marca test",
                "Descrizione di test", 5, new BigDecimal("129.90"), categoria
        );

        try (DatabaseAccess database = new DatabaseAccess()) {
            Connection connection = database.getConnection();
            connection.setAutoCommit(false);
            try {
                CategoriaDAO categoriaDAO = new CategoriaDAO(connection);
                ClienteDAO clienteDAO = new ClienteDAO(connection);
                DettaglioFornitoreDAO dettaglioFornitoreDAO = new DettaglioFornitoreDAO(connection);
                DettaglioOrdineDAO dettaglioOrdineDAO = new DettaglioOrdineDAO(connection);
                FornitoreDAO fornitoreDAO = new FornitoreDAO(connection);
                OrdineDAO ordineDAO = new OrdineDAO(connection);
                PagamentoDAO pagamentoDAO = new PagamentoDAO(connection);
                ProdottoDAO prodottoDAO = new ProdottoDAO(connection);

                System.out.println("=== Test di tutti i DAO (run " + runId + ") ===");
                testaCategoria(categoriaDAO, categoria);
                testaCliente(clienteDAO, cliente);
                testaFornitore(fornitoreDAO, fornitore);
                testaProdotto(prodottoDAO, prodotto, categoria);

                Ordine ordine = testaOrdine(ordineDAO, cliente);
                DettaglioOrdine dettaglioOrdine =
                        testaDettaglioOrdine(dettaglioOrdineDAO, prodotto, ordine);
                DettaglioFornitore dettaglioFornitore =
                        testaDettaglioFornitore(dettaglioFornitoreDAO, fornitore, prodotto);
                Pagamento pagamento = testaPagamento(pagamentoDAO, ordine);

                eliminaEDavverifica(
                        categoriaDAO, clienteDAO, dettaglioFornitoreDAO, dettaglioOrdineDAO,
                        fornitoreDAO, ordineDAO, pagamentoDAO, prodottoDAO,
                        categoria, cliente, dettaglioFornitore, dettaglioOrdine,
                        fornitore, ordine, pagamento, prodotto
                );
            } finally {
                connection.rollback();
            }
            System.out.println("Tutti i test sono passati (transazione annullata).");
        }
    }

    private static void testaCategoria(CategoriaDAO dao, Categoria categoria) throws SQLException {
        verifica(dao.inserisci(categoria), "Inserimento categoria");
        verifica(dao.exists(categoria), "Ricerca categoria");
        stampaRisultati("Elenco categorie", dao.listCategories());
        System.out.println("Categoria: inserimento, ricerca ed elenco OK");
    }

    private static void testaCliente(ClienteDAO dao, Cliente cliente) throws SQLException {
        verifica(dao.inserisci(cliente), "Inserimento cliente");
        verifica(cliente.getIdCliente() > 0, "ID generato cliente");
        stampaRisultati("Ricerca cliente per email", dao.find(cliente.getEmail(), "Email"));
        stampaRisultati("Elenco clienti", dao.listClienti());
        verifica(dao.find(cliente.getEmail(), "Email").stream()
                .anyMatch(trovato -> trovato.getIdCliente() == cliente.getIdCliente()),
                "Ricerca cliente per email");

        cliente.setNome("Nome aggiornato");
        verifica(dao.update(cliente), "Aggiornamento cliente");
        stampaRisultati("Cliente dopo aggiornamento", dao.find(cliente.getEmail(), "Email"));
        verifica(dao.find(cliente.getEmail(), "Email").stream()
                .anyMatch(trovato -> trovato.getNome().equals(cliente.getNome())),
                "Verifica aggiornamento cliente");
        System.out.println("Cliente: CRUD OK");
    }

    private static void testaFornitore(FornitoreDAO dao, Fornitore fornitore) throws SQLException {
        verifica(dao.inserisci(fornitore), "Inserimento fornitore");
        verifica(fornitore.getIdFornitore() > 0, "ID generato fornitore");
        stampaRisultati("Ricerca fornitore per ID",
                dao.find(String.valueOf(fornitore.getIdFornitore()), "IDFornitore"));
        stampaRisultati("Elenco fornitori", dao.listFornitori());

        fornitore.setRagioneSociale(fornitore.getRagioneSociale() + " aggiornato");
        verifica(dao.update(fornitore), "Aggiornamento fornitore");
        var aggiornati = dao.find(String.valueOf(fornitore.getIdFornitore()), "IDFornitore");
        stampaRisultati("Fornitore dopo aggiornamento", aggiornati);
        verifica(aggiornati.stream()
                .anyMatch(trovato -> trovato.getRagioneSociale().equals(fornitore.getRagioneSociale())),
                "Verifica aggiornamento fornitore");
        System.out.println("Fornitore: CRUD OK");
    }

    private static void testaProdotto(ProdottoDAO dao, Prodotto prodotto, Categoria categoria)
            throws SQLException {
        verifica(dao.inserici(prodotto), "Inserimento prodotto");
        verifica(prodotto.getIdProdotto() > 0, "ID generato prodotto");
        stampaRisultati("Ricerca prodotto per ID",
                dao.find(String.valueOf(prodotto.getIdProdotto()), "IDProdotto"));
        stampaRisultati("Elenco prodotti", dao.listProdotti());

        prodotto.setNome("Prodotto aggiornato");
        prodotto.setQuantita(8);
        verifica(dao.update(prodotto), "Aggiornamento prodotto");
        var aggiornati = dao.find(String.valueOf(prodotto.getIdProdotto()), "IDProdotto");
        stampaRisultati("Prodotto dopo aggiornamento", aggiornati);
        verifica(aggiornati.stream()
                .anyMatch(trovato -> trovato.getNome().equals(prodotto.getNome())
                        && trovato.getQuantita() == prodotto.getQuantita()
                        && trovato.getCategoria().equals(categoria)),
                "Verifica aggiornamento prodotto");
        System.out.println("Prodotto: CRUD OK");
    }

    private static Ordine testaOrdine(OrdineDAO dao, Cliente cliente) throws SQLException {
        Ordine ordine = new Ordine(cliente);
        verifica(dao.inserisci(ordine), "Inserimento ordine");
        verifica(ordine.getIdOrdine() > 0 && ordine.getTimeStamp() != null,
                "ID e timestamp generati per l'ordine");
        stampaRisultati("Ricerca ordine per ID",
                dao.find(String.valueOf(ordine.getIdOrdine()), "IDOrdine"));
        stampaRisultati("Elenco ordini", dao.listOrdini());

        ordine.setSpedito();
        ordine.setPrezzoTot(new BigDecimal("259.80"));
        verifica(dao.update(ordine), "Aggiornamento ordine");
        var aggiornati = dao.find(String.valueOf(ordine.getIdOrdine()), "IDOrdine");
        stampaRisultati("Ordine dopo aggiornamento", aggiornati);
        verifica(aggiornati.stream().anyMatch(trovato ->
                        trovato.getStato() == ordine.getStato()
                                && trovato.getPrezzoTot().compareTo(ordine.getPrezzoTot()) == 0),
                "Verifica aggiornamento ordine");
        System.out.println("Ordine: CRUD OK");
        return ordine;
    }

    private static DettaglioOrdine testaDettaglioOrdine(
            DettaglioOrdineDAO dao, Prodotto prodotto, Ordine ordine) throws SQLException {
        DettaglioOrdine dettaglio =
                new DettaglioOrdine(prodotto, 2, new BigDecimal("129.90"), ordine);
        verifica(dao.inserisci(dettaglio), "Inserimento dettaglio ordine");
        verifica(dettaglio.getIdDettaglioOrdine() > 0, "ID generato dettaglio ordine");
        stampaRisultati("Ricerca dettaglio ordine per ID",
                dao.find(String.valueOf(dettaglio.getIdDettaglioOrdine()), "IDDettaglioOrdine"));
        stampaRisultati("Elenco dettagli ordine", dao.listDettaglioOrdine());

        DettaglioOrdine aggiornato = new DettaglioOrdine(
                dettaglio.getIdDettaglioOrdine(), prodotto, 3, new BigDecimal("130.00"), ordine);
        verifica(dao.update(aggiornato), "Aggiornamento dettaglio ordine");
        var risultati = dao.find(
                String.valueOf(dettaglio.getIdDettaglioOrdine()), "IDDettaglioOrdine");
        stampaRisultati("Dettaglio ordine dopo aggiornamento", risultati);
        verifica(risultati.stream().anyMatch(trovato ->
                        trovato.getQuantita() == 3
                                && trovato.getPrezzoUnitario().compareTo(new BigDecimal("130.00")) == 0),
                "Verifica aggiornamento dettaglio ordine");
        System.out.println("DettaglioOrdine: CRUD OK");
        return dettaglio;
    }

    private static DettaglioFornitore testaDettaglioFornitore(
            DettaglioFornitoreDAO dao, Fornitore fornitore, Prodotto prodotto) throws SQLException {
        DettaglioFornitore dettaglio =
                new DettaglioFornitore(fornitore, new BigDecimal("99.50"), prodotto);
        verifica(dao.inserisci(dettaglio), "Inserimento dettaglio fornitore");
        verifica(dettaglio.getIdDettaglioFornitore() > 0, "ID generato dettaglio fornitore");
        stampaRisultati("Ricerca dettaglio fornitore per ID",
                dao.find(String.valueOf(dettaglio.getIdDettaglioFornitore()), "IDDettaglioFornitore"));
        stampaRisultati("Elenco dettagli fornitore", dao.listDettaglioFornitore());

        dettaglio.setPrezzoFornito(new BigDecimal("100.00"));
        verifica(dao.update(dettaglio), "Aggiornamento dettaglio fornitore");
        var risultati = dao.find(
                String.valueOf(dettaglio.getIdDettaglioFornitore()), "IDDettaglioFornitore");
        stampaRisultati("Dettaglio fornitore dopo aggiornamento", risultati);
        verifica(risultati.stream().anyMatch(trovato ->
                        trovato.getPrezzoFornito().compareTo(new BigDecimal("100.00")) == 0),
                "Verifica aggiornamento dettaglio fornitore");
        System.out.println("DettaglioFornitore: CRUD OK");
        return dettaglio;
    }

    private static Pagamento testaPagamento(PagamentoDAO dao, Ordine ordine) throws SQLException {
        Pagamento pagamento = new Pagamento(
                new BigDecimal("259.80"),
                METODO_PAGAMENTO.CARTA,
                STATO_PAGAMENTO.IN_ATTESA,
                ordine
        );
        verifica(dao.inserisci(pagamento), "Inserimento pagamento");
        verifica(pagamento.getIdPagamento() > 0 && pagamento.getTimeStamp() != null,
                "ID e timestamp generati per il pagamento");
        stampaRisultati("Ricerca pagamento per ID",
                dao.find(String.valueOf(pagamento.getIdPagamento()), "IDPagamento"));
        stampaRisultati("Elenco pagamenti", dao.listPagamenti());

        pagamento.setImporto(new BigDecimal("260.00"));
        verifica(dao.update(pagamento), "Aggiornamento pagamento");
        var aggiornati = dao.find(String.valueOf(pagamento.getIdPagamento()), "IDPagamento");
        stampaRisultati("Pagamento dopo aggiornamento", aggiornati);
        verifica(aggiornati.stream().anyMatch(trovato ->
                        trovato.getImporto().compareTo(new BigDecimal("260.00")) == 0),
                "Verifica aggiornamento pagamento");
        System.out.println("Pagamento: CRUD OK");
        return pagamento;
    }

    private static void eliminaEDavverifica(
            CategoriaDAO categoriaDAO,
            ClienteDAO clienteDAO,
            DettaglioFornitoreDAO dettaglioFornitoreDAO,
            DettaglioOrdineDAO dettaglioOrdineDAO,
            FornitoreDAO fornitoreDAO,
            OrdineDAO ordineDAO,
            PagamentoDAO pagamentoDAO,
            ProdottoDAO prodottoDAO,
            Categoria categoria,
            Cliente cliente,
            DettaglioFornitore dettaglioFornitore,
            DettaglioOrdine dettaglioOrdine,
            Fornitore fornitore,
            Ordine ordine,
            Pagamento pagamento,
            Prodotto prodotto
    ) throws SQLException {
        verifica(pagamentoDAO.elimina(pagamento.getIdPagamento()), "Eliminazione pagamento");
        verifica(dettaglioOrdineDAO.elimina(dettaglioOrdine.getIdDettaglioOrdine()),
                "Eliminazione dettaglio ordine");
        verifica(dettaglioFornitoreDAO.elimina(dettaglioFornitore),
                "Eliminazione dettaglio fornitore");
        verifica(prodottoDAO.elimina(prodotto), "Eliminazione prodotto");
        verifica(ordineDAO.elimina(ordine.getIdOrdine()), "Eliminazione ordine");
        verifica(clienteDAO.elimina(cliente.getIdCliente()), "Eliminazione cliente");
        verifica(fornitoreDAO.elimina(fornitore), "Eliminazione fornitore");
        verifica(categoriaDAO.elimina(categoria), "Eliminazione categoria");

        verifica(pagamentoDAO.find(String.valueOf(pagamento.getIdPagamento()), "IDPagamento").isEmpty(),
                "Il pagamento eliminato non deve essere trovato");
        verifica(dettaglioOrdineDAO.find(
                String.valueOf(dettaglioOrdine.getIdDettaglioOrdine()), "IDDettaglioOrdine").isEmpty(),
                "Il dettaglio ordine eliminato non deve essere trovato");
        verifica(dettaglioFornitoreDAO.find(
                String.valueOf(dettaglioFornitore.getIdDettaglioFornitore()),
                "IDDettaglioFornitore").isEmpty(),
                "Il dettaglio fornitore eliminato non deve essere trovato");
        verifica(ordineDAO.find(String.valueOf(ordine.getIdOrdine()), "IDOrdine").isEmpty(),
                "L'ordine eliminato non deve essere trovato");
        verifica(clienteDAO.find(cliente.getEmail(), "Email").isEmpty(),
                "Il cliente eliminato non deve essere trovato");
        verifica(fornitoreDAO.find(fornitore.getEmail(), "Email").isEmpty(),
                "Il fornitore eliminato non deve essere trovato");
        verifica(prodottoDAO.find(String.valueOf(prodotto.getIdProdotto()), "IDProdotto").isEmpty(),
                "Il prodotto eliminato non deve essere trovato");
        verifica(!categoriaDAO.exists(categoria), "La categoria eliminata non deve esistere");
        System.out.println("Eliminazione e verifiche finali di tutti i DAO: OK");
    }

    private static void stampaRisultati(String titolo, List<?> risultati) {
        System.out.println("\n" + titolo + " (" + (risultati == null ? 0 : risultati.size()) + "):");
        if (risultati == null || risultati.isEmpty()) {
            System.out.println("  Nessun risultato");
            return;
        }
        for (Object risultato : risultati) {
            System.out.println("  " + risultato);
        }
    }

    private static String creaCodiceFiscale() {
        String hex = UUID.randomUUID().toString().replace("-", "");
        StringBuilder lettere = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            lettere.append((char) ('A' + Character.digit(hex.charAt(i), 16)));
        }
        return lettere + "90E12H501X";
    }

    private static String creaNumero(int lunghezza) {
        String hex = UUID.randomUUID().toString().replace("-", "");
        StringBuilder numero = new StringBuilder(lunghezza);
        for (int i = 0; i < lunghezza; i++) {
            numero.append(Character.digit(hex.charAt(i), 16) % 10);
        }
        return numero.toString();
    }

    private static void verifica(boolean condizione, String operazione) {
        if (!condizione) {
            throw new AssertionError("Test fallito: " + operazione);
        }
    }
}
