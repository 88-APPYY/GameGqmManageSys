package com.gamecodes.controller;

import com.gamecodes.entity.GameCode;
import com.gamecodes.repository.GameCodeRepository;
import com.gamecodes.repository.GameRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/codes")
@CrossOrigin(origins = "*")
public class GameCodeController {

    private final GameCodeRepository codeRepository;
    private final GameRepository gameRepository;

    public GameCodeController(GameCodeRepository codeRepository, GameRepository gameRepository) {
        this.codeRepository = codeRepository;
        this.gameRepository = gameRepository;
    }

    @GetMapping
    public List<GameCode> getAll(@RequestParam(required = false) Long gameId) {
        if (gameId != null) return codeRepository.findByGameId(gameId);
        return codeRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<GameCode> create(@RequestBody GameCode code) {
        if (code.getGame() == null || code.getGame().getId() == null)
            return ResponseEntity.badRequest().build();
        return gameRepository.findById(code.getGame().getId()).map(game -> {
            code.setGame(game);
            return ResponseEntity.ok(codeRepository.save(code));
        }).orElse(ResponseEntity.badRequest().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<GameCode> update(@PathVariable Long id, @RequestBody GameCode code) {
        return codeRepository.findById(id).map(existing -> {
            existing.setCode(code.getCode());
            existing.setDescription(code.getDescription());
            existing.setEffect(code.getEffect());
            existing.setStatus(code.getStatus());
            if (code.getGame() != null && code.getGame().getId() != null) {
                gameRepository.findById(code.getGame().getId()).ifPresent(existing::setGame);
            }
            return ResponseEntity.ok(codeRepository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!codeRepository.existsById(id)) return ResponseEntity.notFound().build();
        codeRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
