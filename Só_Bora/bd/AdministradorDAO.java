package soborasistema.dao;

import soborasistema.Administrador;
import soborasistema.database.Conexao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdministradorDAO {

    public int inserir(Administrador administrador) {
        String sqlPessoa =
                "INSERT INTO pessoa (nome, idade, altura) VALUES (?, ?, ?)";

        String sqlAdministrador =
                "INSERT INTO administrador (id, nivel_acesso) VALUES (?, ?)";

        try (Connection conn = Conexao.conectar()) {
            conn.setAutoCommit(false);

            try {
                int id;

                try (PreparedStatement stmt = conn.prepareStatement(
                        sqlPessoa, Statement.RETURN_GENERATED_KEYS)) {

                    stmt.setString(1, administrador.getNome());
                    stmt.setInt(2, administrador.getIdade());
                    stmt.setDouble(3, administrador.getAltura());
                    stmt.executeUpdate();

                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("ID não gerado.");
                        }
                        id = rs.getInt(1);
                    }
                }

                try (PreparedStatement stmt = conn.prepareStatement(sqlAdministrador)) {
                    stmt.setInt(1, id);
                    stmt.setString(2, administrador.getNivelAcesso());
                    stmt.executeUpdate();
                }

                conn.commit();
                administrador.setId(id);
                return id;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir administrador.", e);
        }
    }

    public List<Administrador> listarTodos() {
        List<Administrador> administradores = new ArrayList<>();

        String sql = """
                SELECT p.id, p.nome, p.idade, p.altura,
                       a.nivel_acesso
                FROM pessoa p
                JOIN administrador a ON p.id = a.id
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                administradores.add(mapearAdministrador(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar administradores.", e);
        }

        return administradores;
    }

    public Administrador buscarPorId(int id) {
        String sql = """
                SELECT p.id, p.nome, p.idade, p.altura,
                       a.nivel_acesso
                FROM pessoa p
                JOIN administrador a ON p.id = a.id
                WHERE p.id = ?
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearAdministrador(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar administrador.", e);
        }

        return null;
    }

    public boolean atualizar(int id, Administrador administrador) {
        String sqlPessoa =
                "UPDATE pessoa SET nome=?, idade=?, altura=? WHERE id=?";

        String sqlAdministrador =
                "UPDATE administrador SET nivel_acesso=? WHERE id=?";

        try (Connection conn = Conexao.conectar()) {
            conn.setAutoCommit(false);

            try {
                int alterados;

                try (PreparedStatement stmt = conn.prepareStatement(sqlPessoa)) {
                    stmt.setString(1, administrador.getNome());
                    stmt.setInt(2, administrador.getIdade());
                    stmt.setDouble(3, administrador.getAltura());
                    stmt.setInt(4, id);
                    alterados = stmt.executeUpdate();
                }

                if (alterados == 0) {
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement stmt = conn.prepareStatement(sqlAdministrador)) {
                    stmt.setString(1, administrador.getNivelAcesso());
                    stmt.setInt(2, id);

                    if (stmt.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar administrador.", e);
        }
    }

    public boolean excluir(int id) {
        String sql = "DELETE FROM pessoa WHERE id=?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir administrador.", e);
        }
    }

    private Administrador mapearAdministrador(ResultSet rs)
            throws SQLException {

        Administrador administrador = new Administrador(
                rs.getString("nome"),
                rs.getInt("idade"),
                rs.getDouble("altura"),
                rs.getString("nivel_acesso")
        );

        administrador.setId(rs.getInt("id"));
        return administrador;
    }
}
