# SO BORA! - Sistema de Agendamento de Espaços Esportivos

Sistema em **Java 17+** via terminal (CLI) integrado ao **SQLite** usando **Maven** e **VS Code**, modelado a partir do diagrama UML *SO BORA!*.

## Estrutura do Projeto

```text
so-bora-agendamento/
├── .vscode/
│   ├── launch.json
│   └── settings.json
├── pom.xml
├── README.md
└── src/
    └── main/
        └── java/
            └── com/
                └── sobora/
                    ├── app/
                    │   └── Main.java
                    ├── model/
                    │   ├── Pessoa.java
                    │   ├── Usuario.java
                    │   ├── Administrador.java
                    │   ├── EspacoEsportivo.java
                    │   └── Agendamento.java
                    ├── repository/
                    │   └── DatabaseManager.java
                    └── service/
                        └── SistemaAgendamento.java
```

## Como executar no VS Code com Maven

1. **Pré-requisitos:**
   - **JDK 17+** instalado e configurado no `PATH` / `JAVA_HOME`.
   - **Maven** instalado (ou o suporte nativo a Maven do VS Code).
   - Extensões recomendadas no VS Code:
     - *Extension Pack for Java* (`vscjava.vscode-java-pack`)
     - *SQLite* ou *SQLite Viewer* (para inspecionar o arquivo `sobora.db` diretamente no editor).
2. Abra a pasta `so-bora-agendamento` no **VS Code**.
3. No terminal integrado do VS Code, compile o projeto para o Maven baixar o `sqlite-jdbc`:
   ```bash
   mvn compile
   ```
4. Para rodar a aplicação no terminal integrado do VS Code:
   ```bash
   mvn exec:java
   ```
   *(Você também pode executar `com.sobora.app.Main` via *Run* / *F5* no VS Code.)*

## Banco de Dados SQLite (`sobora.db`)

- O arquivo `sobora.db` é criado automaticamente na raiz do projeto na primeira execução com as tabelas `pessoas`, `espacos_esportivos` e `agendamentos`.
- Datas (`LocalDate`) são persistidas no formato `ISO-8601` (`YYYY-MM-DD`) e horários (`LocalTime`) no formato `HH:mm`.
