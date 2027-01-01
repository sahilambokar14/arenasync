package com.arenasync.service;

import com.arenasync.entity.GameTitle;
import java.util.List;
import java.util.Map;

public interface GameTitleService {

    GameTitle addGameTitle(GameTitle gameTitle);

    GameTitle updateActiveStatus(Long gameId, Boolean isActive);

    GameTitle updatePlatformSupport(Long gameId, String platformSupported);

    List<GameTitle> getAllGameTitles();

    GameTitle getGameTitleById(Long gameId);

    List<GameTitle> getGameTitlesByGenre(String genre);

    List<GameTitle> getGameTitlesByPlatform(String platform);

    List<Map<String, Object>> getGameTitlesWithHighestActiveTournaments();

    List<Map<String, Object>> getGameTitlePopularityRankings();

    GameTitle getGameTitleByManager(String username);
}