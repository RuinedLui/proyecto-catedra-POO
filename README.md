# Banco Académico UDB

Abrí el proyecto en NetBeans, seleccioná JDK 26 y ejecutá Clean and Build. Ant incluye el conector JDBC y Log4j 2 desde lib. Para una base nueva, ejecutá banco_academico_udb_fase_2.sql en MySQL y configurá la conexión local en ConexionDB.

## Excepciones y registro

Los formularios validan los datos antes de llamar al DAO. Los DAO de clientes y cuentas capturan SQLException y comunican el fallo al formulario mediante sus resultados. Las operaciones de depósito, retiro y transferencia usan transacciones para revertir cambios si falla una operación.

Log4j registra el inicio de la aplicación y los errores de conexión, consultas y operaciones en logs/banco-academico.log, relativo al directorio de ejecución. Cada entrada contiene fecha, nivel, clase y mensaje. Los errores registrados con una excepción incluyen la traza. La configuración está en src/log4j2.properties.

Para verificar la integración, ejecutá el proyecto y buscá la entrada de inicio en el archivo. Las validaciones normales se muestran en pantalla.
