package com.sobora.app;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import com.sobora.model.Administrador;
import com.sobora.model.Agendamento;
import com.sobora.model.EspacoEsportivo;
import com.sobora.model.Usuario;
import com.sobora.service.SistemaAgendamento;

public class Main {
    private static final DateTimeFormatter DATA_FMT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        SistemaAgendamento sistema = new SistemaAgendamento();

        System.out.println("====================================================");
        System.out.println("   SO BORA! - Sistema de Agendamento Esportivo");
        System.out.println("   Banco de Dados: SQLite (sobora.db)");
        System.out.println("====================================================");

        boolean executando = true;
        while (executando) {
            exibirMenu();
            int opcao = lerInteiro(scanner, "Escolha uma opção: ");

            switch (opcao) {
                case 1 -> cadastrarUsuario(scanner, sistema);
                case 2 -> cadastrarAdministrador(scanner, sistema);
                case 3 -> sistema.listarPessoas();
                case 4 -> cadastrarEspaco(scanner, sistema);
                case 5 -> atualizarEspaco(scanner, sistema);
                case 6 -> sistema.listarEspacos();
                case 7 -> criarAgendamento(scanner, sistema);
                case 8 -> confirmarAgendamento(scanner, sistema);
                case 9 -> cancelarAgendamento(scanner, sistema);
                case 10 -> sistema.listarAgendamentos();
                case 11 -> verificarDisponibilidade(scanner, sistema);
                case 12 -> consultarAgendamentosUsuario(scanner, sistema);
                case 0 -> {
                    executando = false;
                    System.out.println("Encerrando o sistema SO BORA!. Até logo!");
                }
                default -> System.out.println("Opção inválida. Tente novamente.");
            }
        }

        scanner.close();
    }

    private static void exibirMenu() {
        System.out.println("--- MENU PRINCIPAL ---");
        System.out.println("1. Cadastrar Usuário");
        System.out.println("2. Cadastrar Administrador");
        System.out.println("3. Listar Pessoas");
        System.out.println("4. Cadastrar Espaço Esportivo");
        System.out.println("5. Atualizar Espaço Esportivo");
        System.out.println("6. Listar Espaços Esportivos");
        System.out.println("7. Realizar Agendamento");
        System.out.println("8. Confirmar Agendamento");
        System.out.println("9. Cancelar Agendamento");
        System.out.println("10. Listar Todos os Agendamentos");
        System.out.println("11. Consultar Disponibilidade (Data / Horário)");
        System.out.println("12. Consultar Agendamentos de um Usuário");
        System.out.println("0. Sair");
    }

    private static void cadastrarUsuario(Scanner scanner, SistemaAgendamento sistema) {
        System.out.println("--- Cadastro de Usuário ---");
        String nome = lerTextoNaoVazio(scanner, "Nome: ");
        int idade = lerInteiro(scanner, "Idade: ");
        double altura = lerDouble(scanner, "Altura (ex.: 1.75): ");
        String email = lerTextoNaoVazio(scanner, "Email: ");
        String telefone = lerTextoNaoVazio(scanner, "Telefone: ");

        Usuario usuario = new Usuario(nome, idade, altura, email, telefone);
        sistema.cadastrarPessoa(usuario);
    }

    private static void cadastrarAdministrador(Scanner scanner, SistemaAgendamento sistema) {
        System.out.println("--- Cadastro de Administrador ---");
        String nome = lerTextoNaoVazio(scanner, "Nome: ");
        int idade = lerInteiro(scanner, "Idade: ");
        double altura = lerDouble(scanner, "Altura (ex.: 1.80): ");
        String nivelAcesso = lerTextoNaoVazio(scanner, "Nível de Acesso (ex.: TOTAL, OPERACIONAL): ");

        Administrador admin = new Administrador(nome, idade, altura, nivelAcesso);
        sistema.cadastrarPessoa(admin);
        admin.gerenciarEspacos();
    }

    private static void cadastrarEspaco(Scanner scanner, SistemaAgendamento sistema) {
        System.out.println("--- Cadastro de Espaço Esportivo ---");
        String nome = lerTextoNaoVazio(scanner, "Nome do espaço (ex.: Quadra Poliesportiva Central): ");
        String endereco = lerTextoNaoVazio(scanner, "Endereço: ");
        String modalidade = lerTextoNaoVazio(scanner, "Modalidade (ex.: Futsal, Vôlei, Basquete): ");
        double valorHora = lerDouble(scanner, "Valor por hora (R$): ");

        EspacoEsportivo espaco = new EspacoEsportivo(0, nome, endereco, modalidade, valorHora);
        sistema.cadastrarEspaco(espaco);
    }

    private static void atualizarEspaco(Scanner scanner, SistemaAgendamento sistema) {
        sistema.listarEspacos();
        if (sistema.getEspacos().isEmpty()) {
            return;
        }
        int id = lerInteiro(scanner, "Informe o ID do espaço para atualizar: ");
        EspacoEsportivo existente = sistema.buscarEspacoPorId(id);
        if (existente == null) {
            System.out.println("Espaço não encontrado.");
            return;
        }

        String nome = lerTextoNaoVazio(scanner, "Novo nome: ");
        String endereco = lerTextoNaoVazio(scanner, "Novo endereço: ");
        String modalidade = lerTextoNaoVazio(scanner, "Nova modalidade: ");
        double valorHora = lerDouble(scanner, "Novo valor por hora (R$): ");
        boolean ativo = lerBooleano(scanner, "Espaço ativo? (s/n): ");

        sistema.atualizarEspaco(id, nome, endereco, modalidade, valorHora, ativo);
    }

    private static void criarAgendamento(Scanner scanner, SistemaAgendamento sistema) {
        System.out.println("--- Realizar Agendamento ---");
        if (sistema.getUsuarios().isEmpty()) {
            System.out.println("Cadastre ao menos um usuário antes de realizar um agendamento.");
            return;
        }
        if (sistema.getEspacos().isEmpty()) {
            System.out.println("Cadastre ao menos um espaço esportivo antes de realizar um agendamento.");
            return;
        }

        System.out.println("Usuários disponíveis:");
        for (Usuario u : sistema.getUsuarios()) {
            u.apresentar();
        }
        int usuarioId = lerInteiro(scanner, "ID do usuário: ");
        Usuario usuario = sistema.buscarUsuarioPorId(usuarioId);
        if (usuario == null) {
            System.out.println("Usuário não encontrado.");
            return;
        }

        sistema.listarEspacos();
        int espacoId = lerInteiro(scanner, "ID do espaço esportivo: ");
        EspacoEsportivo espaco = sistema.buscarEspacoPorId(espacoId);
        if (espaco == null) {
            System.out.println("Espaço esportivo não encontrado.");
            return;
        }

        LocalDate data = lerData(scanner, "Data (AAAA-MM-DD): ");
        LocalTime horario = lerHorario(scanner, "Horário (HH:mm): ");

        Agendamento agendamento = new Agendamento(0, data, horario, Agendamento.STATUS_PENDENTE, usuario, espaco);
        sistema.realizarAgendamento(agendamento);
    }

    private static void confirmarAgendamento(Scanner scanner, SistemaAgendamento sistema) {
        sistema.listarAgendamentos();
        if (sistema.getAgendamentos().isEmpty()) {
            return;
        }
        int id = lerInteiro(scanner, "Informe o ID do agendamento para confirmar: ");
        sistema.confirmarAgendamento(id);
    }

    private static void cancelarAgendamento(Scanner scanner, SistemaAgendamento sistema) {
        sistema.listarAgendamentos();
        if (sistema.getAgendamentos().isEmpty()) {
            return;
        }
        int id = lerInteiro(scanner, "Informe o ID do agendamento para cancelar: ");
        sistema.cancelarAgendamento(id);
    }

    private static void verificarDisponibilidade(Scanner scanner, SistemaAgendamento sistema) {
        System.out.println("--- Consultar Disponibilidade ---");
        LocalDate data = lerData(scanner, "Data (AAAA-MM-DD): ");
        LocalTime horario = lerHorario(scanner, "Horário (HH:mm): ");

        sistema.listarEspacos();
        int espacoId = lerInteiro(scanner, "ID do espaço (ou 0 para verificar se há qualquer espaço disponível): ");

        if (espacoId == 0) {
            boolean disponivel = sistema.consultarDisponibilidade(data, horario);
            System.out.println(disponivel
                    ? "Há pelo menos um espaço esportivo ativo disponível nessa data e horário."
                    : "Não há espaços esportivos ativos disponíveis nessa data e horário.");
        } else {
            boolean disponivel = sistema.consultarDisponibilidade(espacoId, data, horario);
            System.out.println(disponivel
                    ? "Espaço #" + espacoId + " DISPONÍVEL em " + data + " às " + horario.format(HORA_FMT) + "."
                    : "Espaço #" + espacoId + " INDISPONÍVEL ou inativo nessa data e horário.");
        }
    }

    private static void consultarAgendamentosUsuario(Scanner scanner, SistemaAgendamento sistema) {
        if (sistema.getUsuarios().isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            return;
        }
        for (Usuario u : sistema.getUsuarios()) {
            u.apresentar();
        }
        int id = lerInteiro(scanner, "Informe o ID do usuário: ");
        Usuario usuario = sistema.buscarUsuarioPorId(id);
        if (usuario == null) {
            System.out.println("Usuário não encontrado.");
            return;
        }
        usuario.consultarAgendamentos();
    }

    private static String lerTextoNaoVazio(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String linha = scanner.nextLine();
            if (linha != null && !linha.trim().isEmpty()) {
                return linha.trim();
            }
            System.out.println("Entrada não pode ficar em branco.");
        }
    }

    private static int lerInteiro(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private static double lerDouble(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim().replace(",", ".");
            try {
                double valor = Double.parseDouble(entrada);
                if (valor < 0) {
                    System.out.println("Digite um valor maior ou igual a zero.");
                    continue;
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Digite um número decimal válido.");
            }
        }
    }

    private static boolean lerBooleano(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim().toLowerCase();
            if (entrada.equals("s") || entrada.equals("sim") || entrada.equals("true") || entrada.equals("1")) {
                return true;
            }
            if (entrada.equals("n") || entrada.equals("nao") || entrada.equals("não") || entrada.equals("false") || entrada.equals("0")) {
                return false;
            }
            System.out.println("Responda com 's' para sim ou 'n' para não.");
        }
    }

    private static LocalDate lerData(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();
            try {
                return LocalDate.parse(entrada, DATA_FMT);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato AAAA-MM-DD (ex.: 2026-12-15).");
            }
        }
    }

    private static LocalTime lerHorario(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();
            try {
                return LocalTime.parse(entrada);
            } catch (DateTimeParseException e) {
                System.out.println("Horário inválido. Use o formato HH:mm (ex.: 19:30).");
            }
        }
    }
}
