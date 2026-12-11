package soborasistema.dao;

import soborasistema.EspacoEsportivo;
import soborasistema.database.Conexao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EspacoEsportivoDAO {

    public int inserir(EspacoEsportivo espaco) {
        String sql = """
                INSERT INTO espaco_esportivo
                (nome, endereco, modalidade, valor_hora, ativo)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, espaco.getNome());
            stmt.setString(2, espaco.getEndereco());
            stmt.setString(3, espaco.getModalidade());
            stmt.setDouble(4, espaco.getValorHora());
            stmt.setInt(5, espaco.isAtivo() ? 1 : 0);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    espaco.setId(id);
                    return id;
                }
            }

            throw new SQLException("ID do espaço não foi gerado.");

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir espaço.", e);
        }
    }

    public List<EspacoEsportivo> listarTodos() {
        List<EspacoEsportivo> espacos = new ArrayList<>();
        String sql = "SELECT * FROM espaco_esportivo";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                espacos.add(mapearEspaco(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar espaços.", e);
        }

        return espacos;
    }

    public EspacoEsportivo buscarPorId(int id) {
        String sql = "SELECT * FROM espaco_esportivo WHERE id=?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearEspaco(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar espaço.", e);
        }

        return null;
    }

    public boolean atualizar(int id, EspacoEsportivo espaco) {
        String sql = """
                UPDATE espaco_esportivo
                SET nome=?, endereco=?, modalidade=?,
                    valor_hora=?, ativo=?
                WHERE id=?
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, espaco.getNome());
            stmt.setString(2, espaco.getEndereco());
            stmt.setString(3, espaco.getModalidade());
            stmt.setDouble(4, espaco.getValorHora());
            stmt.setInt(5, espaco.isAtivo() ? 1 : 0);
            stmt.setInt(6, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar espaço.", e);
        }
    }

    public boolean excluir(int id) {
        String sql = "DELETE FROM espaco_esportivo WHERE id=?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Não foi possível excluir o espaço. Verifique se existem agendamentos vinculados.",
                    e
            );
        }
    }

    private EspacoEsportivo mapearEspaco(ResultSet rs)
            throws SQLException {

        EspacoEsportivo espaco = new EspacoEsportivo(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("endereco"),
                rs.getString("modalidade"),
                rs.getDouble("valor_hora")
        );

        espaco.atualizarDados(
                rs.getString("nome"),
                rs.getString("endereco"),
                rs.getString("modalidade"),
                rs.getDouble("valor_hora"),
                rs.getInt("ativo") == 1
        );

        return espaco;
    }
}
