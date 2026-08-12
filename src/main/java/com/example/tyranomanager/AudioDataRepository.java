package com.example.tyranomanager;

import org.springframework.data.jpa.repository.*;

import java.util.List;

public interface AudioDataRepository extends JpaRepository<AudioData, Long> {

    List<AudioData> findBySceneName(String sceneName);

    void deleteBySceneName(String sceneName);
}
