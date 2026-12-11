package soborasistema;

public class Administrador extends Pessoa {

    private int id;
    private String nivelAcesso;

    public Administrador(String nome, int idade, double altura,
                         String nivelAcesso) {
        super(nome, idade, altura);
        this.nivelAcesso = nivelAcesso;
    }

    @Override
    public void apresentar() {
        System.out.println("Administrador: " + getNome()
                + " | Nível de Acesso: " + nivelAcesso);
    }

    public void gerenciarEspacos(SistemaAgendamento sistema,
                                 EspacoEsportivo espaco) {
        int idGerado = sistema.cadastrarEspaco(espaco);

        System.out.println("Espaço gerenciado por " + getNome()
                + ": " + espaco.getNome()
                + " | ID: " + idGerado);
    }

    public void gerenciarAgendamentos(SistemaAgendamento sistema,
                                      int idAgendamento,
                                      boolean confirmar) {
        boolean atualizado;

        if (confirmar) {
            atualizado = sistema.atualizarStatus(
                    idAgendamento, "CONFIRMADO");
        } else {
            atualizado = sistema.atualizarStatus(
                    idAgendamento, "CANCELADO");
        }

        if (atualizado) {
            System.out.println("Agendamento atualizado com sucesso.");
        } else {
            System.out.println("Agendamento não encontrado.");
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNivelAcesso() {
        return nivelAcesso;
    }

    public void setNivelAcesso(String nivelAcesso) {
        this.nivelAcesso = nivelAcesso;
    }
}
