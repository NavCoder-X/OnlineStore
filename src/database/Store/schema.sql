CREATE DATABASE IF NOT EXISTS Store
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;
USE Store;

CREATE TABLE Categoria (
    Tipo VARCHAR(30) PRIMARY KEY
) ENGINE = InnoDB;

CREATE TABLE Prodotto (
    IDProdotto INT PRIMARY KEY AUTO_INCREMENT,
    Nome VARCHAR(30) NOT NULL,
    Marca VARCHAR(30) NOT NULL,
    Descrizione VARCHAR(100),
    Quantita INT NOT NULL CHECK (Quantita >= 0),
    Prezzo DECIMAL(7, 2) NOT NULL CHECK (Prezzo > 0),
    Tipo VARCHAR(30) NOT NULL,
    CONSTRAINT FK_Prodotto_Categoria FOREIGN KEY (Tipo)
        REFERENCES Categoria (Tipo)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE Cliente (
    IDCliente INT PRIMARY KEY AUTO_INCREMENT,
    Nome VARCHAR(30) NOT NULL,
    Cognome VARCHAR(30) NOT NULL,
    CF CHAR(16) NOT NULL UNIQUE,
    Email VARCHAR(254) NOT NULL UNIQUE,
    Telefono VARCHAR(30) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    DataRegistrazione DATE NOT NULL DEFAULT (CURRENT_DATE)
) ENGINE = InnoDB;

CREATE TABLE Ordine (
    IDOrdine INT PRIMARY KEY AUTO_INCREMENT,
    Stato ENUM('In elaborazione', 'Spedito', 'Consegnato', 'Annullato') NOT NULL,
    Time_stamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PrezzoTot DECIMAL(10, 2) NOT NULL DEFAULT 0 CHECK (PrezzoTot >= 0),
    IDCliente INT NOT NULL,
    CONSTRAINT FK_Ordine_Cliente FOREIGN KEY (IDCliente)
        REFERENCES Cliente (IDCliente)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE Pagamento (
    IDPagamento INT PRIMARY KEY AUTO_INCREMENT,
    Time_stamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    Importo DECIMAL(10, 2) NOT NULL CHECK (Importo > 0),
    Metodo ENUM('Carta', 'Contanti', 'PayPal') NOT NULL,
    Stato ENUM('In attesa', 'Completato', 'Rifiutato', 'Rimborsato') NOT NULL,
    IDOrdine INT NOT NULL,
    IDOrdineCompletato INT GENERATED ALWAYS AS (
        CASE WHEN Stato = 'Completato' THEN IDOrdine ELSE NULL END
    ) STORED,
    CONSTRAINT UQ_Pagamento_UnoCompletato UNIQUE (IDOrdineCompletato),
    CONSTRAINT FK_Pagamento_Ordine FOREIGN KEY (IDOrdine)
        REFERENCES Ordine (IDOrdine)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE Fornitore (
    IDFornitore INT PRIMARY KEY AUTO_INCREMENT,
    RagioneSociale VARCHAR(100) NOT NULL,
    IVA CHAR(11) NOT NULL UNIQUE,
    Telefono VARCHAR(30) NOT NULL,
    Email VARCHAR(254) NOT NULL UNIQUE,
    Indirizzo VARCHAR(150) NOT NULL
) ENGINE = InnoDB;

CREATE TABLE DettaglioOrdine (
    IDDettaglioOrdine INT PRIMARY KEY AUTO_INCREMENT,
    Quantita INT NOT NULL CHECK (Quantita > 0),
    PrezzoUnitario DECIMAL(7, 2) NOT NULL CHECK (PrezzoUnitario > 0),
    IDProdotto INT NOT NULL,
    IDOrdine INT NOT NULL,
    CONSTRAINT UQ_DettaglioOrdine_OrdineProdotto UNIQUE (IDOrdine, IDProdotto),
    CONSTRAINT FK_DettaglioOrdine_Prodotto FOREIGN KEY (IDProdotto)
        REFERENCES Prodotto (IDProdotto)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT FK_DettaglioOrdine_Ordine FOREIGN KEY (IDOrdine)
        REFERENCES Ordine (IDOrdine)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE DettaglioFornitore (
    IDDettaglioFornitore INT PRIMARY KEY AUTO_INCREMENT,
    PrezzoFornito DECIMAL(7, 2) NOT NULL CHECK (PrezzoFornito > 0),
    IDFornitore INT NOT NULL,
    IDProdotto INT NOT NULL,
    CONSTRAINT UQ_DettaglioFornitore_ForProd UNIQUE (IDFornitore, IDProdotto),
    CONSTRAINT FK_DettaglioFornitore_Prodotto FOREIGN KEY (IDProdotto)
        REFERENCES Prodotto (IDProdotto)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT FK_DettaglioFornitore_Fornitore FOREIGN KEY (IDFornitore)
        REFERENCES Fornitore (IDFornitore)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE = InnoDB;
