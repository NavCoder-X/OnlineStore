package ui;

import database.DatabaseAccess;
import model.Categoria;
import model.Cliente;
import model.Fornitore;
import model.METODO_PAGAMENTO;
import model.Ordine;
import model.Pagamento;
import model.Prodotto;
import service.ClienteService;
import service.FornitoreService;
import service.OrdineService;
import service.PagamentoService;
import service.ProdottoService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public final class OnlineStoreApp extends JFrame {
    private static final long serialVersionUID = 1L;
    private final DatabaseAccess database;
    private final Connection connection;
    private final ClienteService clienti;
    private final ProdottoService prodotti;
    private final OrdineService ordini;
    private final PagamentoService pagamenti;
    private final FornitoreService fornitori;
    private final JLabel status = new JLabel("Pronto");
    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "onlinestore-database");
        thread.setDaemon(true);
        return thread;
    });

    private final DefaultTableModel prodottiModel = tableModel(
            "ID", "Nome", "Marca", "Descrizione", "Quantità", "Prezzo", "Categoria");
    private final JTable prodottiTable = new JTable(prodottiModel);
    private final DefaultTableModel clientiModel = tableModel(
            "ID", "Nome", "Cognome", "Codice fiscale", "Email", "Telefono");
    private final JTable clientiTable = new JTable(clientiModel);
    private final DefaultTableModel ordiniModel = tableModel(
            "ID", "Cliente", "Data", "Stato", "Totale");
    private final JTable ordiniTable = new JTable(ordiniModel);
    private final DefaultTableModel carrelloModel = tableModel(
            "ID prodotto", "Nome", "Prezzo", "Quantità");
    private final JTable carrelloTable = new JTable(carrelloModel);
    private final DefaultTableModel pagamentiModel = tableModel(
            "ID", "Ordine", "Data", "Importo", "Metodo", "Stato");
    private final JTable pagamentiTable = new JTable(pagamentiModel);
    private final DefaultTableModel fornitoriModel = tableModel(
            "ID", "Ragione sociale", "Partita IVA", "Email", "Telefono", "Indirizzo");
    private final JTable fornitoriTable = new JTable(fornitoriModel);
    private final DefaultTableModel associazioniModel = tableModel(
            "ID", "Fornitore", "Prodotto", "Prezzo fornitura");
    private final JTable associazioniTable = new JTable(associazioniModel);

    private final JComboBox<Categoria> categoriaBox = new JComboBox<>();
    private final JComboBox<ClienteOption> clienteOrdineBox = new JComboBox<>();
    private final JComboBox<OrdineOption> ordinePagamentoBox = new JComboBox<>();
    private final JComboBox<FornitoreOption> fornitoreBox = new JComboBox<>();
    private final JComboBox<ProdottoOption> prodottoFornitoreBox = new JComboBox<>();
    private final JComboBox<METODO_PAGAMENTO> metodoPagamentoBox =
            new JComboBox<>(METODO_PAGAMENTO.values());

    private final JTextField prodottoNome = new JTextField(16);
    private final JTextField prodottoMarca = new JTextField(12);
    private final JTextField prodottoDescrizione = new JTextField(16);
    private final JSpinner prodottoQuantita = new JSpinner(new SpinnerNumberModel(1, 0, 1_000_000, 1));
    private final JTextField prodottoPrezzo = new JTextField(8);
    private int prodottoSelezionato;

    private final JTextField clienteNome = new JTextField(12);
    private final JTextField clienteCognome = new JTextField(12);
    private final JTextField clienteCF = new JTextField(16);
    private final JTextField clienteEmail = new JTextField(18);
    private final JTextField clienteTelefono = new JTextField(12);
    private final JPasswordField clientePassword = new JPasswordField(14);

    private final JSpinner quantitaCarrello = new JSpinner(new SpinnerNumberModel(1, 1, 1_000_000, 1));
    private final JTextField prezzoFornito = new JTextField(8);
    private final JTextField fornitoreNome = new JTextField(14);
    private final JTextField fornitoreIVA = new JTextField(12);
    private final JTextField fornitoreTelefono = new JTextField(12);
    private final JTextField fornitoreEmail = new JTextField(18);
    private final JTextField fornitoreIndirizzo = new JTextField(16);

    private OnlineStoreApp(DatabaseAccess database, Connection connection) throws Exception {
        super("OnlineStore - Gestione negozio");
        this.database = database;
        this.connection = connection;
        clienti = new ClienteService(connection);
        prodotti = new ProdottoService(connection);
        ordini = new OrdineService(connection);
        pagamenti = new PagamentoService(connection);
        fornitori = new FornitoreService(connection);

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(980, 660));
        setSize(1180, 760);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Prodotti", creaTabProdotti());
        tabs.addTab("Clienti", creaTabClienti());
        tabs.addTab("Ordini", creaTabOrdini());
        tabs.addTab("Pagamenti", creaTabPagamenti());
        tabs.addTab("Fornitori", creaTabFornitori());
        add(tabs, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        footer.add(status, BorderLayout.CENTER);
        footer.add(new JLabel("OnlineStore"), BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        refreshAll();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent event) {
                closeDatabase();
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseAccess database = new DatabaseAccess();
                Connection connection = database.getConnection();
                new OnlineStoreApp(database, connection).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Impossibile avviare OnlineStore.\nControlla MySQL e la configurazione "
                                + "ONLINESTORE_DB_URL, ONLINESTORE_DB_USERNAME e "
                                + "ONLINESTORE_DB_PASSWORD.\n\n" + e.getMessage(),
                        "Errore di connessione",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    private JPanel creaTabProdotti() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        prodottiTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        prodottiTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) caricaProdottoSelezionato();
        });
        panel.add(new JScrollPane(prodottiTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Scheda prodotto"));
        addField(form, 0, "Nome", prodottoNome);
        addField(form, 1, "Marca", prodottoMarca);
        addField(form, 2, "Descrizione", prodottoDescrizione);
        addField(form, 3, "Quantità", prodottoQuantita);
        addField(form, 4, "Prezzo", prodottoPrezzo);
        addField(form, 5, "Categoria", categoriaBox);

        JTextField nuovaCategoria = new JTextField(12);
        JButton creaCategoria = new JButton("Aggiungi categoria");
        creaCategoria.addActionListener(event -> runTask("Creazione categoria",
                () -> prodotti.creaCategoria(new Categoria(nuovaCategoria.getText())),
                created -> {
                    if (!created) throw new IllegalStateException("Categoria non aggiunta");
                    nuovaCategoria.setText("");
                    refreshAll();
                }));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton save = new JButton("Salva prodotto");
        JButton clear = new JButton("Nuovo");
        JButton refresh = new JButton("Aggiorna elenco");
        save.addActionListener(event -> salvaProdotto());
        clear.addActionListener(event -> resetProdotto());
        refresh.addActionListener(event -> refreshProdotti());
        actions.add(save);
        actions.add(clear);
        actions.add(refresh);
        actions.add(nuovaCategoria);
        actions.add(creaCategoria);

        panel.add(form, BorderLayout.NORTH);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel creaTabClienti() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JScrollPane(clientiTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Registra cliente"));
        addField(form, 0, "Nome", clienteNome);
        addField(form, 1, "Cognome", clienteCognome);
        addField(form, 2, "Codice fiscale", clienteCF);
        addField(form, 3, "Email", clienteEmail);
        addField(form, 4, "Telefono", clienteTelefono);
        addField(form, 5, "Password", clientePassword);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton registra = new JButton("Registra cliente");
        JButton refresh = new JButton("Aggiorna elenco");
        registra.addActionListener(event -> registraCliente());
        refresh.addActionListener(event -> refreshClienti());
        actions.add(registra);
        actions.add(refresh);
        panel.add(form, BorderLayout.NORTH);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel creaTabOrdini() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        ordiniTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        JPanel creaOrdine = new JPanel(new BorderLayout(8, 8));
        creaOrdine.setBorder(BorderFactory.createTitledBorder("Nuovo ordine"));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Cliente"));
        controls.add(clienteOrdineBox);
        controls.add(new JLabel("Prodotto selezionato"));
        controls.add(quantitaCarrello);
        JButton aggiungi = new JButton("Aggiungi al carrello");
        JButton rimuovi = new JButton("Rimuovi articolo");
        JButton crea = new JButton("Conferma ordine");
        aggiungi.addActionListener(event -> aggiungiAlCarrello());
        rimuovi.addActionListener(event -> {
            int row = carrelloTable.getSelectedRow();
            if (row >= 0) carrelloModel.removeRow(carrelloTable.convertRowIndexToModel(row));
        });
        crea.addActionListener(event -> creaOrdine());
        controls.add(aggiungi);
        controls.add(rimuovi);
        controls.add(crea);

        carrelloTable.setFillsViewportHeight(true);
        creaOrdine.add(controls, BorderLayout.NORTH);
        creaOrdine.add(new JScrollPane(carrelloTable), BorderLayout.CENTER);

        JButton annulla = new JButton("Annulla ordine selezionato");
        JButton refresh = new JButton("Aggiorna ordini");
        annulla.addActionListener(event -> annullaOrdineSelezionato());
        refresh.addActionListener(event -> refreshOrdini());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(annulla);
        actions.add(refresh);

        JPanel lower = new JPanel(new BorderLayout(8, 8));
        lower.add(creaOrdine, BorderLayout.CENTER);
        lower.add(actions, BorderLayout.SOUTH);
        panel.add(new JScrollPane(ordiniTable), BorderLayout.CENTER);
        panel.add(lower, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel creaTabPagamenti() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(new JLabel("Ordine"));
        actions.add(ordinePagamentoBox);
        actions.add(new JLabel("Metodo"));
        actions.add(metodoPagamentoBox);
        JButton paga = new JButton("Registra tentativo sull'ordine selezionato");
        JButton refresh = new JButton("Aggiorna pagamenti");
        paga.addActionListener(event -> pagaOrdineSelezionato());
        refresh.addActionListener(event -> refreshPagamenti());
        actions.add(paga);
        actions.add(refresh);

        panel.add(actions, BorderLayout.NORTH);
        panel.add(new JScrollPane(pagamentiTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel creaTabFornitori() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Nuovo fornitore"));
        addField(form, 0, "Ragione sociale", fornitoreNome);
        addField(form, 1, "Partita IVA", fornitoreIVA);
        addField(form, 2, "Telefono", fornitoreTelefono);
        addField(form, 3, "Email", fornitoreEmail);
        addField(form, 4, "Indirizzo", fornitoreIndirizzo);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton aggiungi = new JButton("Registra fornitore");
        JButton refresh = new JButton("Aggiorna elenco");
        aggiungi.addActionListener(event -> registraFornitore());
        refresh.addActionListener(event -> refreshFornitori());
        actions.add(aggiungi);
        actions.add(refresh);
        form.add(actions, constraints(0, 5, 2));

        JPanel associazione = new JPanel(new FlowLayout(FlowLayout.LEFT));
        associazione.setBorder(BorderFactory.createTitledBorder("Associa prodotto al fornitore"));
        associazione.add(fornitoreBox);
        associazione.add(prodottoFornitoreBox);
        associazione.add(new JLabel("Prezzo fornitura"));
        associazione.add(prezzoFornito);
        JButton collega = new JButton("Associa");
        JButton refreshAssociazioni = new JButton("Aggiorna associazioni");
        collega.addActionListener(event -> associaProdotto());
        refreshAssociazioni.addActionListener(event -> refreshAssociazioni());
        associazione.add(collega);
        associazione.add(refreshAssociazioni);

        JPanel upper = new JPanel(new BorderLayout(8, 8));
        upper.add(form, BorderLayout.CENTER);
        upper.add(associazione, BorderLayout.SOUTH);
        JPanel tables = new JPanel(new java.awt.GridLayout(2, 1, 8, 8));
        tables.add(new JScrollPane(fornitoriTable));
        tables.add(new JScrollPane(associazioniTable));
        panel.add(upper, BorderLayout.NORTH);
        panel.add(tables, BorderLayout.CENTER);
        return panel;
    }

    private void salvaProdotto() {
        Categoria categoria = (Categoria) categoriaBox.getSelectedItem();
        if (categoria == null) {
            mostraErrore("Crea o seleziona prima una categoria.");
            return;
        }
        String nome = prodottoNome.getText().trim();
        String marca = prodottoMarca.getText().trim();
        String descrizione = prodottoDescrizione.getText().trim();
        int quantita = (Integer) prodottoQuantita.getValue();
        BigDecimal prezzo;
        try {
            prezzo = parseImporto(prodottoPrezzo.getText());
        } catch (RuntimeException e) {
            mostraErrore(e.getMessage());
            return;
        }
        int idEsistente = prodottoSelezionato;
        runTask("Salvataggio prodotto", () -> {
            Prodotto prodotto = new Prodotto(nome, marca, descrizione, quantita, prezzo, categoria);
            if (idEsistente > 0) {
                prodotto.setIdProdotto(idEsistente);
                return prodotti.aggiorna(prodotto);
            }
            return prodotti.inserisci(prodotto);
        }, saved -> {
            if (!saved) throw new IllegalStateException(
                    "Prodotto non salvato: verifica categoria, dati e ID selezionato.");
            resetProdotto();
            refreshAll();
        });
    }

    private void caricaProdottoSelezionato() {
        int row = prodottiTable.getSelectedRow();
        if (row < 0) return;
        int modelRow = prodottiTable.convertRowIndexToModel(row);
        prodottoSelezionato = ((Number) prodottiModel.getValueAt(modelRow, 0)).intValue();
        prodottoNome.setText(String.valueOf(prodottiModel.getValueAt(modelRow, 1)));
        prodottoMarca.setText(String.valueOf(prodottiModel.getValueAt(modelRow, 2)));
        prodottoDescrizione.setText(String.valueOf(prodottiModel.getValueAt(modelRow, 3)));
        prodottoQuantita.setValue(((Number) prodottiModel.getValueAt(modelRow, 4)).intValue());
        prodottoPrezzo.setText(String.valueOf(prodottiModel.getValueAt(modelRow, 5)));
        String nomeCategoria = String.valueOf(prodottiModel.getValueAt(modelRow, 6));
        for (int i = 0; i < categoriaBox.getItemCount(); i++) {
            if (categoriaBox.getItemAt(i).getTipo().equals(nomeCategoria)) {
                categoriaBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void resetProdotto() {
        prodottoSelezionato = 0;
        prodottoNome.setText("");
        prodottoMarca.setText("");
        prodottoDescrizione.setText("");
        prodottoQuantita.setValue(1);
        prodottoPrezzo.setText("");
        prodottiTable.clearSelection();
    }

    private void registraCliente() {
        char[] password = clientePassword.getPassword();
        String nome = clienteNome.getText().trim();
        String cognome = clienteCognome.getText().trim();
        String codiceFiscale = clienteCF.getText().trim();
        String email = clienteEmail.getText().trim();
        String telefono = clienteTelefono.getText().trim();
        runTask("Registrazione cliente", () -> clienti.registra(
                nome, cognome, codiceFiscale, email, telefono,
                password
        ), cliente -> {
            if (cliente == null) throw new IllegalStateException(
                    "Cliente non registrato: email o codice fiscale già presenti.");
            clienteNome.setText("");
            clienteCognome.setText("");
            clienteCF.setText("");
            clienteEmail.setText("");
            clienteTelefono.setText("");
            clientePassword.setText("");
            refreshAll();
        });
    }

    private void aggiungiAlCarrello() {
        int row = prodottiTable.getSelectedRow();
        if (row < 0) {
            mostraErrore("Seleziona un prodotto dall'elenco.");
            return;
        }
        int modelRow = prodottiTable.convertRowIndexToModel(row);
        int id = ((Number) prodottiModel.getValueAt(modelRow, 0)).intValue();
        int richiesta = (Integer) quantitaCarrello.getValue();
        int stock = ((Number) prodottiModel.getValueAt(modelRow, 4)).intValue();
        int existing = -1;
        for (int i = 0; i < carrelloModel.getRowCount(); i++) {
            if (((Number) carrelloModel.getValueAt(i, 0)).intValue() == id) {
                existing = i;
                break;
            }
        }
        if (richiesta + (existing < 0 ? 0
                : ((Number) carrelloModel.getValueAt(existing, 3)).intValue()) > stock) {
            mostraErrore("La quantità richiesta supera la disponibilità.");
            return;
        }
        if (existing < 0) {
            carrelloModel.addRow(new Object[]{
                    id, prodottiModel.getValueAt(modelRow, 1),
                    prodottiModel.getValueAt(modelRow, 5), richiesta
            });
        } else {
            int attuale = ((Number) carrelloModel.getValueAt(existing, 3)).intValue();
            carrelloModel.setValueAt(attuale + richiesta, existing, 3);
        }
    }

    private void creaOrdine() {
        ClienteOption cliente = (ClienteOption) clienteOrdineBox.getSelectedItem();
        if (cliente == null || carrelloModel.getRowCount() == 0) {
            mostraErrore("Seleziona un cliente e aggiungi almeno un prodotto.");
            return;
        }
        Map<Integer, Integer> richieste = new LinkedHashMap<>();
        for (int i = 0; i < carrelloModel.getRowCount(); i++) {
            richieste.put(
                    ((Number) carrelloModel.getValueAt(i, 0)).intValue(),
                    ((Number) carrelloModel.getValueAt(i, 3)).intValue()
            );
        }
        runTask("Creazione ordine", () -> ordini.createOrdine(cliente.id, richieste), created -> {
            if (!created) throw new IllegalStateException(
                    "Ordine non creato: controlla cliente e disponibilità.");
            carrelloModel.setRowCount(0);
            refreshAll();
        });
    }

    private void annullaOrdineSelezionato() {
        int row = ordiniTable.getSelectedRow();
        if (row < 0) {
            mostraErrore("Seleziona un ordine.");
            return;
        }
        int modelRow = ordiniTable.convertRowIndexToModel(row);
        int id = ((Number) ordiniModel.getValueAt(modelRow, 0)).intValue();
        runTask("Annullamento ordine", () -> ordini.annullaOrdine(id), cancelled -> {
            if (!cancelled) throw new IllegalStateException(
                    "Ordine non annullabile: potrebbe essere già pagato, consegnato o annullato.");
            refreshAll();
        });
    }

    private void pagaOrdineSelezionato() {
        OrdineOption ordine = (OrdineOption) ordinePagamentoBox.getSelectedItem();
        if (ordine == null) {
            mostraErrore("Non ci sono ordini selezionabili.");
            return;
        }
        METODO_PAGAMENTO metodo = (METODO_PAGAMENTO) metodoPagamentoBox.getSelectedItem();
        if (metodo == null) return;
        this.<Boolean>runTask("Registrazione tentativo di pagamento",
                () -> pagamenti.effettuaPagamento(ordine.id, metodo),
                success -> {
                    JOptionPane.showMessageDialog(this,
                            success ? "Pagamento completato."
                                    : "Pagamento rifiutato. Il tentativo è stato registrato.",
                            "Esito pagamento",
                            success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
                    refreshAll();
                });
    }

    private void registraFornitore() {
        Fornitore nuovo;
        try {
            nuovo = new Fornitore(
                    fornitoreNome.getText().trim(),
                    fornitoreIVA.getText().trim(),
                    fornitoreTelefono.getText().trim(),
                    fornitoreEmail.getText().trim(),
                    fornitoreIndirizzo.getText().trim());
        } catch (RuntimeException e) {
            mostraErrore(e.getMessage());
            return;
        }
        runTask("Registrazione fornitore", () -> fornitori.inserisci(nuovo), saved -> {
            if (!saved) throw new IllegalStateException("Fornitore non registrato.");
            fornitoreNome.setText("");
            fornitoreIVA.setText("");
            fornitoreTelefono.setText("");
            fornitoreEmail.setText("");
            fornitoreIndirizzo.setText("");
            refreshAll();
        });
    }

    private void associaProdotto() {
        FornitoreOption fornitore = (FornitoreOption) fornitoreBox.getSelectedItem();
        ProdottoOption prodotto = (ProdottoOption) prodottoFornitoreBox.getSelectedItem();
        if (fornitore == null || prodotto == null) {
            mostraErrore("Seleziona fornitore e prodotto.");
            return;
        }
        BigDecimal prezzo;
        try {
            prezzo = parseImporto(prezzoFornito.getText());
        } catch (RuntimeException e) {
            mostraErrore(e.getMessage());
            return;
        }
        runTask("Associazione prodotto", () -> fornitori.associaProdotto(
                fornitore.id, prodotto.id, prezzo), saved -> {
            if (!saved) throw new IllegalStateException(
                    "Associazione non creata: verifica prezzo o eventuale associazione esistente.");
            prezzoFornito.setText("");
            refreshAssociazioni();
        });
    }

    private void refreshAll() {
        refreshProdotti();
        refreshClienti();
        refreshOrdini();
        refreshPagamenti();
        refreshFornitori();
    }

    private void refreshProdotti() {
        this.<ProductData>runTask("Caricamento prodotti", () ->
                new ProductData(prodotti.listProdotti(), prodotti.listCategorie()), data -> {
            replaceRows(prodottiModel, data.prodotti, product -> new Object[]{
                    product.getIdProdotto(), product.getNome(), product.getMarca(),
                    product.getDescrizione(), product.getQuantita(),
                    product.getPrezzo(), product.getCategoria().getTipo()
            });
            categoriaBox.removeAllItems();
            for (Categoria categoria : data.categorie) categoriaBox.addItem(categoria);
            prodottoFornitoreBox.removeAllItems();
            for (Prodotto product : data.prodotti) {
                prodottoFornitoreBox.addItem(new ProdottoOption(product.getIdProdotto(), product.getNome()));
            }
        });
    }

    private void refreshClienti() {
        runTask("Caricamento clienti", clienti::listClienti, values -> {
            replaceRows(clientiModel, values, cliente -> new Object[]{
                    cliente.getIdCliente(), cliente.getNome(), cliente.getCognome(),
                    cliente.getCodiceFiscale(), cliente.getEmail(), cliente.getTelefono()
            });
            clienteOrdineBox.removeAllItems();
            for (Cliente cliente : values) {
                clienteOrdineBox.addItem(new ClienteOption(
                        cliente.getIdCliente(), cliente.getNome() + " " + cliente.getCognome()));
            }
        });
    }

    private void refreshOrdini() {
        runTask("Caricamento ordini", ordini::listOrdini, values -> {
            replaceRows(ordiniModel, values, ordine -> new Object[]{
                        ordine.getIdOrdine(),
                        ordine.getCliente().getNome() + " " + ordine.getCliente().getCognome(),
                        ordine.getTimeStamp(),
                        ordine.getStato(),
                        ordine.getPrezzoTot()
                });
            ordinePagamentoBox.removeAllItems();
            for (Ordine ordine : values) {
                ordinePagamentoBox.addItem(new OrdineOption(
                        ordine.getIdOrdine(),
                        "Ordine " + ordine.getIdOrdine() + " - " + ordine.getStato()
                                + " - " + ordine.getPrezzoTot()));
            }
        });
    }

    private void refreshPagamenti() {
        runTask("Caricamento pagamenti", pagamenti::listPagamenti, values ->
                replaceRows(pagamentiModel, values, pagamento -> new Object[]{
                    pagamento.getIdPagamento(), pagamento.getOrdine().getIdOrdine(),
                    pagamento.getTimeStamp(), pagamento.getImporto(),
                    pagamento.getMetodo(), pagamento.getStato()
                }));
    }

    private void refreshFornitori() {
        runTask("Caricamento fornitori", fornitori::listFornitori, values -> {
            replaceRows(fornitoriModel, values, fornitore -> new Object[]{
                    fornitore.getIdFornitore(), fornitore.getRagioneSociale(),
                    fornitore.getIVA(), fornitore.getEmail(),
                    fornitore.getTelefono(), fornitore.getIndirizzo()
            });
            fornitoreBox.removeAllItems();
            for (Fornitore fornitore : values) {
                fornitoreBox.addItem(new FornitoreOption(
                        fornitore.getIdFornitore(), fornitore.getRagioneSociale()));
            }
            refreshAssociazioni();
        });
    }

    private void refreshAssociazioni() {
        FornitoreOption selected = (FornitoreOption) fornitoreBox.getSelectedItem();
        if (selected == null) {
            associazioniModel.setRowCount(0);
            return;
        }
        runTask("Caricamento associazioni", () -> fornitori.findAssociazioni(selected.id),
                values -> replaceRows(associazioniModel, values, dettaglio -> new Object[]{
                        dettaglio.getIdDettaglioFornitore(),
                        dettaglio.getFornitore().getRagioneSociale(),
                        dettaglio.getProdotto().getNome(),
                        dettaglio.getPrezzoFornito()
                }));
    }

    private <T> void runTask(String description, Callable<T> operation, Consumer<T> success) {
        status.setText(description + "...");
        databaseExecutor.submit(() -> {
            try {
                T result = operation.call();
                SwingUtilities.invokeLater(() -> {
                    try {
                        success.accept(result);
                        status.setText(description + " - completato");
                    } catch (RuntimeException e) {
                        status.setText(description + " - errore");
                        mostraErrore(e.getMessage() == null
                                ? e.getClass().getSimpleName() : e.getMessage());
                    }
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    status.setText(description + " - errore");
                    mostraErrore(e.getMessage() == null
                            ? e.getClass().getSimpleName() : e.getMessage());
                });
            }
        });
    }

    private void closeDatabase() {
        databaseExecutor.shutdownNow();
        try {
            database.close();
        } catch (Exception e) {
            mostraErrore("Errore durante la chiusura del database: " + e.getMessage());
        }
    }

    private void mostraErrore(String message) {
        JOptionPane.showMessageDialog(this, message, "OnlineStore",
                JOptionPane.ERROR_MESSAGE);
    }

    private static BigDecimal parseImporto(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Inserisci un importo.");
        }
        return new BigDecimal(text.trim().replace(',', '.'));
    }

    private static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static <T> void replaceRows(
            DefaultTableModel model, Iterable<T> values, RowMapper<T> mapper) {
        model.setRowCount(0);
        for (T value : values) model.addRow(mapper.map(value));
    }

    private static void addField(JPanel panel, int row, String label, java.awt.Component field) {
        GridBagConstraints labelConstraints = constraints(0, row, 1);
        labelConstraints.anchor = GridBagConstraints.LINE_END;
        panel.add(new JLabel(label), labelConstraints);

        GridBagConstraints fieldConstraints = constraints(1, row, 1);
        fieldConstraints.anchor = GridBagConstraints.LINE_START;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, fieldConstraints);
    }

    private static GridBagConstraints constraints(int x, int y, int width) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = x;
        constraints.gridy = y;
        constraints.gridwidth = width;
        constraints.insets = new Insets(3, 5, 3, 5);
        return constraints;
    }

    @FunctionalInterface
    private interface RowMapper<T> {
        Object[] map(T value);
    }

    private record ClienteOption(int id, String label) {
        @Override
        public String toString() {
            return id + " - " + label;
        }
    }

    private record FornitoreOption(int id, String label) {
        @Override
        public String toString() {
            return id + " - " + label;
        }
    }

    private record ProdottoOption(int id, String label) {
        @Override
        public String toString() {
            return id + " - " + label;
        }
    }

    private record OrdineOption(int id, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    private record ProductData(ArrayList<Prodotto> prodotti, ArrayList<Categoria> categorie) {
    }
}
