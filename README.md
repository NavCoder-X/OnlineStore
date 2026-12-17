# OnlineStore backend

Applicazione didattica Java/JDBC per MySQL, organizzata nei package `model`,
`dao`, `service`, `database`, `security` e `ui`. Include una semplice
interfaccia desktop Swing, senza Spring Boot. Il codice richiede Java 17 e
MySQL 8.0.16 o successivo (vincoli `CHECK`).

## Database

1. Creare le tabelle eseguendo `src/database/Store/schema.sql` su un'istanza
   MySQL. Lo script crea il database `Store`; è pensato per una nuova
   installazione.
   Per un database creato con il vecchio schema, fare prima un backup,
   controllare e correggere i dati indicati all'inizio di
   `src/database/Store/upgrade-existing-schema.sql`, quindi eseguire quella
   migrazione una sola volta invece di rieseguire `schema.sql`.
2. Se si usa un utente dedicato, sostituire il valore segnaposto in
   `src/database/Store/users.sql` con una password scelta localmente e poi
   eseguire lo script con un account amministrativo. Non committare la password.
3. Configurare la connessione tramite variabili d'ambiente:

```powershell
$env:ONLINESTORE_DB_URL = "jdbc:mysql://localhost:3306/store"
$env:ONLINESTORE_DB_USERNAME = "StoreServer"
$env:ONLINESTORE_DB_PASSWORD = "password-scelta-localmente"
```

In alternativa si possono usare le proprietà JVM `onlinestore.db.url`,
`onlinestore.db.username` e `onlinestore.db.password`; le proprietà JVM hanno
precedenza sulle variabili d'ambiente. `DatabaseAccess` non contiene credenziali
predefinite.

La tabella `Pagamento` usa una colonna generata con indice univoco per garantire
al massimo un pagamento completato per ordine, anche con richieste concorrenti.
I tentativi rifiutati restano registrabili. Un tentativo viene scritto solo se
può rispettare i vincoli del modello/database: deve esistere l'ordine e
l'importo deve essere positivo e rappresentabile con due decimali. I guasti SQL
causano rollback e vengono propagati al chiamante; non vengono trasformati in
tentativi rifiutati.

## Compilazione

Il progetto usa il driver JDBC già presente in `lib/` e non richiede un
framework di build. Da PowerShell, nella cartella del repository:

```powershell
powershell -ExecutionPolicy Bypass -File .\build.ps1
```

Per compilare ed eseguire i test locali:

```powershell
powershell -ExecutionPolicy Bypass -File .\build.ps1 -Test
```

In alternativa, compilare manualmente con `javac` come indicato sotto. Lo script
usa Java 17, controlla il driver JDBC e scrive le classi in `build\classes`.

## Test

`src/test/java/BackendSelfTest.java` è un test runner senza dipendenze esterne:
verifica l'hashing password e alcune validazioni senza database. Se sono
configurate le variabili `ONLINESTORE_DB_USERNAME` e
`ONLINESTORE_DB_PASSWORD`, esegue anche test d'integrazione sul database e
annulla i dati creati al termine.

```powershell
java -cp "build\classes;lib\mysql-connector-j-26.10.0.jar" test.BackendSelfTest
```

## Avvio interfaccia desktop

Dopo aver configurato e avviato MySQL, compilare come indicato sopra e lanciare:

```powershell
java -cp "build\classes;lib\mysql-connector-j-26.10.0.jar" ui.OnlineStoreApp
```

La finestra Swing permette di consultare e gestire prodotti, categorie, clienti
e fornitori; comporre ordini da un carrello, annullare ordini non pagati,
registrare pagamenti simulati e consultare i tentativi. Le operazioni JDBC
vengono eseguite su un singolo worker in background, così l'interfaccia resta
reattiva senza usare contemporaneamente la stessa connessione.

I test d'integrazione coprono registrazione e verifica cliente, unicità email,
aggiornamento prodotto, associazione fornitore-prodotto, ordini validi e
rifiutati, totale, ripristino giacenza, pagamento completato/rifiutato,
duplicati e rollback. Richiedono lo schema installato e un utente con permessi
`SELECT`, `INSERT`, `UPDATE` e `DELETE`.

## Regole principali

- I servizi applicano le regole di business; i DAO gestiscono solo JDBC.
- `ClienteService` salva password derivate con PBKDF2-HMAC-SHA256, sale casuale
  e 210.000 iterazioni. Le password passate come `char[]` vengono azzerate al
  termine delle operazioni del servizio.
- Ordini, dettagli e quantità sono creati o annullati nella stessa transazione.
- Un ordine con pagamento completato non è annullabile: non essendoci un gateway
  o una procedura reale di rimborso, l'applicazione non finge di averlo eseguito.
- I servizi propagano le eccezioni SQL. I risultati `false` indicano input o
  regole di business rifiutati, non errori d'accesso al database.

Per record cliente già presenti con password in chiaro, prima di usare questa
versione è necessario forzare un cambio password: il progetto non può convertire
in sicurezza una password preesistente senza conoscere la password originale.
