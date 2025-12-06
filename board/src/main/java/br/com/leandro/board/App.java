package br.com.leandro.board;

import br.com.leandro.board.domain.Board;
import br.com.leandro.board.domain.Card;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import br.com.leandro.board.service.BoardService;

import java.util.List;
import java.util.Scanner;

@SpringBootApplication
public class App {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        ApplicationContext context = SpringApplication.run(App.class, args);
        BoardService boardService = context.getBean(BoardService.class);

        while (true){

            System.out.println("1 - Criar novo board");
            System.out.println("2 - Selecionar board");
            System.out.println("3 - Excluir board");

            System.out.println("Escolha uma opção: ");
            int opcao = scanner.nextInt();

            if (opcao == 1){
                System.out.println("Digite o nome do board: ");
                scanner.nextLine();
                String nomeBoard = scanner.nextLine();

                Board novoBoard = boardService.criarBoard(nomeBoard);
                System.out.println("Board criado com sucesso! ID: " + novoBoard.getId());
            }

            if (opcao == 2){
                List<Board> boards = boardService.listarBoards();

                for (Board b : boards){
                    System.out.println("ID: " + b.getId() + " | Nome: " + b.getNome());
                }

                scanner.nextLine();
                System.out.println("Digite o ID do board para selecionar:");
                long boardId = Long.parseLong(scanner.nextLine());

                Board boardSeleciona = boardService.buscarBoardPorId(boardId);

                if (boardSeleciona == null){
                    System.out.println("Board não encontrado!");
                    continue;
                }

                System.out.println("Board selecionado: " + boardSeleciona.getNome());



                while (true) {
                    System.out.println("--- MENU DO BOARD ---");
                    System.out.println("1 - Criar card");
                    System.out.println("2 - Mover card para próxima coluna");
                    System.out.println("3 - Cancelar card");
                    System.out.println("4 - Bloquear card");
                    System.out.println("5 - Desbloquear card");
                    System.out.println("6 - Voltar");

                    System.out.print("Escolha uma opção: ");
                    int opc = scanner.nextInt();

                    if (opc == 1) {
                        scanner.nextLine(); // limpar buffer

                        System.out.println("Digite o título do card:");
                        String titulo = scanner.nextLine();

                        System.out.println("Digite a descrição do card:");
                        String descricao = scanner.nextLine();

                        Card novoCard = boardService.criarCard(boardSeleciona, titulo, descricao);

                        System.out.println("Card criado com sucesso! ID: " + novoCard.getId());
                    }

                    if (opc == 6) {
                        break; // volta ao menu principal
                    }

                    if (opc == 7) {
                        List<Card> cards = boardService.listarCardsDoBoard(boardSeleciona);

                        if (cards.isEmpty()) {
                            System.out.println("Nenhum card encontrado.");
                        } else {
                            for (Card c : cards) {
                                System.out.println(
                                        "ID: " + c.getId() +
                                                " | Título: " + c.getTitulo() +
                                                " | Coluna: " + c.getColumn().getNome()
                                );
                            }
                        }
                    }

                    if (opc == 2) {
                        scanner.nextLine(); // limpar buffer

                        // 1. Listar cards
                        List<Card> cards = boardService.listarCardsDoBoard(boardSeleciona);

                        if (cards.isEmpty()) {
                            System.out.println("Nenhum card para mover.");
                            continue;
                        }

                        System.out.println("\n--- Cards Disponíveis ---");
                        for (Card c : cards) {
                            System.out.println("ID: " + c.getId() +
                                    " | Título: " + c.getTitulo() +
                                    " | Coluna atual: " + c.getColumn().getNome());
                        }

                        // 2. Escolher o card
                        System.out.println("\nDigite o ID do card que deseja mover:");
                        long cardId = Long.parseLong(scanner.nextLine());

                        // 3. Buscar card
                        Card cardSelecionado = boardService.buscarCardPorId(cardId);

                        if (cardSelecionado == null) {
                            System.out.println("Card não encontrado.");
                            continue;
                        }

                        try {
                            // 4. Mover card
                            boardService.moverCardParaProximaColuna(cardSelecionado);
                            System.out.println("Card movido com sucesso!");
                        } catch (Exception e) {
                            System.out.println("Erro ao mover card: " + e.getMessage());
                        }
                    }

                    if (opc == 3) {
                        scanner.nextLine(); // limpar buffer do nextInt()

                        List<Card> cards = boardService.listarCardsDoBoard(boardSeleciona);
                        if (cards.isEmpty()) {
                            System.out.println("Nenhum card disponível para cancelamento.");
                            continue;
                        }

                        System.out.println("\n--- Cards Disponíveis ---");
                        for (Card c : cards) {
                            System.out.println("ID: " + c.getId() +
                                    " | Título: " + c.getTitulo() +
                                    " | Coluna atual: " + (c.getColumn()!=null ? c.getColumn().getNome() : "N/A") +
                                    " | Bloqueado: " + (Boolean.TRUE.equals(c.getBloqueado()) ? "SIM" : "NÃO"));
                        }

                        System.out.println("\nDigite o ID do card que deseja cancelar:");
                        long cardId;
                        try {
                            cardId = Long.parseLong(scanner.nextLine());
                        } catch (NumberFormatException ex) {
                            System.out.println("ID inválido.");
                            continue;
                        }

                        Card cardSelecionado = boardService.buscarCardPorId(cardId);
                        if (cardSelecionado == null) {
                            System.out.println("Card não encontrado.");
                            continue;
                        }

                        try {
                            Card cancelado = boardService.cancelarCard(cardSelecionado);
                            System.out.println("Card cancelado com sucesso! Novo status coluna: " + cancelado.getColumn().getNome());
                        } catch (Exception e) {
                            System.out.println("Falha ao cancelar card: " + e.getMessage());
                        }
                    }

                    if (opc == 4) {
                        scanner.nextLine(); // limpar buffer

                        // Listar os cards
                        List<Card> cards = boardService.listarCardsDoBoard(boardSeleciona);

                        if (cards.isEmpty()) {
                            System.out.println("Nenhum card disponível para bloqueio.");
                            continue;
                        }

                        System.out.println("\n--- Cards Disponíveis ---");
                        for (Card c : cards) {
                            System.out.println("ID: " + c.getId() +
                                    " | Título: " + c.getTitulo() +
                                    " | Coluna: " + c.getColumn().getNome() +
                                    " | Bloqueado: " + (c.getBloqueado() ? "SIM" : "NÃO"));
                        }

                        // Selecionar card
                        System.out.println("\nDigite o ID do card que deseja bloquear:");
                        long cardId = Long.parseLong(scanner.nextLine());

                        Card cardSelecionado = boardService.buscarCardPorId(cardId);

                        if (cardSelecionado == null) {
                            System.out.println("Card não encontrado.");
                            continue;
                        }

                        // Digitar motivo
                        System.out.println("Digite o motivo do bloqueio:");
                        String motivo = scanner.nextLine();

                        try {
                            Card bloqueado = boardService.bloquearCard(cardSelecionado, motivo);
                            System.out.println("Card bloqueado com sucesso!");
                        } catch (Exception e) {
                            System.out.println("Erro ao bloquear card: " + e.getMessage());
                        }
                    }

                    if (opc == 5) {
                        scanner.nextLine(); // limpar buffer

                        List<Card> cards = boardService.listarCardsDoBoard(boardSeleciona);

                        if (cards.isEmpty()) {
                            System.out.println("Nenhum card disponível para desbloqueio.");
                            continue;
                        }

                        System.out.println("\n--- Cards Disponíveis ---");
                        for (Card c : cards) {
                            System.out.println("ID: " + c.getId() +
                                    " | Título: " + c.getTitulo() +
                                    " | Coluna: " + c.getColumn().getNome() +
                                    " | Bloqueado: " + (c.getBloqueado() ? "SIM" : "NÃO"));
                        }

                        System.out.println("\nDigite o ID do card que deseja desbloquear:");
                        long cardId = Long.parseLong(scanner.nextLine());

                        Card cardSelecionado = boardService.buscarCardPorId(cardId);

                        if (cardSelecionado == null) {
                            System.out.println("Card não encontrado.");
                            continue;
                        }

                        System.out.println("Digite o motivo do desbloqueio:");
                        String motivo = scanner.nextLine();

                        try {
                            Card desbloqueado = boardService.desbloquearCard(cardSelecionado, motivo);
                            System.out.println("Card desbloqueado com sucesso!");
                        } catch (Exception e) {
                            System.out.println("Erro ao desbloquear card: " + e.getMessage());
                        }
                    }
                }
            }

            if (opcao == 3) {
                scanner.nextLine(); // limpar buffer

                List<Board> boards = boardService.listarBoards();

                if (boards.isEmpty()) {
                    System.out.println("Nenhum board disponível para exclusão.");
                    continue;
                }

                System.out.println("\n--- Boards Disponíveis ---");
                for (Board b : boards) {
                    System.out.println("ID: " + b.getId() + " | Nome: " + b.getNome());
                }

                System.out.println("\nDigite o ID do board que deseja excluir:");
                long idExcluir = Long.parseLong(scanner.nextLine());

                try {
                    boardService.excluirBoard(idExcluir);
                    System.out.println("Board excluído com sucesso!");
                } catch (Exception e) {
                    System.out.println("Erro ao excluir board: " + e.getMessage());
                }
            }

        }


    }
}
