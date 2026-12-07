

--======================================================================
---------------------------- 1.- Script DDL. ---------------------------
--======================================================================
CONN SYS/ORACLE AS SYSDBA
DROP USER TP_U3_AD CASCADE;
CREATE USER TP_U3_AD IDENTIFIED BY 123 DEFAULT TABLESPACE USERS;
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO TP_U3_AD;

ALTER USER TP_U3_AD QUOTA 5M ON USERS;

--======================================================================
----------------- 2.- Configurar el archivo pom.xml  ------------------
--====================================================================== 

<dependency>
	<groupId>com.oracle.database.jdbc</groupId>
	<artifactId>ojdbc11</artifactId>
	<version>23.26.3.0.0</version>
</dependency> 


--====================================================================== 
--====================================================================== 

