package app;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;

public class Connexion {

    private Connection cnx;

    public Connexion() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            cnx = DriverManager.getConnection(
                    "jdbc:mysql://127.0.0.1:3307/Stock_conn",
                    "root",
                    databasePassword()
            );

            System.out.println("Connexion réussie");

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private static String databasePassword() throws java.io.IOException {
        String password = System.getenv("BAHLOUL_DB_PASSWORD");
        if (password != null) {
            return password;
        }

        Path passwordFile = Path.of(".db-password");
        if (!Files.isRegularFile(passwordFile)) {
            throw new java.io.IOException("Set BAHLOUL_DB_PASSWORD or create .db-password in the project folder.");
        }

        return Files.readString(passwordFile).lines().findFirst().orElse("");
    }

    public Connection getInstance() {
        return cnx;
    }
}
