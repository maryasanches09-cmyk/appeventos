import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

class Usuario {
    private String nome;
    private String email;
    private String telefone;

    public Usuario(String nome, String email, String telefone) {
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
    }

    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }

    @Override
    public String toString() {
        return "Nome: " + nome + ", Email: " + email + ", Telefone: " + telefone;
    }
}

class Evento {
    private static int contadorId = 0;
    private int id;
    private String nome;
    private String endereco;
    private String categoria;
    private LocalDateTime horario;
    private String descricao;

    public Evento(String nome, String endereco, String categoria, LocalDateTime horario, String descricao) {
        this.id = contadorId++;
        this.nome = nome;
        this.endereco = endereco;
        this.categoria = categoria;
        this.horario = horario;
        this.descricao = descricao;
    }

    public Evento(int id, String nome, String endereco, String categoria, LocalDateTime horario, String descricao) {
        this.id = id;
        this.nome = nome;
        this.endereco = endereco;
        this.categoria = categoria;
        this.horario = horario;
        this.descricao = descricao;
        if (id >= contadorId) contadorId = id + 1;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getEndereco() { return endereco; }
    public String getCategoria() { return categoria; }
    public LocalDateTime getHorario() { return horario; }
    public String getDescricao() { return descricao; }

    public void setNome(String nome) { this.nome = nome; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setHorario(LocalDateTime horario) { this.horario = horario; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public boolean isOcorreAgora() {
        LocalDateTime agora = LocalDateTime.now();
        return agora.isAfter(horario.minusMinutes(30)) && agora.isBefore(horario.plusMinutes(30));
    }

    @Override
    public String toString() {
        return "ID: " + id +
                ", Nome: " + nome +
                ", Endereço: " + endereco +
                ", Categoria: " + categoria +
                ", Horário: " + horario.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) +
                ", Descrição: " + descricao;
    }
}

class SistemaEventos {
    private List<Usuario> usuarios = new ArrayList<>();
    private List<Evento> eventos = new ArrayList<>();
    private static final String FILE_EVENTOS = "eventos.data";
    private static final String FILE_USUARIOS = "usuarios.data";

    // ---------- Usuários ----------
    public void cadastrarUsuario(Usuario usuario) {
        usuarios.add(usuario);
        salvarUsuarios();
    }

    public void listarUsuarios() {
        if (usuarios.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            return;
        }
        for (Usuario u : usuarios) {
            System.out.println(u);
        }
    }

    // ---------- Eventos ----------
    public void cadastrarEvento(Evento evento) {
        eventos.add(evento);
        salvarEventos();
    }

    public void consultarEventos() {
        if (eventos.isEmpty()) {
            System.out.println("Nenhum evento cadastrado.");
            return;
        }
        eventos.sort(Comparator.comparing(Evento::getHorario));
        for (Evento evento : eventos) {
            System.out.println(evento);
            if (evento.isOcorreAgora()) {
                System.out.println("** Este evento está ocorrendo agora! **");
            }
        }
    }

    public Evento buscarEventoPorId(int id) {
        for (Evento e : eventos) {
            if (e.getId() == id) return e;
        }
        return null;
    }

    public void participarEvento(int idEvento) {
        Evento e = buscarEventoPorId(idEvento);
        if (e != null) {
            System.out.println("Participação confirmada no evento: " + e.getNome());
        } else {
            System.out.println("Evento não encontrado.");
        }
    }

    public void cancelarParticipacao(int idEvento) {
        Evento e = buscarEventoPorId(idEvento);
        if (e != null) {
            System.out.println("Participação cancelada no evento: " + e.getNome());
        } else {
            System.out.println("Evento não encontrado.");
        }
    }

    public void editarEvento(int idEvento, Scanner scanner) {
        Evento e = buscarEventoPorId(idEvento);
        if (e == null) {
            System.out.println("Evento não encontrado.");
            return;
        }

        System.out.print("Novo nome (" + e.getNome() + "): ");
        String nome = scanner.nextLine();
        if (!nome.isEmpty()) e.setNome(nome);

        System.out.print("Novo endereço (" + e.getEndereco() + "): ");
        String endereco = scanner.nextLine();
        if (!endereco.isEmpty()) e.setEndereco(endereco);

        System.out.print("Nova categoria (" + e.getCategoria() + "): ");
        String categoria = scanner.nextLine();
        if (!categoria.isEmpty()) e.setCategoria(categoria);

        System.out.print("Novo horário (yyyy-MM-dd'T'HH:mm) ou Enter para manter: ");
        String horarioInput = scanner.nextLine();
        if (!horarioInput.isEmpty()) {
            try {
                LocalDateTime horario = LocalDateTime.parse(horarioInput, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
                e.setHorario(horario);
            } catch (DateTimeParseException ex) {
                System.out.println("Formato inválido, mantendo horário atual.");
            }
        }

        System.out.print("Nova descrição (" + e.getDescricao() + "): ");
        String descricao = scanner.nextLine();
        if (!descricao.isEmpty()) e.setDescricao(descricao);

        salvarEventos();
        System.out.println("Evento atualizado com sucesso!");
    }

    public void removerEvento(int idEvento) {
        Evento e = buscarEventoPorId(idEvento);
        if (e != null) {
            eventos.remove(e);
            salvarEventos();
            System.out.println("Evento removido com sucesso.");
        } else {
            System.out.println("Evento não encontrado.");
        }
    }

    // ---------- Persistência ----------
    public void carregarEventos() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_EVENTOS))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(";", 6);
                int id = Integer.parseInt(data[0]);
                String nome = data[1];
                String endereco = data[2];
                String categoria = data[3];
                LocalDateTime horario = LocalDateTime.parse(data[4]);
                String descricao = data[5];
                eventos.add(new Evento(id, nome, endereco, categoria, horario, descricao));
            }
        } catch (IOException ignored) {}
    }

    public void salvarEventos() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_EVENTOS))) {
            for (Evento evento : eventos) {
                bw.write(evento.getId() + ";" +
                        sanitizar(evento.getNome()) + ";" +
                        sanitizar(evento.getEndereco()) + ";" +
                        sanitizar(evento.getCategoria()) + ";" +
                        evento.getHorario() + ";" +
                        sanitizar(evento.getDescricao()));
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Erro ao salvar eventos: " + e.getMessage());
        }
    }

    // Evita que um ";" digitado pelo usuário quebre o parsing na próxima
    // leitura, já que ";" é o separador usado no arquivo.
    private String sanitizar(String texto) {
        return texto.replace(";", ",");
    }

    public void carregarUsuarios() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_USUARIOS))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(";", 3);
                usuarios.add(new Usuario(data[0], data[1], data[2]));
            }
        } catch (IOException ignored) {}
    }

    public void salvarUsuarios() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_USUARIOS))) {
            for (Usuario u : usuarios) {
                bw.write(sanitizar(u.getNome()) + ";" + sanitizar(u.getEmail()) + ";" + sanitizar(u.getTelefone()));
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Erro ao salvar usuários: " + e.getMessage());
        }
    }
}

public class Main {
    private static Scanner scanner = new Scanner(System.in);

    private static int lerInt(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Por favor, insira um número válido.");
            }
        }
    }

    public static void main(String[] args) {
        SistemaEventos sistema = new SistemaEventos();
        sistema.carregarEventos();
        sistema.carregarUsuarios();

        while (true) {
            System.out.println("\n===== MENU =====");
            System.out.println("1. Cadastrar Usuário");
            System.out.println("2. Listar Usuários");
            System.out.println("3. Cadastrar Evento");
            System.out.println("4. Consultar Eventos");
            System.out.println("5. Participar de Evento");
            System.out.println("6. Cancelar Participação");
            System.out.println("7. Editar Evento");
            System.out.println("8. Remover Evento");
            System.out.println("9. Sair");

            int opcao = lerInt("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> {
                    System.out.print("Nome: ");
                    String nome = scanner.nextLine();
                    System.out.print("Email: ");
                    String email = scanner.nextLine();
                    System.out.print("Telefone: ");
                    String telefone = scanner.nextLine();
                    sistema.cadastrarUsuario(new Usuario(nome, email, telefone));
                }
                case 2 -> sistema.listarUsuarios();
                case 3 -> {
                    System.out.print("Nome do Evento: ");
                    String nomeEvento = scanner.nextLine();
                    System.out.print("Endereço: ");
                    String endereco = scanner.nextLine();
                    System.out.print("Categoria: ");
                    String categoria = scanner.nextLine();

                    LocalDateTime horario = null;
                    while (horario == null) {
                        System.out.print("Horário (yyyy-MM-dd'T'HH:mm): ");
                        String horarioInput = scanner.nextLine();
                        try {
                            horario = LocalDateTime.parse(horarioInput, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
                        } catch (DateTimeParseException e) {
                            System.out.println("Formato inválido. Use yyyy-MM-dd'T'HH:mm");
                        }
                    }

                    System.out.print("Descrição: ");
                    String descricao = scanner.nextLine();
                    sistema.cadastrarEvento(new Evento(nomeEvento, endereco, categoria, horario, descricao));
                }
                case 4 -> sistema.consultarEventos();
                case 5 -> sistema.participarEvento(lerInt("ID do Evento: "));
                case 6 -> sistema.cancelarParticipacao(lerInt("ID do Evento: "));
                case 7 -> sistema.editarEvento(lerInt("ID do Evento para editar: "), scanner);
                case 8 -> sistema.removerEvento(lerInt("ID do Evento para remover: "));
                case 9 -> {
                    System.out.println("Saindo...");
                    return;
                }
                default -> System.out.println("Opção inválida.");
            }
        }
    }
}
