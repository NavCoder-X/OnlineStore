
import database.DatabaseAccess;
import service.OrdineService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class TestConcorrenza {

    public static void main(String[] args) throws Exception {

        // Due connessioni indipendenti
        try (
                DatabaseAccess db1 = new DatabaseAccess();
                DatabaseAccess db2 = new DatabaseAccess()
        ) {

            Connection conn1 = db1.getConnection();
            Connection conn2 = db2.getConnection();

            OrdineService service1 = new OrdineService(conn1);
            OrdineService service2 = new OrdineService(conn2);

            // Entrambi i thread attendono il segnale di partenza.
            CountDownLatch start = new CountDownLatch(1);

            ExecutorService executor =
                    Executors.newFixedThreadPool(2);

            try {
                Future<Boolean> clienteA = executor.submit(() -> {
                    start.await();

                    return service1.createOrdine(
                            1,
                            Map.of(29, 1)
                    );
                });

                Future<Boolean> clienteB = executor.submit(() -> {
                    start.await();

                    return service2.createOrdine(
                            2,
                            Map.of(29, 1)
                    );
                });

                // Avvio contemporaneo dei due acquisti.
                start.countDown();

                boolean risultatoA = clienteA.get();
                boolean risultatoB = clienteB.get();

                System.out.println("Cliente A: " + risultatoA);
                System.out.println("Cliente B: " + risultatoB);

                int successi = (risultatoA ? 1 : 0)
                        + (risultatoB ? 1 : 0);

                System.out.println("Ordini completati: " + successi);

                if (successi == 1) {
                    System.out.println("TEST SUPERATO");
                } else {
                    System.out.println("TEST FALLITO");
                }

            } finally {
                executor.shutdown();
            }
        }
    }
}
