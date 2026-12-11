package soborasistema;

import soborasistema.database.InicializadorBanco;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class Main {

    public static void main(String[] args) throws IOException {

        // INICIALIZAR BANCO DE DADOS
        InicializadorBanco.inicializar();

        SistemaAgendamento sistema = new SistemaAgendamento();

        // CADASTRAR DADOS DE EXEMPLO APENAS SE AINDA NÃO EXISTIREM
        if (sistema.getPessoas().isEmpty()) {

            Usuario user1 = new Usuario(
                    "Lucas Almeida",
                    26,
                    1.78,
                    "lucas@email.com",
                    "(98) 99999-0000"
            );

            Administrador admin1 = new Administrador(
                    "Marina Costa",
                    31,
                    1.68,
                    "TOTAL"
            );

            sistema.cadastrarPessoa(user1);
            sistema.cadastrarPessoa(admin1);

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

            admin1.gerenciarEspacos(sistema, quadra1);
            admin1.gerenciarEspacos(sistema, quadra2);

            Agendamento ag1 = new Agendamento(
                    0,
                    java.time.LocalDate.now().plusDays(1),
                    java.time.LocalTime.of(19, 0),
                    "PENDENTE",
                    user1,
                    quadra1
            );

            if (sistema.realizarAgendamento(ag1)) {
                admin1.gerenciarAgendamentos(
                        sistema, ag1.getId(), true
                );
            }
        }

        // LISTAR AGENDAMENTOS
        sistema.listarAgendamentos();

        // INICIAR SERVIDOR HTTP
        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0
        );

        server.createContext("/api/espacos", exchange -> {

            exchange.getResponseHeaders().add(
                    "Access-Control-Allow-Origin", "*"
            );

            exchange.getResponseHeaders().add(
                    "Content-Type", "application/json; charset=UTF-8"
            );

            StringBuilder json = new StringBuilder("[");

            var espacos = sistema.getEspacos();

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

            byte[] bytes = json.toString().getBytes(
                    StandardCharsets.UTF_8
            );

            exchange.sendResponseHeaders(200, bytes.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        server.start();

        System.out.println(
                "Servidor Java rodando em http://localhost:8080/api/espacos"
        );
    }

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
