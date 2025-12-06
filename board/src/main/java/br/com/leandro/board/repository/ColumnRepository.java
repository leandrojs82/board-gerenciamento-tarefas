package br.com.leandro.board.repository;

import br.com.leandro.board.domain.Column;
import br.com.leandro.board.util.ColumnType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ColumnRepository extends JpaRepository<Column, Long> {

    List<Column> findByBoardIdOrderByOrdem(Long boardId);

    List<Column> findByBoardIdAndTipo(Long boardId, ColumnType tipo);
}
