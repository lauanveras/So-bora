package soborasistema;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class SistemaAgendamento {
    private List<Pessoa> pessoas;
    private List<EspacoEsportivo> espacos;
    private List<Agendamento> agendamentos;

    public SistemaAgendamento() {
        this.pessoas = new ArrayList<>();
        this.espacos = new ArrayList<>();
        this.agendamentos = new ArrayList<>();
    }

    public void cadastrarPessoa(Pessoa pessoa) {
        if (pessoa != null) {
            pessoas.add(pessoa);
        }
    }

    public void cadastrarEspaco(EspacoEsportivo espaco) {
        if (espaco != null) {
            espacos.add(espaco);
        }
    }

    public boolean consultarDisponibilidade(LocalDate data, LocalTime horario) {
        return consultarDisponibilidade(null, data, horario);
    }

    public boolean consultarDisponibilidade(Integer idEspaco, LocalDate data, LocalTime horario) {
        for (Agendamento ag : agendamentos) {
            boolean mesmoDiaEHora = ag.getData().equals(data) && ag.getHorario().equals(horario);
            boolean ativo = !"CANCELADO".equalsIgnoreCase(ag.getStatus());
            boolean mesmoEspaco = (idEspaco == null) ||
                    (ag.getEspaco() != null && ag.getEspaco().getId() == idEspaco);

            if (mesmoDiaEHora && ativo && mesmoEspaco) {
                return false;
            }
        }
        return true;
    }

    public boolean realizarAgendamento(Agendamento agendamento) {
        if (agendamento == null || agendamento.getData() == null || agendamento.getHorario() == null) {
            return false;
        }
        Integer idEspaco = (agendamento.getEspaco() != null) ? agendamento.getEspaco().getId() : null;
        if (!consultarDisponibilidade(idEspaco, agendamento.getData(), agendamento.getHorario())) {
            return false;
        }
        agendamento.setStatus("PENDENTE");
        agendamentos.add(agendamento);
        return true;
    }

    public boolean cancelarAgendamento(int id) {
        for (Agendamento ag : agendamentos) {
            if (ag.getId() == id) {
                ag.cancelar();
                return true;
            }
        }
        return false;
    }

    public void listarAgendamentos() {
        if (agendamentos.isEmpty()) {
            System.out.println("Nenhum agendamento registrado.");
            return;
        }
        for (Agendamento ag : agendamentos) {
            ag.exibirDados();
        }
    }

    public List<Pessoa> getPessoas() { return pessoas; }
    public List<EspacoEsportivo> getEspacos() { return espacos; }
    public List<Agendamento> getAgendamentos() { return agendamentos; }
}