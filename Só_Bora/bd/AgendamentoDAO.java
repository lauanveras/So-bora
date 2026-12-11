package soborasistema.dao;

import soborasistema.Agendamento;
import soborasistema.Usuario;
import soborasistema.EspacoEsportivo;
import soborasistema.database.Conexao;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AgendamentoDAO {

    public int inserir(Agendamento agendamento,
                       int usuarioId, int espacoId) {

        String sql = """
                INSERT INTO agendamento
                (data, horario, status, usuario_id, espaco_id)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, agendamento.getData().toString());
            stmt.setString(2, agendamento.getHorario().toString());
            stmt.setString(3, agendamento.getStatus());
            stmt.setInt(4, usuarioId);
            stmt.setInt(5, espacoId);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    agendamento.setId(id);
                    return id;
                }
            }

            throw new SQLException("ID do agendamento não foi gerado.");

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir agendamento.", e);
        }
    }

    public List<Agendamento> listarTodos() {
        List<Agendamento> agendamentos = new ArrayList<>();

        String sql = """
                SELECT a.id, a.data, a.horario, a.status,
                       p.id AS usuario_id,
                       p.nome AS usuario_nome,
                       p.idade AS usuario_idade,
                       p.altura AS usuario_altura,
                       u.email, u.telefone,
                       e.id AS espaco_id,
                       e.nome AS espaco_nome,
                       e.endereco, e.modalidade,
                       e.valor_hora, e.ativo
                FROM agendamento a
                JOIN usuario u ON a.usuario_id = u.id
                JOIN pessoa p ON u.id = p.id
                JOIN espaco_esportivo e ON a.espaco_id = e.id
                ORDER BY a.data, a.horario
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                agendamentos.add(mapearAgendamento(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar agendamentos.", e);
        }

        return agendamentos;
    }

    public Agendamento buscarPorId(int id) {
        String sql = """
                SELECT a.id, a.data, a.horario, a.status,
                       p.id AS usuario_id,
                       p.nome AS usuario_nome,
                       p.idade AS usuario_idade,
                       p.altura AS usuario_altura,
                       u.email, u.telefone,
                       e.id AS espaco_id,
                       e.nome AS espaco_nome,
                       e.endereco, e.modalidade,
                       e.valor_hora, e.ativo
                FROM agendamento a
                JOIN usuario u ON a.usuario_id = u.id
                JOIN pessoa p ON u.id = p.id
                JOIN espaco_esportivo e ON a.espaco_id = e.id
                WHERE a.id = ?
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearAgendamento(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar agendamento.", e);
        }

        return null;
    }

    public boolean atualizar(int id, Agendamento agendamento,
                             int usuarioId, int espacoId) {

        String sql = """
                UPDATE agendamento
                SET data=?, horario=?, status=?,
                    usuario_id=?, espaco_id=?
                WHERE id=?
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, agendamento.getData().toString());
            stmt.setString(2, agendamento.getHorario().toString());
            stmt.setString(3, agendamento.getStatus());
            stmt.setInt(4, usuarioId);
            stmt.setInt(5, espacoId);
            stmt.setInt(6, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar agendamento.", e);
        }
    }

    public boolean atualizarStatus(int id, String status) {
        String sql = "UPDATE agendamento SET status=? WHERE id=?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar status.", e);
        }
    }

    public boolean excluir(int id) {
        String sql = "DELETE FROM agendamento WHERE id=?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir agendamento.", e);
        }
    }

    public boolean existeConflito(int espacoId,
                                  LocalDate data,
                                  LocalTime horario) {

        String sql = """
                SELECT COUNT(*) FROM agendamento
                WHERE espaco_id=?
                AND data=?
                AND horario=?
                AND status <> 'CANCELADO'
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, espacoId);
            stmt.setString(2, data.toString());
            stmt.setString(3, horario.toString());

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar disponibilidade.", e);
        }
    }

    private Agendamento mapearAgendamento(ResultSet rs)
            throws SQLException {

        Usuario usuario = new Usuario(
                rs.getString("usuario_nome"),
                rs.getInt("usuario_idade"),
                rs.getDouble("usuario_altura"),
                rs.getString("email"),
                rs.getString("telefone")
        );

        usuario.setId(rs.getInt("usuario_id"));

        EspacoEsportivo espaco = new EspacoEsportivo(
                rs.getInt("espaco_id"),
                rs.getString("espaco_nome"),
                rs.getString("endereco"),
                rs.getString("modalidade"),
                rs.getDouble("valor_hora")
        );

        espaco.atualizarDados(
                rs.getString("espaco_nome"),
                rs.getString("endereco"),
                rs.getString("modalidade"),
                rs.getDouble("valor_hora"),
                rs.getInt("ativo") == 1
        );

        Agendamento agendamento = new Agendamento(
                rs.getInt("id"),
                LocalDate.parse(rs.getString("data")),
                LocalTime.parse(rs.getString("horario")),
                rs.getString("status"),
                usuario,
                espaco
        );

        return agendamento;
    }
}
