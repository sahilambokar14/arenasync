package com.arenasync.service;

import com.arenasync.entity.GameTitle;
import com.arenasync.entity.Team;
import com.arenasync.entity.Tournament;
import com.arenasync.entity.TournamentStatus;
import com.arenasync.entity.User;
import com.arenasync.exception.InvalidEntityException;
import com.arenasync.repository.GameTitleRepository;
import com.arenasync.repository.TournamentRepository;
import com.arenasync.repository.UserRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class GameTitleServiceImpl implements GameTitleService {

    private final GameTitleRepository gameTitleRepository;
    private final TournamentRepository tournamentRepository;
    private final UserRepository userRepository;

    @Override
    public GameTitle addGameTitle(GameTitle gameTitle) {
        log.info("Adding new game title: {}", gameTitle.getGameTitle());
        gameTitle.setGameId(null);
        if (gameTitle.getIsActive() == null) {
            gameTitle.setIsActive(true);
        }
        gameTitle.setTotalTeams(0);
        gameTitle.setTotalTournaments(0);
        GameTitle saved = gameTitleRepository.save(gameTitle);
        log.info("Game title added with id {}", saved.getGameId());
        return saved;
    }

    @Override
    public GameTitle updateActiveStatus(Long gameId, Boolean isActive) {
        log.info("Updating active status of game id {} to {}", gameId, isActive);
        if (isActive == null) {
            throw new IllegalArgumentException("Active status is required");
        }
        GameTitle gameTitle = findGameTitle(gameId);
        gameTitle.setIsActive(isActive);
        return gameTitleRepository.save(gameTitle);
    }

    @Override
    public GameTitle updatePlatformSupport(Long gameId, String platformSupported) {
        log.info("Updating platform support of game id {} to {}", gameId, platformSupported);
        if (platformSupported == null || platformSupported.isBlank()) {
            throw new IllegalArgumentException("Platform supported is required");
        }
        GameTitle gameTitle = findGameTitle(gameId);
        gameTitle.setPlatformSupported(platformSupported.trim());
        return gameTitleRepository.save(gameTitle);
    }

    @Override
    public List<GameTitle> getAllGameTitles() {
        log.info("Fetching all game titles");
        return gameTitleRepository.findAll();
    }

    @Override
    public GameTitle getGameTitleById(Long gameId) {
        log.info("Fetching game title with id {}", gameId);
        return findGameTitle(gameId);
    }

    @Override
    public List<GameTitle> getGameTitlesByGenre(String genre) {
        log.info("Fetching game titles by genre {}", genre);
        return gameTitleRepository.findByGenreIgnoreCase(genre);
    }

    @Override
    public List<GameTitle> getGameTitlesByPlatform(String platform) {
        log.info("Fetching game titles by platform {}", platform);
        return gameTitleRepository.findByPlatformSupportedContainingIgnoreCase(platform);
    }

    @Override
    public List<Map<String, Object>> getGameTitlesWithHighestActiveTournaments() {
        log.info("Fetching game titles with the highest number of active tournaments");

        // Step 1: count active tournaments for each game
        List<Tournament> activeTournaments = tournamentRepository.findByCurrentStatusIn(
                List.of(TournamentStatus.REGISTRATION_OPEN, TournamentStatus.ONGOING));

        Map<Long, Long> activeCounts = new HashMap<>();
        for (Tournament tournament : activeTournaments) {
            Long gameId = tournament.getGameTitle().getGameId();
            activeCounts.put(gameId, activeCounts.getOrDefault(gameId, 0L) + 1);
        }

        // Step 2: sort game titles by active tournament count (highest first)
        List<GameTitle> gameTitles = new ArrayList<>(gameTitleRepository.findAll());
        gameTitles.sort((a, b) -> Long.compare(
                activeCounts.getOrDefault(b.getGameId(), 0L),
                activeCounts.getOrDefault(a.getGameId(), 0L)));

        // Step 3: build the response
        List<Map<String, Object>> result = new ArrayList<>();
        for (GameTitle gameTitle : gameTitles) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("gameId", gameTitle.getGameId());
            row.put("gameTitle", gameTitle.getGameTitle());
            row.put("genre", gameTitle.getGenre());
            row.put("activeTournaments", activeCounts.getOrDefault(gameTitle.getGameId(), 0L));
            result.add(row);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getGameTitlePopularityRankings() {
        log.info("Fetching game title popularity rankings");
        List<GameTitle> gameTitles = gameTitleRepository.findAll(Sort.by(Sort.Direction.DESC, "totalTeams"));

        List<Map<String, Object>> result = new ArrayList<>();
        for (GameTitle gameTitle : gameTitles) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("gameId", gameTitle.getGameId());
            row.put("gameTitle", gameTitle.getGameTitle());
            row.put("genre", gameTitle.getGenre());
            row.put("totalTeams", gameTitle.getTotalTeams());
            row.put("totalTournaments", gameTitle.getTotalTournaments());
            result.add(row);
        }
        return result;
    }

    @Override
    public GameTitle getGameTitleByManager(String username) {
        log.info("Fetching game title for manager {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new InvalidEntityException("User " + username + " is not found"));

        Team team = user.getManagedTeam();
        if (team == null) {
            throw new InvalidEntityException("No team is assigned to manager " + username);
        }
        return team.getGameTitle();
    }

    private GameTitle findGameTitle(Long gameId) {
        return gameTitleRepository.findById(gameId)
                .orElseThrow(() -> new InvalidEntityException("Game Id " + gameId + " is not found"));
    }
}