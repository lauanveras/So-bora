package com.sobora.model;

public class EspacoEsportivo {
    private int id;
    private String nome;
    private String endereco;
    private String modalidade;
    private double valorHora;
    private boolean ativo;

    public EspacoEsportivo() {
        this.ativo = true;
    }

    public EspacoEsportivo(int id, String nome, String endereco, String modalidade, double valorHora) {
        this.id = id;
        this.nome = nome;
        this.endereco = endereco;
        this.modalidade = modalidade;
        this.valorHora = valorHora;
        this.ativo = true;
    }

    public EspacoEsportivo(int id, String nome, String endereco, String modalidade, double valorHora, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.endereco = endereco;
        this.modalidade = modalidade;
        this.valorHora = valorHora;
        this.ativo = ativo;
    }

    public void exibirDados() {
        System.out.printf("Espaço #%d | %s | Modalidade: %s | Endereço: %s | Valor/h: R$ %.2f | Status: %s%n",
                id, nome, modalidade, endereco, valorHora, ativo ? "ATIVO" : "INATIVO");
    }

    public void atualizarDados(String nome, String endereco, String modalidade, double valorHora, boolean ativo) {
        this.nome = nome;
        this.endereco = endereco;
        this.modalidade = modalidade;
        this.valorHora = valorHora;
        this.ativo = ativo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getModalidade() {
        return modalidade;
    }

    public void setModalidade(String modalidade) {
        this.modalidade = modalidade;
    }

    public double getValorHora() {
        return valorHora;
    }

    public void setValorHora(double valorHora) {
        this.valorHora = valorHora;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
