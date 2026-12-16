-- Users
CREATE USER 
'StoreServer'@'localhost'
IDENTIFIED BY 'Password123';

GRANT SELECT , INSERT , UPDATE, DELETE
ON Store.*
TO 'StoreServer'@'localhost';

SHOW GRANTS FOR 'StoreServer'@'localhost';