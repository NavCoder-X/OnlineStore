-- Sostituire il valore segnaposto con una password generata localmente prima
-- di eseguire questo script. Non usare o committare credenziali reali.
CREATE USER 'StoreServer'@'localhost'
    IDENTIFIED BY 'SOSTITUIRE_CON_PASSWORD_LOCALE';

GRANT SELECT, INSERT, UPDATE, DELETE
    ON Store.*
    TO 'StoreServer'@'localhost';
