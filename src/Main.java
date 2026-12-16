import dao.CategoriaDAO;
import dao.ClienteDAO;
import dao.FornitoreDAO;
import dao.ProdottoDAO;
import database.DatabaseAccess;
import model.*;

import java.awt.dnd.DropTarget;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

class Main{
    public static void main(String[] args) {
        Categoria c = new Categoria("Gpu");
        Prodotto px = new Prodotto(1,"boh","boh","boh",2,new BigDecimal("899.99"),c);
        Cliente cx = new Cliente("Navjot","Singh", LocalDate.now(),"AAAAAA12A12A123Z","navjot.singh@gmail.com","393384840035","passHash");
        Fornitore f = new Fornitore(1,"boh","12345678901","1234567890","mail.falsa@gmail.com","Valle del anello");
        Prodotto py = new Prodotto(2,"boh","boh","boh",2,new BigDecimal("899.99"),c);
        Ordine o = new Ordine(1,cx, BigDecimal.valueOf(100), STATO.IN_ELABORAZIONE, LocalDate.now().atStartOfDay());
        DettaglioOrdine d = new DettaglioOrdine(1, px, 2, new BigDecimal("899.99"), o);
        DettaglioFornitore df = new DettaglioFornitore(1,f,new BigDecimal("899.99"),px);
        Pagamento p = new Pagamento(1,LocalDate.now().atStartOfDay(),BigDecimal.valueOf(100),METODO_PAGAMENTO.CARTA,STATO_PAGAMENTO.COMPLETATO,o);

        try(DatabaseAccess da = new DatabaseAccess()){

            ClienteDAO clienteDAO = new ClienteDAO(da.getConnection());
            try {
                clienteDAO.inserisci(cx);
                System.out.println("Inserimento prodotto: avvenuto.");
            } catch (Exception e) {
                System.out.println("Inserimento prodotto: non avvenuto. " + e.getMessage());
            }

            try {
                cx.setNome("Sikibidi");
                clienteDAO.update(cx);
                System.out.println("Aggiornamento prodotto: avvenuto.");
            } catch (Exception e) {
                System.out.println("Aggiornamento prodotto: non avvenuto. " + e.getMessage());
            }

            try {
                ArrayList<Cliente> prodottiTrovati = clienteDAO.find(String.valueOf(cx.getIdCliente()), "IDCliente");
                if (prodottiTrovati == null || prodottiTrovati.isEmpty()) {
                    System.out.println("Ricerca prodotto: avvenuta, nessun risultato trovato.");
                } else {
                    System.out.println("Ricerca prodotto: avvenuta, trovati " + prodottiTrovati.size() + " prodotti.");
                    for (var prodotto : prodottiTrovati) {
                        System.out.println(prodotto);
                    }
                }
            } catch (Exception e) {
                System.out.println("Ricerca prodotto: non avvenuta. " + e.getMessage());
            }


            try {
                clienteDAO.elimina(cx);
                System.out.println("Eliminazione prodotto: avvenuta.");
            } catch (Exception e) {
                System.out.println("Eliminazione prodotto: non avvenuta. " + e.getMessage());
            }

        } catch (Exception e) {
            System.out.println("Errore nella connessione al database: " + e.getMessage());
        }


    }
}