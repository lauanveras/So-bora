package com.sobora.repository;

import com.sobora.model.Administrador;
import com.sobora.model.Agendamento;
import com.sobora.model.EspacoEsportivo;
import com.sobora.model.Pessoa;
import com.sobora.model.Usuario;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseManager {
    private static final String DEFAULT_DB_URL = "jdbc:sqlite:sobora.db";
    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final String dbUrl;

    public DatabaseManager() {
        this(DEFAULT_DB_URL);
    }

    public DatabaseManager(String dbUrl) {
        this.dbUrl = dbUrl;
        carregarDriver();
        inicializarTabelas();
    }

    private void carregarDriver() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("Erro: Driver SQLite JDBC não encontrado no classpath.");
        }
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(dbUrl);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public void inicializarTabelas() {
        String sqlPessoas = "CREATE TABLE IF NOT EXISTS pessoas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "tipo TEXT NOT NULL CHECK(tipo IN ('USUARIO', 'ADMINISTRADOR')), " +
                "nome TEXT NOT NULL, " +
                "idade INTEGER NOT NULL, " +
                "altura REAL NOT NULL, " +
                "email TEXT, " +
                "telefone TEXT, " +
                "nivel_acesso TEXT);";

        String sqlEspacos = "CREATE TABLE IF NOT EXISTS espacos_esportivos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nome TEXT NOT NULL, " +
                "endereco TEXT NOT NULL, " +
                "modalidade TEXT NOT NULL, " +
                "valor_hora REAL NOT NULL, " +
                "ativo INTEGER NOT NULL DEFAULT 1);";

        String sqlAgendamentos = "CREATE TABLE IF NOT EXISTS agendamentos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "data TEXT NOT NULL, " +
                "horario TEXT NOT NULL, " +
                "status TEXT NOT NULL, " +
                "usuario_id INTEGER NOT NULL, " +
                "espaco_id INTEGER NOT NULL, " +
                "FOREIGN KEY (usuario_id) REFERENCES pessoas(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (espaco_id) REFERENCES espacos_esportivos(id) ON DELETE CASCADE);";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sqlPessoas);
            stmt.execute(sqlEspacos);
            stmt.execute(sqlAgendamentos);
        } catch (SQLException e) {
            System.err.println("Erro ao inicializar tabelas no SQLite: " + e.getMessage());
        }
    }

    public Pessoa inserirPessoa(Pessoa pessoa) throws SQLException {
        String sql = "INSERT INTO pessoas (tipo, nome, idade, altura, email, telefone, nivel_acesso) VALUES (?, ?, ?, ?, ?, ?, ?);";
        boolean isAdmin = pessoa instanceof Administrador;
        String tipo = isAdmin ? "ADMINISTRADOR" : "USUARIO";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, tipo);
            pstmt.setString(2, pessoa.getNome());
            pstmt.setInt(3, pessoa.getIdade());
            pstmt.setDouble(4, pessoa.getAltura());

            if (pessoa instanceof Usuario usuario) {
                pstmt.setString(5, usuario.getEmail());
                pstmt.setString(6, usuario.getTelefone());
                pstmt.setNull(7, java.sql.Types.VARCHAR);
            } else if (pessoa instanceof Administrador admin) {
                pstmt.setNull(5, java.sql.Types.VARCHAR);
                pstmt.setNull(6, java.sql.Types.VARCHAR);
                pstmt.setString(7, admin.getNivelAcesso());
            } else {
                pstmt.setNull(5, java.sql.Types.VARCHAR);
                pstmt.setNull(6, java.sql.Types.VARCHAR);
                pstmt.setNull(7, java.sql.Types.VARCHAR);
            }

            pstmt.executeUpdate();
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    pessoa.setId(keys.getInt(1));
                }
            }
        }
        return pessoa;
    }

    public List<Pessoa> listarPessoas() throws SQLException {
        List<Pessoa> pessoas = new ArrayList<>();
        String sql = "SELECT id, tipo, nome, idade, altura, email, telefone, nivel_acesso FROM pessoas ORDER BY id;";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String tipo = rs.getString("tipo");
                String nome = rs.getString("nome");
                int idade = rs.getInt("idade");
                double altura = rs.getDouble("altura");

                if ("ADMINISTRADOR".equalsIgnoreCase(tipo)) {
                    String nivel = rs.getString("nivel_acesso");
                    pessoas.add(new Administrador(id, nome, idade, altura, nivel));
                } else {
                    String email = rs.getString("email");
                    String telefone = rs.getString("telefone");
                    pessoas.add(new Usuario(id, nome, idade, altura, email, telefone));
                }
            }
        }
        return pessoas;
    }

    public EspacoEsportivo inserirEspaco(EspacoEsportivo espaco) throws SQLException {
        String sql = "INSERT INTO espacos_esportivos (nome, endereco, modalidade, valor_hora, ativo) VALUES (?, ?, ?, ?, ?);";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, espaco.getNome());
            pstmt.setString(2, espaco.getEndereco());
            pstmt.setString(3, espaco.getModalidade());
            pstmt.setDouble(4, espaco.getValorHora());
            pstmt.setInt(5, espaco.isAtivo() ? 1 : 0);

            pstmt.executeUpdate();
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    espaco.setId(keys.getInt(1));
                }
            }
        }
        return espaco;
    }

    public void atualizarEspaco(EspacoEsportivo espaco) throws SQLException {
        String sql = "UPDATE espacos_esportivos SET nome = ?, endereco = ?, modalidade = ?, valor_hora = ?, ativo = ? WHERE id = ?;";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, espaco.getNome());
            pstmt.setString(2, espaco.getEndereco());
            pstmt.setString(3, espaco.getModalidade());
            pstmt.setDouble(4, espaco.getValorHora());
            pstmt.setInt(5, espaco.isAtivo() ? 1 : 0);
            pstmt.setInt(6, espaco.getId());
            pstmt.executeUpdate();
        }
    }

    public List<EspacoEsportivo> listarEspacos() throws SQLException {
        List<EspacoEsportivo> espacos = new ArrayList<>();
        String sql = "SELECT id, nome, endereco, modalidade, valor_hora, ativo FROM espacos_esportivos ORDER BY id;";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String nome = rs.getString("nome");
                String endereco = rs.getString("endereco");
                String modalidade = rs.getString("modalidade");
                double valorHora = rs.getDouble("valor_hora");
                boolean ativo = rs.getInt("ativo") == 1;

                espacos.add(new EspacoEsportivo(id, nome, endereco, modalidade, valorHora, ativo));
            }
        }
        return espacos;
    }

    public Agendamento inserirAgendamento(Agendamento agendamento) throws SQLException {
        String sql = "INSERT INTO agendamentos (data, horario, status, usuario_id, espaco_id) VALUES (?, ?, ?, ?, ?);";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, agendamento.getData().format(DateTimeFormatter.ISO_LOCAL_DATE));
            pstmt.setString(2, agendamento.getHorario().format(HORA_FMT));
            pstmt.setString(3, agendamento.getStatus());
            pstmt.setInt(4, agendamento.getUsuario().getId());
            pstmt.setInt(5, agendamento.getEspaco().getId());

            pstmt.executeUpdate();
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    agendamento.setId(keys.getInt(1));
                }
            }
        }
        return agendamento;
    }

    public void atualizarStatusAgendamento(int agendamentoId, String novoStatus) throws SQLException {
        String sql = "UPDATE agendamentos SET status = ? WHERE id = ?;";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, novoStatus);
            pstmt.setInt(2, agendamentoId);
            pstmt.executeUpdate();
        }
    }

    public List<Agendamento> listarAgendamentos(List<Pessoa> pessoas, List<EspacoEsportivo> espacos) throws SQLException {
        Map<Integer, Usuario> usuariosPorId = new HashMap<>();
        for (Pessoa p : pessoas) {
            if (p instanceof Usuario u) {
                usuariosPorId.put(u.getId(), u);
                u.getAgendamentosAssociados().clear();
            }
        }

        Map<Integer, EspacoEsportivo> espacosPorId = new HashMap<>();
        for (EspacoEsportivo e : espacos) {
            espacosPorId.put(e.getId(), e);
        }

        List<Agendamento> agendamentos = new ArrayList<>();
        String sql = "SELECT id, data, horario, status, usuario_id, espaco_id FROM agendamentos ORDER BY data, horario, id;";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("id");
                LocalDate data = LocalDate.parse(rs.getString("data"), DateTimeFormatter.ISO_LOCAL_DATE);
                LocalTime horario = LocalTime.parse(rs.getString("horario"));
                String status = rs.getString("status");
                int usuarioId = rs.getInt("usuario_id");
                int espacoId = rs.getInt("espaco_id");

                Usuario usuario = usuariosPorId.get(usuarioId);
                EspacoEsportivo espaco = espacosPorId.get(espacoId);

                Agendamento ag = new Agendamento(id, data, horario, status, usuario, espaco);
                agendamentos.add(ag);

                if (usuario != null) {
                    usuario.getAgendamentosAssociados().add(ag);
                }
            }
        }
        return agendamentos;
    }
}
