package br.com.leandro.board.service;

import br.com.leandro.board.domain.Board;
import br.com.leandro.board.domain.Card;
import br.com.leandro.board.domain.Column;
import br.com.leandro.board.repository.BoardRepository;
import br.com.leandro.board.repository.CardRepository;
import br.com.leandro.board.repository.ColumnRepository;
import br.com.leandro.board.util.ColumnType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class BoardService {

    private final BoardRepository boardRepository;

    private final ColumnRepository columnRepository;

    private final CardRepository cardRepository;

    public Board criarBoard(String nome){
        if (nome == null || nome.trim().isEmpty()){
            throw new IllegalArgumentException("Nome inválido");
        }

        Board board = new Board();
        board.setNome(nome);
        board.setDataCriacao(LocalDateTime.now());

        Board saveBoard = boardRepository.save(board);

        criarColunasPadrao(saveBoard);

        return saveBoard;
    }

    private void criarColunasPadrao(Board board) {

        Column inicial = new Column();
        inicial.setNome("A Fazer");
        inicial.setOrdem(1);
        inicial.setTipo(ColumnType.INICIAL);
        inicial.setBoard(board);

        Column pendente = new Column();
        pendente.setNome("Em Andamento");
        pendente.setOrdem(2);
        pendente.setTipo(ColumnType.PENDENTE);
        pendente.setBoard(board);

        Column finalcol = new Column();
        finalcol.setNome("A Finalizar");
        finalcol.setOrdem(3);
        finalcol.setTipo(ColumnType.FINAL);
        finalcol.setBoard(board);

        Column cancelamento = new Column();
        cancelamento.setNome("Cancelado");
        cancelamento.setOrdem(4);
        cancelamento.setTipo(ColumnType.CANCELAMENTO);
        cancelamento.setBoard(board);

        columnRepository.saveAll(List.of(
                inicial,
                pendente,
                finalcol,
                cancelamento
        ));

    }
    public List<Board> listarBoards(){
        return boardRepository.findAll();
    }

    public Board buscarBoardPorId(Long id){
        return boardRepository.findById(id).orElse (null);
    }

    public Column buscarColunaInicial(Board board) {
        List<Column> colunas = columnRepository.findByBoardIdAndTipo(
                board.getId(),
                ColumnType.INICIAL
        );

        if (colunas.isEmpty()) {
            return null; // ou lançar exceção, mas por enquanto ok
        }

        return colunas.get(0);
    }

    public Card criarCard(Board board, String titulo, String descricao){
        Column colunaInicial = buscarColunaInicial(board);
        if (colunaInicial == null) {
            throw new IllegalStateException("Coluna inicial não encontrada para o board: " + board.getId());
        }

        Card card = new Card();
        card.setTitulo(titulo);
        card.setDescricao(descricao);
        card.setDataCriacao(java.time.LocalDateTime.now());
        card.setBloqueado(false);
        card.setColumn(colunaInicial);

        Card salvo = cardRepository.save(card);
        return salvo;
    }

    public List<Card> listarCardsDoBoard(Board board) {
        List<Column> colunas = columnRepository.findByBoardIdOrderByOrdem(board.getId());
        List<Card> cards = new ArrayList<>();

        for (Column col : colunas) {
            List<Card> cardsDaColuna = cardRepository.findByColumnId(col.getId());
            cards.addAll(cardsDaColuna);
        }

        return cards;
    }

    public Card moverCardParaProximaColuna(Card card) {

        // 1. Verificar bloqueio
        if (card.getBloqueado()) {
            throw new IllegalStateException("Card está bloqueado e não pode ser movido.");
        }

        // 2. Coluna atual
        Column colunaAtual = card.getColumn();
        Board board = colunaAtual.getBoard();

        // 3. Buscar colunas do board em ordem
        List<Column> colunas = columnRepository.findByBoardIdOrderByOrdem(board.getId());

        // 4. Descobrir próxima coluna
        int proximaOrdem = colunaAtual.getOrdem() + 1;
        Column proximaColuna = null;

        for (Column col : colunas) {
            if (col.getOrdem() == proximaOrdem) {
                proximaColuna = col;
                break;
            }
        }

        // 5. Validar se existe próxima coluna
        if (proximaColuna == null) {
            throw new IllegalStateException("Card já está na última coluna e não pode ser movido.");
        }

        // 6. Mover card
        card.setColumn(proximaColuna);

        // 7. Salvar
        return cardRepository.save(card);
    }

    public Card buscarCardPorId(Long id) {
        return cardRepository.findById(id).orElse(null);
    }

    public Card cancelarCard(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Card é nulo");
        }

        if (Boolean.TRUE.equals(card.getBloqueado())) {
            throw new IllegalStateException("Card está bloqueado e não pode ser cancelado.");
        }

        Column colunaAtual = card.getColumn();
        if (colunaAtual == null || colunaAtual.getBoard() == null) {
            throw new IllegalStateException("Card não está associado a uma coluna/board válido.");
        }

        Board board = colunaAtual.getBoard();

        // Busca a coluna de cancelamento do board
        List<Column> colsCancel = columnRepository.findByBoardIdAndTipo(board.getId(), ColumnType.CANCELAMENTO);
        if (colsCancel == null || colsCancel.isEmpty()) {
            throw new IllegalStateException("Coluna de CANCELAMENTO não encontrada para o board: " + board.getId());
        }
        Column colunaCancel = colsCancel.get(0);

        // Se já estiver na coluna de cancelamento, nada a fazer
        if (colunaCancel.getId().equals(colunaAtual.getId())) {
            return card; // ou lançar exceção se preferir
        }

        // Move e salva
        card.setColumn(colunaCancel);
        Card salvo = cardRepository.save(card);
        return salvo;
    }

    public Card bloquearCard(Card card, String motivo) {
        return null; // implementar depois
    }

    public Card desbloquearCard(Card card, String motivo) {

        if (card == null) {
            throw new IllegalArgumentException("Card é nulo.");
        }

        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("Motivo do desbloqueio é obrigatório.");
        }

        if (!Boolean.TRUE.equals(card.getBloqueado())) {
            throw new IllegalStateException("O card não está bloqueado.");
        }

        card.setBloqueado(false);
        card.setDataDesbloqueio(LocalDateTime.now());

        return cardRepository.save(card);
    }

    public void excluirBoard(Long id) {

        Board board = boardRepository.findById(id).orElse(null);

        if (board == null) {
            throw new IllegalArgumentException("Board não encontrado para exclusão.");
        }

        // Buscar colunas do board
        List<Column> colunas = columnRepository.findByBoardIdOrderByOrdem(id);

        // Para cada coluna, excluir os cards
        for (Column col : colunas) {
            List<Card> cards = cardRepository.findByColumnId(col.getId());
            cardRepository.deleteAll(cards);
        }

        // Excluir colunas
        columnRepository.deleteAll(colunas);

        // Excluir board
        boardRepository.delete(board);
    }



}
