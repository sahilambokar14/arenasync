package com.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.entity.GameTitle;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/gametitles")
public class GameTitleController {
    private final GameTitleService gameTitleService;

    public GameTitleController(GameTitleService gameTitleService) {
        this.gameTitleService = gameTitleService;
    }

    // POST /api/gametitles -> 201 Created / 400 Bad Request
    @PostMapping
    public ResponseEntity<GameTitle> addGameTitle(@Valid @RequestBody GameTitle gameTitle) {
        return new ResponseEntity<>(gameTitleService.addGameTitle(gameTitle), HttpStatus.CREATED);
    }

    // PUT /api/gametitles/{gameId}/status?isActive=false -> 200 / 404
    @PutMapping("/{gameId}/status")
    public ResponseEntity<GameTitle> updateActiveStatus(@PathVariable Long gameId,
            @RequestParam Boolean isActive) {
        return ResponseEntity.ok(gameTitleService.updateActiveStatus(gameId, isActive));
    }

    // PUT /api/gametitles/{gameId}/platform?platform=PC, Console -> 200 / 404
    @PutMapping("/{gameId}/platform")
    public ResponseEntity<GameTitle> updatePlatformSupport(@PathVariable Long gameId,
            @RequestParam String platform) {
        return ResponseEntity.ok(gameTitleService.updatePlatformSupport(gameId, platform));
    }

    // GET /api/gametitles
    @GetMapping
    public ResponseEntity<List<GameTitle>> getAllGameTitles() {
        return ResponseEntity.ok(gameTitleService.getAllGameTitles());
    }

    // GET /api/gametitles/{gameId} -> 200 / 404
    @GetMapping("/{gameId}")
    public ResponseEntity<GameTitle> getGameTitleById(@PathVariable Long gameId) {
        return ResponseEntity.ok(gameTitleService.getGameTitleById(gameId));
    }

    // GET /api/gametitles/genre/MOBA
    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<GameTitle>> getGameTitlesByGenre(@PathVariable String genre) {
        return ResponseEntity.ok(gameTitleService.getGameTitlesByGenre(genre));
    }

    // GET /api/gametitles/platform/PC
    @GetMapping("/platform/{platform}")
    public ResponseEntity<List<GameTitle>> getGameTitlesByPlatform(@PathVariable String platform) {
        return ResponseEntity.ok(gameTitleService.getGameTitlesByPlatform(platform));
    }

    // GET /api/gametitles/active-tournaments
    @GetMapping("/active-tournaments")
    public ResponseEntity<List<Map<String, Object>>> getGameTitlesWithHighestActiveTournaments() {
        return ResponseEntity.ok(gameTitleService.getGameTitlesWithHighestActiveTournaments());
    }

    // GET /api/gametitles/popularity
    @GetMapping("/popularity")
    public ResponseEntity<List<Map<String, Object>>> getGameTitlePopularityRankings() {
        return ResponseEntity.ok(gameTitleService.getGameTitlePopularityRankings());
    }

    // GET /api/gametitles/my-game (logged-in manager)
    @GetMapping("/my-game")
    public ResponseEntity<GameTitle> getGameTitleByManager(Principal principal) {
        return ResponseEntity.ok(gameTitleService.getGameTitleByManager(principal.getName()));
    }
}