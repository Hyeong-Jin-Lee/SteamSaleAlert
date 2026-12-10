package com.hyeongjin.salealert.steam.repository;

import com.hyeongjin.salealert.steam.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameRepository extends JpaRepository<Game, Long> {}