
package soborasistema;

import soborasistema.database.InicializadorBanco;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

public class Main {

    public static void main(String[] args) throws IOException {

        // Inicializa o banco de dados
        InicializadorBanco.inicializar();

        // Cria o sistema de agendamento
        SistemaAgendamento sistema = new SistemaAgendamento();

        // Cria os DAOs
        soborasistema.dao.UsuarioDAO usuarioDAO =
                new soborasistema.dao.UsuarioDAO();

        soborasistema.dao.AdministradorDAO administradorDAO =
                new soborasistema.dao.AdministradorDAO();

        // Verifica se já existem usuários cadastrados
        if (usuarioDAO.listarTodos().isEmpty()) {

            Usuario user1 = new Usuario(
                    "Lucas Almeida",
                    26,
                    1.78,
                    "lucas@email.com",
                    "(98) 99999-0000"
            );

            usuarioDAO.inserir(user1);

            Administrador admin1 = new Administrador(
                    "Marina Costa",
                    31,
                    1.68,
                    "TOTAL"
            );

            administradorDAO.inserir(admin1);

            // Cadastra os espaços esportivos
            EspacoEsportivo quadra1 = new EspacoEsportivo(
                    0,
                    "Arena Society Norte",
                    "Av. Principal, 100",
                    "Futebol Society",
                    140.0
            );

            EspacoEsportivo quadra2 = new EspacoEsportivo(
                    0,
                    "Quadra Sol & Areia",
                    "Rua das Palmeiras, 45",
                    "Beach Tennis",
                    90.0
            );

            sistema.cadastrarEspaco(quadra1);
            sistema.cadastrarEspaco(quadra2);

            // Cria um agendamento de exemplo
            Agendamento ag1 = new Agendamento(
                    0,
                    LocalDate.now().plusDays(1),
                    LocalTime.of(19, 0),
                    "PENDENTE",
                    user1,
                    quadra1
            );

            if (sistema.realizarAgendamento(ag1)) {
                sistema.atualizarStatus(
                        ag1.getId(),
                        "CONFIRMADO"
                );
            }
        }

        // Exibe os agendamentos salvos
        System.out.println("=== AGENDAMENTOS ===");
        sistema.listarAgendamentos();

        // Cria o servidor HTTP
        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0
        );

        server.createContext("/api/espacos", exchange -> {

            exchange.getResponseHeaders().add(
                    "Access-Control-Allow-Origin", "*"
            );

            exchange.getResponseHeaders().add(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            List<EspacoEsportivo> espacos = sistema.getEspacos();

            StringBuilder json = new StringBuilder("[");

            for (int i = 0; i < espacos.size(); i++) {

                EspacoEsportivo e = espacos.get(i);

                json.append(String.format(
                        Locale.US,
                        "{\"id\":%d,\"nome\":\"%s\","
                        + "\"endereco\":\"%s\","
                        + "\"modalidade\":\"%s\","
                        + "\"valorHora\":%.2f,\"ativo\":%b}",
                        e.getId(),
                        escaparJson(e.getNome()),
                        escaparJson(e.getEndereco()),
                        escaparJson(e.getModalidade()),
                        e.getValorHora(),
                        e.isAtivo()
                ));

                if (i < espacos.size() - 1) {
                    json.append(",");
                }
            }

            json.append("]");

            byte[] resposta = json.toString().getBytes(
                    StandardCharsets.UTF_8
            );

            exchange.sendResponseHeaders(200, resposta.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(resposta);
            }
        });

        server.start();

        System.out.println(
                "Servidor Java rodando em http://localhost:8080/api/espacos"
        );
    }

    // Trata caracteres especiais para o JSON
    private static String escaparJson(String texto) {

        if (texto == null) {
            return "";
        }

        return texto
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
