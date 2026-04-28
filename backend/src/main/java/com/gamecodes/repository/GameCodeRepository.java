package com.gamecodes.repository;

import com.gamecodes.entity.GameCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameCodeRepository extends JpaRepository<GameCode, Long> {
    List<GameCode> findByGameId(Long gameId);
    List<GameCode> findByCategoryId(Long categoryId);
}
