import model.*;

import java.math.BigDecimal;
import java.time.LocalDate;

class Main{
    public static void main(String[] args) {
        Categoria c = new Categoria("Elettronica");
        Prodotto px = new Prodotto(1,"boh","boh","boh",2,new BigDecimal("899.99"),c);
        Cliente cx = new Cliente("Navjot","Singh", LocalDate.now(),"AAAAAA12A12A123Z","navjot.singh@gmail.com","393384840035","passHash");
        Fornitore f = new Fornitore(1,"boh","12345678901","1234567890","mail.falsa@gmail.com","Valle del anello");
        Prodotto py = new Prodotto(2,"boh","boh","boh",2,new BigDecimal("899.99"),c);
        Ordine o = new Ordine(1,cx, BigDecimal.valueOf(100), STATO.IN_ELABORAZIONE, LocalDate.now().atStartOfDay());
        DettaglioOrdine d = new DettaglioOrdine(1, px, 2, new BigDecimal("899.99"), o);
        DettaglioFornitore df = new DettaglioFornitore(1,f,new BigDecimal("899.99"),px);
        Pagamento p = new Pagamento(1,LocalDate.now().atStartOfDay(),BigDecimal.valueOf(100),METODO_PAGAMENTO.CARTA,STATO_PAGAMENTO.COMPLETATO,o);
        System.out.println(c);
        System.out.println(px);
        System.out.println(cx);
        System.out.println(f);
        System.out.println(py);
        System.out.println(o);
        System.out.println(d);
        System.out.println(df);
        System.out.println(p);
    }
}