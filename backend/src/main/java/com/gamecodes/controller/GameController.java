package com.gamecodes.controller;

import com.gamecodes.entity.Game;
import com.gamecodes.repository.GameRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/games")
@CrossOrigin(origins = "*")
public class GameController {

    private final GameRepository gameRepository;

    public GameController(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    @GetMapping
    public List<Game> getAll() {
        return gameRepository.findAll();
    }

    @PostMapping
    public Game create(@RequestBody Game game) {
        return gameRepository.save(game);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Game> update(@PathVariable Long id, @RequestBody Game game) {
        return gameRepository.findById(id).map(existing -> {
            existing.setName(game.getName());
            existing.setPlatform(game.getPlatform());
            existing.setDescription(game.getDescription());
            return ResponseEntity.ok(gameRepository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!gameRepository.existsById(id)) return ResponseEntity.notFound().build();
        gameRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
