package soborasistema;

import soborasistema.dao.UsuarioDAO;
import soborasistema.dao.AdministradorDAO;
import soborasistema.dao.EspacoEsportivoDAO;
import soborasistema.dao.AgendamentoDAO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class SistemaAgendamento {

    private UsuarioDAO usuarioDAO;
    private AdministradorDAO administradorDAO;
    private EspacoEsportivoDAO espacoDAO;
    private AgendamentoDAO agendamentoDAO;

    public SistemaAgendamento() {
        usuarioDAO = new UsuarioDAO();
        administradorDAO = new AdministradorDAO();
        espacoDAO = new EspacoEsportivoDAO();
        agendamentoDAO = new AgendamentoDAO();
    }

    // CADASTRAR PESSOA
    public void cadastrarPessoa(Pessoa pessoa) {
        if (pessoa instanceof Usuario) {
            usuarioDAO.inserir((Usuario) pessoa);

        } else if (pessoa instanceof Administrador) {
            administradorDAO.inserir((Administrador) pessoa);

        } else {
            throw new IllegalArgumentException(
                    "Tipo de pessoa não reconhecido."
            );
        }
    }

    // CADASTRAR ESPAÇO
    public int cadastrarEspaco(EspacoEsportivo espaco) {
        if (espaco == null) {
            throw new IllegalArgumentException("Espaço inválido.");
        }

        return espacoDAO.inserir(espaco);
    }

    // CONSULTAR DISPONIBILIDADE
    public boolean consultarDisponibilidade(
            int idEspaco, LocalDate data, LocalTime horario) {

        EspacoEsportivo espaco = espacoDAO.buscarPorId(idEspaco);

        if (espaco == null || !espaco.isAtivo()) {
            return false;
        }

        if (data == null || horario == null) {
            return false;
        }

        if (data.isBefore(LocalDate.now())) {
            return false;
        }

        return !agendamentoDAO.existeConflito(
                idEspaco, data, horario
        );
    }

    // REALIZAR AGENDAMENTO
    public boolean realizarAgendamento(Agendamento agendamento) {

        if (agendamento == null
                || agendamento.getData() == null
                || agendamento.getHorario() == null
                || agendamento.getUsuario() == null
                || agendamento.getEspaco() == null) {
            return false;
        }

        int usuarioId = agendamento.getUsuario().getId();
        int espacoId = agendamento.getEspaco().getId();

        Usuario usuario = usuarioDAO.buscarPorId(usuarioId);
        EspacoEsportivo espaco = espacoDAO.buscarPorId(espacoId);

        if (usuario == null || espaco == null) {
            return false;
        }

        if (!consultarDisponibilidade(
                espacoId, agendamento.getData(), agendamento.getHorario())) {
            return false;
        }

        agendamento.setStatus("PENDENTE");

        agendamentoDAO.inserir(
                agendamento, usuarioId, espacoId
        );

        return true;
    }

    // CANCELAR AGENDAMENTO
    public boolean cancelarAgendamento(int id) {
        return agendamentoDAO.atualizarStatus(id, "CANCELADO");
    }

    // ATUALIZAR STATUS
    public boolean atualizarStatus(int id, String status) {
        if (status == null) {
            return false;
        }

        if (!status.equals("PENDENTE")
                && !status.equals("CONFIRMADO")
                && !status.equals("CANCELADO")) {
            return false;
        }

        return agendamentoDAO.atualizarStatus(id, status);
    }

    // LISTAR AGENDAMENTOS
    public void listarAgendamentos() {
        List<Agendamento> agendamentos = agendamentoDAO.listarTodos();

        if (agendamentos.isEmpty()) {
            System.out.println("Nenhum agendamento registrado.");
            return;
        }

        for (Agendamento ag : agendamentos) {
            ag.exibirDados();
        }
    }

    // CONSULTAR LISTAS
    public List<Pessoa> getPessoas() {
        List<Pessoa> pessoas = new ArrayList<>();

        pessoas.addAll(usuarioDAO.listarTodos());
        pessoas.addAll(administradorDAO.listarTodos());

        return pessoas;
    }

    public List<EspacoEsportivo> getEspacos() {
        return espacoDAO.listarTodos();
    }

    public List<Agendamento> getAgendamentos() {
        return agendamentoDAO.listarTodos();
    }
}
