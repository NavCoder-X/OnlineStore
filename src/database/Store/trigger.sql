-- trigger
USE Store;

DELIMITER //
CREATE TRIGGER triggerPagamento 
BEFORE INSERT ON pagamento
FOR EACH ROW 
BEGIN
	-- se esiste gia un pagamento con stato completato lancio errore
    IF EXISTS (
    SELECT 1 FROM pagamento WHERE Stato = 'Completato' AND IDOrdine = NEW.IDOrdine)
    THEN
		SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Ordine gia pagato';
	END IF;

END //
DELIMITER ;

DELIMITER //
CREATE TRIGGER triggerUpdatePagamento 
BEFORE UPDATE ON pagamento
FOR EACH ROW 
BEGIN
	-- se modifichi un pagamento in completato allora solo quello deve essere attualmente in completato
    IF EXISTS (
    SELECT 1 FROM pagamento WHERE Stato = 'Completato' AND IDOrdine = NEW.IDOrdine AND IDPagamento <> OLD.IDPagamento)
    THEN
		SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Ordine gia pagato';
	END IF;

END //
DELIMITER ;
