package com.arenasync.repository;

import com.arenasync.entity.GameTitle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameTitleRepository extends JpaRepository<GameTitle, Long> {

    List<GameTitle> findByGenreIgnoreCase(String genre);

    List<GameTitle> findByPlatformSupportedContainingIgnoreCase(String platform);
}

