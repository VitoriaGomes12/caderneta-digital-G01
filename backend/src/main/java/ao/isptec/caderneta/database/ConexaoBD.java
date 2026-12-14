
package ao.isptec.caderneta.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class ConexaoBD {

    private static final String URL;

    static {
        try {
            Files.createDirectories(Path.of("data"));

            Path ficheiro = Path.of("data", "caderneta.db");

            URL = "jdbc:sqlite:" + ficheiro.toAbsolutePath();

        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static Connection conectar() throws SQLException {

        Connection conexao = DriverManager.getConnection(URL);

        try (Statement stmt = conexao.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }

        return conexao;
    }
}
