package com.sobora.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Agendamento {
    public static final String STATUS_PENDENTE = "PENDENTE";
    public static final String STATUS_CONFIRMADO = "CONFIRMADO";
    public static final String STATUS_CANCELADO = "CANCELADO";

    private static final DateTimeFormatter DATA_FMT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private int id;
    private LocalDate data;
    private LocalTime horario;
    private String status;
    private Usuario usuario;
    private EspacoEsportivo espaco;

    public Agendamento() {
        this.status = STATUS_PENDENTE;
    }

    public Agendamento(int id, LocalDate data, LocalTime horario, String status) {
        this.id = id;
        this.data = data;
        this.horario = horario;
        this.status = (status != null && !status.isBlank()) ? status.toUpperCase() : STATUS_PENDENTE;
    }

    public Agendamento(int id, LocalDate data, LocalTime horario, String status, Usuario usuario, EspacoEsportivo espaco) {
        this(id, data, horario, status);
        this.usuario = usuario;
        this.espaco = espaco;
    }

    public void confirmar() {
        if (!STATUS_CANCELADO.equalsIgnoreCase(this.status)) {
            this.status = STATUS_CONFIRMADO;
        }
    }

    public void cancelar() {
        this.status = STATUS_CANCELADO;
    }

    public boolean isAtivoOuConfirmado() {
        return STATUS_PENDENTE.equalsIgnoreCase(this.status) || STATUS_CONFIRMADO.equalsIgnoreCase(this.status);
    }

    public void exibirDados() {
        String nomeUsuario = (usuario != null) ? usuario.getNome() : "Não informado";
        String nomeEspaco = (espaco != null) ? espaco.getNome() : "Não informado";
        String dataStr = (data != null) ? data.format(DATA_FMT) : "N/A";
        String horaStr = (horario != null) ? horario.format(HORA_FMT) : "N/A";

        System.out.printf("Agendamento #%d | Data: %s | Horário: %s | Status: %s | Usuário: %s | Espaço: %s%n",
                id, dataStr, horaStr, status, nomeUsuario, nomeEspaco);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public void setHorario(LocalTime horario) {
        this.horario = horario;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public EspacoEsportivo getEspaco() {
        return espaco;
    }

    public void setEspaco(EspacoEsportivo espaco) {
        this.espaco = espaco;
    }
}
