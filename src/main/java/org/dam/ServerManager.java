package org.dam;

public class ServerManager {
    public static void main(String[] args) {
        System.out.println(Colores.Bright_Cyan +
                "=== CLIENTE MySQL - CONSOLA ===" + Colores.Reset);

        // Solicitamos los datos de conexión
        String server = Utilidades.leerLinea("$ Server: ");
        String port = Utilidades.leerLinea("$ Port: ");
        String username = Utilidades.leerLinea("$ Username: ");
        String password = Utilidades.leerLinea("$ Password: ");

//        String server = "localhost";
//        String port = "3306";
//        String username = "root";
//        String password = "";

        // invoca a connectionManager para generar un objeto de conexión
            ConnectionManager connectionManager = new ConnectionManager(server, port, username, password);

        // Intentar conectar
        if (connectionManager.connectDBMS() != null) {
            // Iniciar la shell del servidor el de ConnectionManager
            connectionManager.startShell();
        } else {
            System.out.println(Colores.Red + "No se pudo establecer la conexión. Saliendo..." + Colores.Reset);
        }
    }
}