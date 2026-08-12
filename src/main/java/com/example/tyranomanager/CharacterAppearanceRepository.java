package com.example.tyranomanager;

import org.springframework.data.jpa.repository.*;

import java.util.List;

public interface CharacterAppearanceRepository extends JpaRepository<CharacterAppearance, Long> {

    List<CharacterAppearance> findByCharacterName(String characterName);

    List<CharacterAppearance> findBySceneName(String sceneName);

    void deleteBySceneName(String sceneName);
}
