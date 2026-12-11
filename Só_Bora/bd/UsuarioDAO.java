package soborasistema.dao;

import soborasistema.Usuario;
import soborasistema.database.Conexao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public int inserir(Usuario usuario) {
        String sqlPessoa =
                "INSERT INTO pessoa (nome, idade, altura) VALUES (?, ?, ?)";

        String sqlUsuario =
                "INSERT INTO usuario (id, email, telefone) VALUES (?, ?, ?)";

        try (Connection conn = Conexao.conectar()) {
            conn.setAutoCommit(false);

            try {
                int id;

                try (PreparedStatement stmt = conn.prepareStatement(
                        sqlPessoa, Statement.RETURN_GENERATED_KEYS)) {

                    stmt.setString(1, usuario.getNome());
                    stmt.setInt(2, usuario.getIdade());
                    stmt.setDouble(3, usuario.getAltura());
                    stmt.executeUpdate();

                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("ID não gerado.");
                        }
                        id = rs.getInt(1);
                    }
                }

                try (PreparedStatement stmt = conn.prepareStatement(sqlUsuario)) {
                    stmt.setInt(1, id);
                    stmt.setString(2, usuario.getEmail());
                    stmt.setString(3, usuario.getTelefone());
                    stmt.executeUpdate();
                }

                conn.commit();
                usuario.setId(id);
                return id;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir usuário.", e);
        }
    }

    public List<Usuario> listarTodos() {
        List<Usuario> usuarios = new ArrayList<>();

        String sql = """
                SELECT p.id, p.nome, p.idade, p.altura,
                       u.email, u.telefone
                FROM pessoa p
                JOIN usuario u ON p.id = u.id
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                usuarios.add(mapearUsuario(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar usuários.", e);
        }

        return usuarios;
    }

    public Usuario buscarPorId(int id) {
        String sql = """
                SELECT p.id, p.nome, p.idade, p.altura,
                       u.email, u.telefone
                FROM pessoa p
                JOIN usuario u ON p.id = u.id
                WHERE p.id = ?
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar usuário.", e);
        }

        return null;
    }

    public boolean atualizar(int id, Usuario usuario) {
        String sqlPessoa =
                "UPDATE pessoa SET nome=?, idade=?, altura=? WHERE id=?";

        String sqlUsuario =
                "UPDATE usuario SET email=?, telefone=? WHERE id=?";

        try (Connection conn = Conexao.conectar()) {
            conn.setAutoCommit(false);

            try {
                int alterados;

                try (PreparedStatement stmt = conn.prepareStatement(sqlPessoa)) {
                    stmt.setString(1, usuario.getNome());
                    stmt.setInt(2, usuario.getIdade());
                    stmt.setDouble(3, usuario.getAltura());
                    stmt.setInt(4, id);
                    alterados = stmt.executeUpdate();
                }

                if (alterados == 0) {
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement stmt = conn.prepareStatement(sqlUsuario)) {
                    stmt.setString(1, usuario.getEmail());
                    stmt.setString(2, usuario.getTelefone());
                    stmt.setInt(3, id);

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
            throw new RuntimeException("Erro ao atualizar usuário.", e);
        }
    }

    public boolean excluir(int id) {
        String sql = "DELETE FROM pessoa WHERE id=?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir usuário.", e);
        }
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario(
                rs.getString("nome"),
                rs.getInt("idade"),
                rs.getDouble("altura"),
                rs.getString("email"),
                rs.getString("telefone")
        );

        usuario.setId(rs.getInt("id"));
        return usuario;
    }
}
