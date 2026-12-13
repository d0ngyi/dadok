package com.dadok.repository;

import com.dadok.entity.Quote;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuoteRepository extends JpaRepository<Quote, Long> {

    // 내 문장 전체 (최신순). 책 정보를 한 번에 같이 가져와 N+1 을 막는다
    @EntityGraph(attributePaths = "book")
    List<Quote> findAllByUserIdOrderByCreatedAtDescIdDesc(Long userId);

    // 한 책의 문장만
    @EntityGraph(attributePaths = "book")
    List<Quote> findAllByUserIdAndBookIsbnOrderByCreatedAtDescIdDesc(Long userId, String isbn);
}
