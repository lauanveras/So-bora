package soborasistema;

import java.time.LocalDate;
import java.time.LocalTime;

public class Agendamento {

    private int id;
    private LocalDate data;
    private LocalTime horario;
    private String status;
    private Usuario usuario;
    private EspacoEsportivo espaco;

    public Agendamento(int id, LocalDate data,
                       LocalTime horario, String status) {
        this.id = id;
        this.data = data;
        this.horario = horario;
        this.status = status;
    }

    public Agendamento(int id, LocalDate data, LocalTime horario,
                       String status, Usuario usuario,
                       EspacoEsportivo espaco) {
        this(id, data, horario, status);
        this.usuario = usuario;
        this.espaco = espaco;
    }

    public void confirmar() {
        this.status = "CONFIRMADO";
    }

    public void cancelar() {
        this.status = "CANCELADO";
    }

    public void exibirDados() {
        String nomeEspaco = espaco != null
                ? espaco.getNome() : "Espaço não informado";

        String nomeUsuario = usuario != null
                ? usuario.getNome() : "Usuário não informado";

        System.out.printf(
                "Agendamento #%d | %s | %s às %s | %s | Status: %s%n",
                id, nomeEspaco, data, horario, nomeUsuario, status
        );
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

    public LocalTime getHorario() {
        return horario;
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

    public EspacoEsportivo getEspaco() {
        return espaco;
    }
}
