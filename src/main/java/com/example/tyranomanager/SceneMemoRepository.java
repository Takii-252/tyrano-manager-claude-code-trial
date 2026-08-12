package com.example.tyranomanager;

import org.springframework.data.jpa.repository.*;
import java.util.Optional;

public interface SceneMemoRepository extends JpaRepository<SceneMemo, Long> {

    Optional<SceneMemo> findBySceneName(String sceneName);

    void deleteBySceneName(String sceneName);
}
