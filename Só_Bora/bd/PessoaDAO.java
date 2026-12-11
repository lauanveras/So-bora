package soborasistema.dao;

import soborasistema.Pessoa;
import soborasistema.database.Conexao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PessoaDAO {

    public int inserir(Pessoa pessoa) {
        String sql = "INSERT INTO pessoa (nome, idade, altura) VALUES (?, ?, ?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, pessoa.getNome());
            stmt.setInt(2, pessoa.getIdade());
            stmt.setDouble(3, pessoa.getAltura());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

            throw new SQLException("ID da pessoa não foi gerado.");

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir pessoa.", e);
        }
    }

    public List<Pessoa> listarTodos() {
        List<Pessoa> pessoas = new ArrayList<>();
        String sql = "SELECT * FROM pessoa";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                pessoas.add(new Pessoa(
                        rs.getString("nome"),
                        rs.getInt("idade"),
                        rs.getDouble("altura")
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar pessoas.", e);
        }

        return pessoas;
    }

    public Pessoa buscarPorId(int id) {
        String sql = "SELECT * FROM pessoa WHERE id = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Pessoa(
                            rs.getString("nome"),
                            rs.getInt("idade"),
                            rs.getDouble("altura")
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar pessoa.", e);
        }

        return null;
    }

    public boolean atualizar(int id, Pessoa pessoa) {
        String sql = "UPDATE pessoa SET nome=?, idade=?, altura=? WHERE id=?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pessoa.getNome());
            stmt.setInt(2, pessoa.getIdade());
            stmt.setDouble(3, pessoa.getAltura());
            stmt.setInt(4, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar pessoa.", e);
        }
    }

    public boolean excluir(int id) {
        String sql = "DELETE FROM pessoa WHERE id=?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir pessoa.", e);
        }
    }
}
