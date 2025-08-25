# 📅 App Eventos

Sistema de linha de comando em **Java** para cadastro e consulta de eventos
e usuários, com persistência simples em arquivo de texto.

## ⚙️ Como funciona

- **Usuários**: cadastro (nome, e-mail, telefone) e listagem
- **Eventos**: cadastro, edição, remoção e consulta (nome, endereço,
  categoria, horário, descrição)
- Eventos são listados em ordem cronológica, com aviso quando um evento
  está ocorrendo naquele momento (±30 min do horário marcado)
- Participar/cancelar participação num evento por ID
- Tudo salvo automaticamente em arquivos de texto (`eventos.data` e
  `usuarios.data`) a cada alteração — não precisa de banco de dados

## ▶️ Como rodar

Precisa do **JDK 17+** instalado (usa `switch` com `->`, recurso do Java 14+).

```bash
cd src
javac Main.java
java Main
```

Um menu numérico aparece no terminal — é só escolher a opção e seguir as
instruções.

## 🛠️ Tecnologias

<img src="https://skillicons.dev/icons?i=java&theme=dark" width="48" height="48" alt="Java" title="Java" />

## 📁 Estrutura

- `src/Main.java` — todo o sistema: classes `Usuario`, `Evento`,
  `SistemaEventos` (regras de negócio + persistência) e `Main` (menu)
- `eventos.data` / `usuarios.data` — gerados automaticamente na primeira
  execução, não fazem parte do repositório (dados de teste, não de
  código-fonte)
