package com.gamecodes.controller;

import com.gamecodes.entity.GameCode;
import com.gamecodes.repository.GameCodeRepository;
import com.gamecodes.repository.GameRepository;
import com.gamecodes.repository.CategoryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/codes")
@CrossOrigin(origins = "*")
public class GameCodeController {

    private final GameCodeRepository codeRepository;
    private final GameRepository gameRepository;
    private final CategoryRepository categoryRepository;

    public GameCodeController(GameCodeRepository codeRepository, GameRepository gameRepository, CategoryRepository categoryRepository) {
        this.codeRepository = codeRepository;
        this.gameRepository = gameRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public List<GameCode> getAll(@RequestParam(required = false) Long gameId, @RequestParam(required = false) Long categoryId) {
        if (gameId != null) return codeRepository.findByGameId(gameId);
        if (categoryId != null) return codeRepository.findByCategoryId(categoryId);
        return codeRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<GameCode> create(@RequestBody GameCode code) {
        if (code.getGame() == null || code.getGame().getId() == null)
            return ResponseEntity.badRequest().build();
        return gameRepository.findById(code.getGame().getId()).map(game -> {
            code.setGame(game);
            if (code.getCategory() != null && code.getCategory().getId() != null) {
                categoryRepository.findById(code.getCategory().getId()).ifPresent(code::setCategory);
            }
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
            existing.setNote(code.getNote());
            existing.setImagePath(code.getImagePath());
            if (code.getGame() != null && code.getGame().getId() != null) {
                gameRepository.findById(code.getGame().getId()).ifPresent(existing::setGame);
            }
            if (code.getCategory() != null && code.getCategory().getId() != null) {
                categoryRepository.findById(code.getCategory().getId()).ifPresent(existing::setCategory);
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
