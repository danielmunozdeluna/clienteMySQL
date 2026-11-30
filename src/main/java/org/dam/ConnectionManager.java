package org.dam;

import java.io.*;
import java.sql.*;

public class ConnectionManager {
    private String server;
    private String port;
    private String user;
    private String pass;
    private Connection connection;

    public ConnectionManager() {
        this.server = "";
        this.port = "";
        this.user = "";
        this.pass = "";
        this.connection = null;
    }

    public ConnectionManager(String server, String port, String user, String pass) {
        this.server = server;
        this.port = port;
        this.user = user;
        this.pass = pass;
        this.connection = null;
    }

    public Connection connectDBMS() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://"+server+":"+port+"/";
            this.connection = DriverManager.getConnection(url, user, pass);
            System.out.println(Colores.Green +"Se ha conectado el DBMS");
            return this.connection;
        } catch (SQLException e) {
            System.out.println(Colores.Red + "Error conectando al servidor: " + e.getMessage() + Colores.Reset);
            return null;
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public void showInfo() {
        try{
            if(this.connection == null || connection.isClosed()){System.out.println(Colores.Red + "No estas conectado al servidor"+ Colores.Reset);}
            DatabaseMetaData meta = connection.getMetaData();
            System.out.println(Colores.Blue + " INFORMACION DEL SERVIDOR:");
            System.out.println("Servidor:    " + server);
            System.out.println("Puerto:      " + port);
            System.out.println("Usuario:     " + user);
            System.out.println("Nombre SGBD: " + meta.getDatabaseProductName());
            System.out.println("Driver:      " + meta.getDriverName());
            System.out.println("URL:         " + meta.getURL());
            System.out.println("------------------------------------------------"+Colores.Reset);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void showDatabases() {
        try {
            if(this.connection == null || connection.isClosed()){System.out.println(Colores.Red + "No estas conectado al servidor"+ Colores.Reset);}
            try(Statement state = this.connection.createStatement();
                ResultSet rs = state.executeQuery("SHOW DATABASES")){
                System.out.println(Colores.Blue + "\nBD encontradas" + Colores.Reset);
                Utilidades.mostrarResultados(rs);
            }
        } catch (SQLException e) {
            System.out.println(Colores.Red + "Error mostrando bases de datos: " + e.getMessage() + Colores.Reset);
        }
    }

    public void importScript(String rutaScript) {
        try{
            if(this.connection == null || connection.isClosed()){System.out.println(Colores.Red + "No estas conectado al servidor"+ Colores.Reset);}
            Utilidades.ejecutarScriptSQL(this.connection, rutaScript);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public void startShell() {
        System.out.println(Colores.Green +
                "Cliente MySQL iniciado. Escribe 'help' para ver los comandos disponibles." + Colores.Reset);

        while (true) {
            String prompt = Colores.Green + "(" + user + ") on " + server + ":" + port + "> " + Colores.Reset;
            String input = Utilidades.leerLinea(prompt).trim();

            switch (input) {
                case "HELP":
                case "help":
                    mostrarAyudaConnection();
                    break;
                case "show databases":
                case "show db":
                case "show database":
                    showDatabases();
                    break;

                case "info":
                    showInfo();
                    break;

                case "quit":
                case "exit":
                    System.out.println(Colores.Yellow + "Saliendo..." + Colores.Reset);
                    try {
                        if (connection != null && !connection.isClosed()) {
                            connection.close();
                        }
                    } catch (SQLException e) {
                        // Ignorar errores al cerrar
                    }
                    return;

                default:
                    if (input.startsWith("import ")) {
                        String[] parts = input.split(" ", 2);
                        if (parts.length == 2) {
                            importScript(parts[1]);
                        } else {
                            System.out.println(Colores.Red + "Uso: import <ruta_del_script>" + Colores.Reset);
                        }
                    } else if (input.startsWith("use ")) {
                        String[] parts = input.split(" ", 2);
                        if (parts.length == 2) {
                            String databaseName = parts[1];
                            // Cambiar al modo base de datos
                            DatabaseManager dbManager = new DatabaseManager(server, port, user, pass, databaseName);
                            Connection dbConnection = dbManager.connectDatabase();
                            if (dbConnection != null) {
                                dbManager.startShell();
                            }
                        } else {
                            System.out.println(Colores.Red + "Uso: use <nombre_base_datos>" + Colores.Reset);
                        }
                    } else if (!input.isEmpty()) {
                        System.out.println(Colores.Red + "Comando no reconocido: " + input + Colores.Reset);
                    }
                    break;
            }
        }
    }
    private void mostrarAyudaConnection() {
        System.out.println(Colores.Bright_Purple+"----------------COMANDOS DISPONIBLES----------------");
        System.out.println("====> show databases - show db - show database");
        System.out.println("====> info");
        System.out.println("====> quit - exit");
        System.out.println("====> import <ruta_del_script>");
        System.out.println("====> use <nombre_base_datos>"+Colores.Reset);
        System.out.println();
    }
}
