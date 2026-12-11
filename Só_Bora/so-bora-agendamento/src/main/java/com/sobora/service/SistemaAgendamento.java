package com.sobora.service;

import com.sobora.model.Administrador;
import com.sobora.model.Agendamento;
import com.sobora.model.EspacoEsportivo;
import com.sobora.model.Pessoa;
import com.sobora.model.Usuario;
import com.sobora.repository.DatabaseManager;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class SistemaAgendamento {
    private List<Pessoa> pessoas;
    private List<EspacoEsportivo> espacos;
    private List<Agendamento> agendamentos;
    private final DatabaseManager dbManager;

    public SistemaAgendamento() {
        this(new DatabaseManager());
    }

    public SistemaAgendamento(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        this.pessoas = new ArrayList<>();
        this.espacos = new ArrayList<>();
        this.agendamentos = new ArrayList<>();
        sincronizarComBanco();
    }

    public final void sincronizarComBanco() {
        try {
            this.pessoas = dbManager.listarPessoas();
            this.espacos = dbManager.listarEspacos();
            this.agendamentos = dbManager.listarAgendamentos(this.pessoas, this.espacos);
        } catch (SQLException e) {
            System.err.println("Erro ao sincronizar dados com o SQLite: " + e.getMessage());
        }
    }

    public void cadastrarPessoa(Pessoa pessoa) {
        if (pessoa == null) {
            System.out.println("Pessoa inválida.");
            return;
        }
        try {
            dbManager.inserirPessoa(pessoa);
            sincronizarComBanco();
            System.out.println("Pessoa cadastrada com sucesso! ID: " + pessoa.getId());
        } catch (SQLException e) {
            System.err.println("Erro ao cadastrar pessoa no banco: " + e.getMessage());
        }
    }

    public void cadastrarEspaco(EspacoEsportivo espaco) {
        if (espaco == null) {
            System.out.println("Espaço esportivo inválido.");
            return;
        }
        try {
            dbManager.inserirEspaco(espaco);
            sincronizarComBanco();
            System.out.println("Espaço esportivo cadastrado com sucesso! ID: " + espaco.getId());
        } catch (SQLException e) {
            System.err.println("Erro ao cadastrar espaço esportivo no banco: " + e.getMessage());
        }
    }

    public boolean atualizarEspaco(int espacoId, String nome, String endereco, String modalidade, double valorHora, boolean ativo) {
        EspacoEsportivo espaco = buscarEspacoPorId(espacoId);
        if (espaco == null) {
            System.out.println("Espaço esportivo não encontrado.");
            return false;
        }
        espaco.atualizarDados(nome, endereco, modalidade, valorHora, ativo);
        try {
            dbManager.atualizarEspaco(espaco);
            sincronizarComBanco();
            System.out.println("Espaço esportivo atualizado com sucesso.");
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar espaço esportivo: " + e.getMessage());
            return false;
        }
    }

    public boolean consultarDisponibilidade(LocalDate data, LocalTime horario) {
        if (data == null || horario == null) {
            return false;
        }
        for (EspacoEsportivo espaco : espacos) {
            if (espaco.isAtivo() && consultarDisponibilidade(espaco.getId(), data, horario)) {
                return true;
            }
        }
        return false;
    }

    public boolean consultarDisponibilidade(int espacoId, LocalDate data, LocalTime horario) {
        EspacoEsportivo espaco = buscarEspacoPorId(espacoId);
        if (espaco == null || !espaco.isAtivo() || data == null || horario == null) {
            return false;
        }
        for (Agendamento ag : agendamentos) {
            if (ag.getEspaco() != null
                    && ag.getEspaco().getId() == espacoId
                    && data.equals(ag.getData())
                    && horario.equals(ag.getHorario())
                    && ag.isAtivoOuConfirmado()) {
                return false;
            }
        }
        return true;
    }

    public boolean realizarAgendamento(Agendamento agendamento) {
        if (agendamento == null || agendamento.getUsuario() == null || agendamento.getEspaco() == null
                || agendamento.getData() == null || agendamento.getHorario() == null) {
            System.out.println("Dados do agendamento incompletos.");
            return false;
        }

        EspacoEsportivo espacoReal = buscarEspacoPorId(agendamento.getEspaco().getId());
        if (espacoReal == null) {
            System.out.println("Espaço esportivo não encontrado.");
            return false;
        }

        if (!espacoReal.isAtivo()) {
            System.out.println("Este espaço esportivo está INATIVO e não pode receber agendamentos.");
            return false;
        }

        Usuario usuarioReal = buscarUsuarioPorId(agendamento.getUsuario().getId());
        if (usuarioReal == null) {
            System.out.println("Usuário não encontrado.");
            return false;
        }

        if (!consultarDisponibilidade(espacoReal.getId(), agendamento.getData(), agendamento.getHorario())) {
            System.out.println("Já existe um agendamento ativo/confirmado para este espaço nessa data e horário.");
            return false;
        }

        agendamento.setUsuario(usuarioReal);
        agendamento.setEspaco(espacoReal);
        if (agendamento.getStatus() == null || agendamento.getStatus().isBlank()) {
            agendamento.setStatus(Agendamento.STATUS_PENDENTE);
        }

        try {
            dbManager.inserirAgendamento(agendamento);
            sincronizarComBanco();
            System.out.println("Agendamento realizado com sucesso! ID: " + agendamento.getId());
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao salvar agendamento no SQLite: " + e.getMessage());
            return false;
        }
    }

    public boolean confirmarAgendamento(int id) {
        Agendamento ag = buscarAgendamentoPorId(id);
        if (ag == null) {
            System.out.println("Agendamento não encontrado.");
            return false;
        }
        if (Agendamento.STATUS_CANCELADO.equalsIgnoreCase(ag.getStatus())) {
            System.out.println("Não é possível confirmar um agendamento cancelado.");
            return false;
        }
        ag.confirmar();
        try {
            dbManager.atualizarStatusAgendamento(ag.getId(), ag.getStatus());
            sincronizarComBanco();
            System.out.println("Agendamento #" + id + " confirmado com sucesso.");
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao confirmar agendamento no SQLite: " + e.getMessage());
            return false;
        }
    }

    public boolean cancelarAgendamento(int id) {
        Agendamento ag = buscarAgendamentoPorId(id);
        if (ag == null) {
            System.out.println("Agendamento não encontrado.");
            return false;
        }
        ag.cancelar();
        try {
            dbManager.atualizarStatusAgendamento(ag.getId(), ag.getStatus());
            sincronizarComBanco();
            System.out.println("Agendamento #" + id + " cancelado com sucesso.");
            return true;
        } catch (SQLException e) {
            System.err.println("Erro ao cancelar agendamento no SQLite: " + e.getMessage());
            return false;
        }
    }

    public void listarAgendamentos() {
        System.out.println("=== LISTA DE AGENDAMENTOS ===");
        if (agendamentos.isEmpty()) {
            System.out.println("Nenhum agendamento registrado.");
            return;
        }
        for (Agendamento ag : agendamentos) {
            ag.exibirDados();
        }
    }

    public void listarPessoas() {
        System.out.println("=== PESSOAS CADASTRADAS ===");
        if (pessoas.isEmpty()) {
            System.out.println("Nenhuma pessoa cadastrada.");
            return;
        }
        for (Pessoa p : pessoas) {
            p.apresentar();
        }
    }

    public void listarEspacos() {
        System.out.println("=== ESPAÇOS ESPORTIVOS ===");
        if (espacos.isEmpty()) {
            System.out.println("Nenhum espaço esportivo cadastrado.");
            return;
        }
        for (EspacoEsportivo esp : espacos) {
            esp.exibirDados();
        }
    }

    public List<Usuario> getUsuarios() {
        List<Usuario> usuarios = new ArrayList<>();
        for (Pessoa p : pessoas) {
            if (p instanceof Usuario u) {
                usuarios.add(u);
            }
        }
        return usuarios;
    }

    public List<Administrador> getAdministradores() {
        List<Administrador> admins = new ArrayList<>();
        for (Pessoa p : pessoas) {
            if (p instanceof Administrador a) {
                admins.add(a);
            }
        }
        return admins;
    }

    public Usuario buscarUsuarioPorId(int id) {
        for (Pessoa p : pessoas) {
            if (p instanceof Usuario u && u.getId() == id) {
                return u;
            }
        }
        return null;
    }

    public EspacoEsportivo buscarEspacoPorId(int id) {
        for (EspacoEsportivo esp : espacos) {
            if (esp.getId() == id) {
                return esp;
            }
        }
        return null;
    }

    public Agendamento buscarAgendamentoPorId(int id) {
        for (Agendamento ag : agendamentos) {
            if (ag.getId() == id) {
                return ag;
            }
        }
        return null;
    }

    public List<Pessoa> getPessoas() {
        return pessoas;
    }

    public List<EspacoEsportivo> getEspacos() {
        return espacos;
    }

    public List<Agendamento> getAgendamentos() {
        return agendamentos;
    }
}
