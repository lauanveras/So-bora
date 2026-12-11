package soborasistema.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializadorBanco {

    public static void inicializar() {
        Path caminho = Path.of("database", "schema.sql");

        try {
            String script = Files.readString(caminho);

            try (Connection conn = Conexao.conectar();
                 Statement stmt = conn.createStatement()) {

                for (String comando : script.split(";")) {
                    String sql = comando.trim();

                    if (!sql.isEmpty()) {
                        stmt.execute(sql);
                    }
                }
            }

            System.out.println("Banco de dados inicializado!");

        } catch (IOException | SQLException e) {
            throw new RuntimeException(
                    "Erro ao inicializar o banco: " + e.getMessage(), e
            );
        }
    }
}
