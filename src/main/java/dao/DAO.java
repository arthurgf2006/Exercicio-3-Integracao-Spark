package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DAO {
    protected Connection conexao;

    public boolean conectar() {

        String dbHost = System.getenv("DB_HOST");
        if (dbHost == null || dbHost.isEmpty()) {
            dbHost = "localhost";
        }

        String driverName = "org.postgresql.Driver";
        String serverName = dbHost;
        String mydatabase = "ti2cc";
        int porta = 5432;
        if (dbHost.equals("localhost")) {
            porta = 5433;
        }
        String url = "jdbc:postgresql://" + serverName + ":" + porta + "/" + mydatabase;
        String username = "ti2cc";
        String password = "ti@cc";
        boolean status = false;

        try {
            Class.forName(driverName);
            conexao = DriverManager.getConnection(url, username, password);
            status = (conexao != null);
            System.out.println(">>> Conexão efetuada com sucesso!");
        } catch (ClassNotFoundException e) {
            System.err.println("Classe PostgreSQL Driver não encontrada.");
        } catch (SQLException e) {
            System.err.println("Erro SQL ao conectar com o banco: " + e.getMessage());
        }

        return status;
    }

    public boolean close() {
        boolean status = false;
        try {
            conexao.close();
            status = true;
        } catch (SQLException e) {
            System.err.println("Erro ao encerrar a conexão com o banco de dados.");
        }
        return status;
    }
}
