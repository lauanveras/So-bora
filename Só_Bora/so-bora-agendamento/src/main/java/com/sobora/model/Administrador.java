package com.sobora.model;

public class Administrador extends Pessoa {
    private String nivelAcesso;

    public Administrador() {
        super();
    }

    public Administrador(String nome, int idade, double altura, String nivelAcesso) {
        super(nome, idade, altura);
        this.nivelAcesso = nivelAcesso;
    }

    public Administrador(int id, String nome, int idade, double altura, String nivelAcesso) {
        super(id, nome, idade, altura);
        this.nivelAcesso = nivelAcesso;
    }

    @Override
    public void apresentar() {
        System.out.printf("[Administrador #%d] %s (%d anos, %.2fm) | Nível de Acesso: %s%n",
                getId(), getNome(), getIdade(), getAltura(), nivelAcesso);
    }

    public void gerenciarEspacos() {
        System.out.printf("Administrador %s (Nível: %s) gerenciando espaços esportivos.%n",
                getNome(), nivelAcesso);
    }

    public void gerenciarAgendamentos() {
        System.out.printf("Administrador %s (Nível: %s) gerenciando agendamentos.%n",
                getNome(), nivelAcesso);
    }

    public String getNivelAcesso() {
        return nivelAcesso;
    }

    public void setNivelAcesso(String nivelAcesso) {
        this.nivelAcesso = nivelAcesso;
    }
}
