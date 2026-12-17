-- Eseguire una sola volta dopo backup e verifica dei dati esistenti.
-- Prima dell'ALTER, correggere i codici fiscali e le partite IVA fuori formato:
-- SELECT IDCliente, CF FROM Cliente WHERE CHAR_LENGTH(CF) <> 16;
-- SELECT IDFornitore, IVA FROM Fornitore WHERE CHAR_LENGTH(IVA) <> 11;
-- Rimuovere eventuali ordini con più pagamenti completati:
-- SELECT IDOrdine, COUNT(*) FROM Pagamento
-- WHERE Stato = 'Completato' GROUP BY IDOrdine HAVING COUNT(*) > 1;

USE Store;

DROP TRIGGER IF EXISTS triggerPagamento;
DROP TRIGGER IF EXISTS triggerUpdatePagamento;

ALTER TABLE Cliente
    MODIFY CF CHAR(16) NOT NULL,
    MODIFY Email VARCHAR(254) NOT NULL,
    MODIFY `password` VARCHAR(255) NOT NULL;

ALTER TABLE Fornitore
    MODIFY RagioneSociale VARCHAR(100) NOT NULL,
    MODIFY IVA CHAR(11) NOT NULL,
    MODIFY Email VARCHAR(254) NOT NULL,
    MODIFY Indirizzo VARCHAR(150) NOT NULL;

ALTER TABLE Pagamento
    ADD COLUMN IDOrdineCompletato INT GENERATED ALWAYS AS (
        CASE WHEN Stato = 'Completato' THEN IDOrdine ELSE NULL END
    ) STORED,
    ADD CONSTRAINT UQ_Pagamento_UnoCompletato UNIQUE (IDOrdineCompletato);
