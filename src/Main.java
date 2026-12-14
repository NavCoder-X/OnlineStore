import model.*;

import java.math.BigDecimal;

class Main{
    public static void main(String[] args) {
        Categoria c = new Categoria("Elettronico");
        System.out.println(c);

        Prodotto p = new Prodotto(1,"RTX-5090","Nvidia","GPU",1, new BigDecimal("899.99"),c);
        System.out.println(p);

        Cliente cx = new Cliente(1,"Navjot","Singh","SNGNJT08D04Z222Z","navjot.singh@gmail.com","+39 339 784 0045","password123");
        System.out.println(cx);

        Ordine o = new Ordine(cx);
        System.out.println(o);

        DettaglioOrdine d = new DettaglioOrdine(p, 2, new BigDecimal("899.99"), o);
        System.out.println(d);
        System.out.println(d.calcolaTotale());
    }
}