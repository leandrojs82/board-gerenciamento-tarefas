package br.com.leandro.board.repository;

import br.com.leandro.board.domain.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CardRepository extends JpaRepository<Card, Long> {

    List<Card> findByColumnId(Long columnId);

}
