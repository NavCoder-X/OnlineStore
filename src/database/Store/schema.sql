CREATE DATABASE Store;
USE Store;

CREATE TABLE Categoria(
	Tipo VARCHAR(30) PRIMARY KEY
);

CREATE TABLE Prodotto(
	IDProdotto INT PRIMARY KEY AUTO_INCREMENT,
    Nome VARCHAR(30) NOT NULL,
    Marca VARCHAR(30) NOT NULL,
    Descrizione VARCHAR(100),
    Quantita INT NOT NULL CHECK(Quantita >= 0),
    Prezzo DECIMAL(7,2) NOT NULL CHECK(Prezzo > 0),
    Tipo VARCHAR(30) NOT NULL,
    
    FOREIGN KEY(Tipo) REFERENCES Categoria(Tipo)
		ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE TABLE Cliente(
	IDCliente INT PRIMARY KEY AUTO_INCREMENT,
    Nome VARCHAR(30) NOT NULL,
    Cognome VARCHAR(30) NOT NULL,
    CF VARCHAR(30) NOT NULL UNIQUE, -- codice fiscale
    Email VARCHAR(30) NOT NULL UNIQUE,
    Telefono VARCHAR(30) NOT NULL,
    password VARCHAR(50) NOT NULL,
    DataRegistrazione DATE NOT NULL DEFAULT(CURRENT_DATE)
);

CREATE TABLE Ordine(
	IDOrdine INT PRIMARY KEY AUTO_INCREMENT,
    Stato ENUm('In elaborazione','Spedito','Consegnato','Annullato') NOT NULL,
    Time_stamp TIMESTAMP NOT NULL DEFAULT(CURRENT_TIMESTAMP),
    PrezzoTot DECIMAL(10,2) NOT NULL DEFAULT(0),
    IDCliente INT NOT NULL,
    
    FOREIGN KEy(IDCliente) REFERENCES Cliente(IDCliente)
		ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE TABLE Pagamento(
	IDPagamento INT PRIMARY KEY AUTO_INCREMENT,
    Time_Stamp TIMESTAMP NOT NULL DEFAULT(CURRENT_TIMESTAMP),
    Importo DECIMAL(10,2) NOT NULL CHECK(Importo > 0),
    Metodo ENUm('Carta','Contanti','PayPal') NOT NULL,
    Stato ENUM('In attesa','Completato','Rifiutato','Rimborsato') NOT NULL,
    -- max un pagamento completato per ordine
    
    IDOrdine INT NOT NULL,
    -- Pagamento fatto cliente del ordine
    
    FOREIGN KEy(IDOrdine) REFERENCES Ordine(IDOrdine)
		ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE TABLE Fornitore(
	IDFornitore INT PRIMARY KEY AUTO_INCREMENT,
    RagioneSociale VARCHAR(30) NOT NULL,
    IVA VARCHAR(30) NOT NULL UNIQUE,
    Telefono VARCHAR(30) NOT NULL, 
    Email VARCHAR(30) NOT NULL UNIQUE,
    Indirizzo VARCHAR(30) NOT NULL
);

CREATE TABLE DettaglioOrdine(
	IDDettaglioOrdine INT PRIMARY KEY AUTO_INCREMENT,
    Quantita INT NOT NULL CHECK(Quantita > 0),
    PrezzoUnitario DECIMAL(7,2) NOT NULL CHECK(PrezzoUnitario > 0),
	IDProdotto INT NOT NULL,
	IDOrdine INT NOT NULL,
    UNIQUE (IDOrdine,IDProdotto),
    
    FOREIGN KEY(IDProdotto) REFERENCES Prodotto(IDProdotto)
		ON UPDATE CASCADE
        ON DELETE RESTRICT,

    FOREIGN KEy(IDOrdine) REFERENCES Ordine(IDOrdine)
		ON UPDATE CASCADE
        ON DELETE RESTRICT
);


CREATE TABLE DettaglioFornitore(
	IDDettaglioFornitore INT PRIMARY KEY AUTO_INCREMENT,
    PrezzoFornito DECIMAL(7,2) NOT NULL CHECK(PrezzoFornito > 0),
    IDFornitore INT NOT NULL,
    IDProdotto INT NOT NULL,
    UNIQUE(IDFornitore,IDProdotto),
    
    FOREIGN KEY(IDProdotto) REFERENCES Prodotto(IDProdotto)
		ON UPDATE CASCADE
        ON DELETE RESTRICT,
        
	FOREIGN KEY(IDFornitore) REFERENCES Fornitore(IDFornitore)
		ON UPDATE CASCADE
        ON DELETE RESTRICT
);


