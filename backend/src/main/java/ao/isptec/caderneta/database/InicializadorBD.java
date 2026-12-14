
package ao.isptec.caderneta.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class InicializadorBD {

    public static void inicializar() {

        Path caminho = Path.of("src/main/resources/schema.sql");

        try {
            String sql = Files.readString(caminho);

            try (Connection conexao = ConexaoBD.conectar();
                 Statement stmt = conexao.createStatement()) {

                for (String comando : sql.split(";")) {
                    if (!comando.isBlank()) {
                        stmt.execute(comando);
                    }
                }

                System.out.println("Base de dados inicializada com sucesso!");
            }

        } catch (IOException | SQLException e) {
            System.err.println("Erro ao inicializar a base de dados: "
                    + e.getMessage());
        }
    }
}
