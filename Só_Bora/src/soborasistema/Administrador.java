package soborasistema;

public class Administrador extends Pessoa {
    private String nivelAcesso;

    public Administrador(String nome, int idade, double altura, String nivelAcesso) {
        super(nome, idade, altura);
        this.nivelAcesso = nivelAcesso;
    }

    @Override
    public void apresentar() {
        System.out.println("Administrador: " + getNome() + " | Nível de Acesso: " + nivelAcesso);
    }

    public void gerenciarEspacos(SistemaAgendamento sistema, EspacoEsportivo espaco) {
        sistema.cadastrarEspaco(espaco);
        System.out.println("Espaço gerenciado por " + getNome() + ": " + espaco.getNome());
    }

    public void gerenciarAgendamentos(SistemaAgendamento sistema, int idAgendamento, boolean confirmar) {
        for (Agendamento ag : sistema.getAgendamentos()) {
            if (ag.getId() == idAgendamento) {
                if (confirmar) {
                    ag.confirmar();
                } else {
                    ag.cancelar();
                }
                return;
            }
        }
        System.out.println("Agendamento #" + idAgendamento + " não encontrado.");
    }

    public String getNivelAcesso() {
        return nivelAcesso;
    }

    public void setNivelAcesso(String nivelAcesso) {
        this.nivelAcesso = nivelAcesso;
    }
}