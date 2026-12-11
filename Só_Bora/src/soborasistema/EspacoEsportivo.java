package soborasistema;

public class EspacoEsportivo {

    private int id;
    private String nome;
    private String endereco;
    private String modalidade;
    private double valorHora;
    private boolean ativo;

    public EspacoEsportivo(int id, String nome, String endereco,
                           String modalidade, double valorHora) {
        this.id = id;
        this.nome = nome;
        this.endereco = endereco;
        this.modalidade = modalidade;
        this.valorHora = valorHora;
        this.ativo = true;
    }

    public void exibirDados() {
        System.out.printf(
                "[%d] %s (%s) - R$ %.2f/h - %s | Local: %s%n",
                id, nome, modalidade, valorHora,
                ativo ? "Ativo" : "Inativo", endereco
        );
    }

    public void atualizarDados(String nome, String endereco,
                               String modalidade, double valorHora,
                               boolean ativo) {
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

    public String getEndereco() {
        return endereco;
    }

    public String getModalidade() {
        return modalidade;
    }

    public double getValorHora() {
        return valorHora;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
