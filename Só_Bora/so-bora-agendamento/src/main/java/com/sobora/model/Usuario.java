package com.sobora.model;

import java.util.ArrayList;
import java.util.List;

public class Usuario extends Pessoa {
    private String email;
    private String telefone;
    private List<Agendamento> agendamentosAssociados;

    public Usuario() {
        super();
        this.agendamentosAssociados = new ArrayList<>();
    }

    public Usuario(String nome, int idade, double altura, String email, String telefone) {
        super(nome, idade, altura);
        this.email = email;
        this.telefone = telefone;
        this.agendamentosAssociados = new ArrayList<>();
    }

    public Usuario(int id, String nome, int idade, double altura, String email, String telefone) {
        super(id, nome, idade, altura);
        this.email = email;
        this.telefone = telefone;
        this.agendamentosAssociados = new ArrayList<>();
    }

    @Override
    public void apresentar() {
        System.out.printf("[Usuário #%d] Olá, eu sou %s (%d anos, %.2fm) | Email: %s | Tel: %s%n",
                getId(), getNome(), getIdade(), getAltura(), email, telefone);
    }

    public void consultarAgendamentos() {
        System.out.println("=== Agendamentos de " + getNome() + " ===");
        if (agendamentosAssociados == null || agendamentosAssociados.isEmpty()) {
            System.out.println("Nenhum agendamento encontrado para este usuário.");
            return;
        }
        for (Agendamento ag : agendamentosAssociados) {
            ag.exibirDados();
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public List<Agendamento> getAgendamentosAssociados() {
        return agendamentosAssociados;
    }

    public void setAgendamentosAssociados(List<Agendamento> agendamentosAssociados) {
        this.agendamentosAssociados = agendamentosAssociados;
    }
}
