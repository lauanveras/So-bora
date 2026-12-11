
package soborasistema;

import java.util.List;

public class Usuario extends Pessoa {

    private int id;
    private String email;
    private String telefone;

    public Usuario(String nome, int idade, double altura,
                   String email, String telefone) {
        super(nome, idade, altura);
        this.email = email;
        this.telefone = telefone;
    }

    @Override
    public void apresentar() {
        System.out.println("Usuário: " + getNome()
                + " | E-mail: " + email
                + " | Tel: " + telefone);
    }

    public void consultarAgendamentos(List<Agendamento> agendamentos) {
        System.out.println("=== Agendamentos de " + getNome() + " ===");

        for (Agendamento ag : agendamentos) {
            if (ag.getUsuario() != null
                    && ag.getUsuario().getNome().equalsIgnoreCase(getNome())) {
                ag.exibirDados();
            }
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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
}
