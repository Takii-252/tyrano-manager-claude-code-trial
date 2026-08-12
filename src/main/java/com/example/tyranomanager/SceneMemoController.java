package com.example.tyranomanager;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/memos")
public class SceneMemoController {
    SceneMemoRepository sceneMemoRepository;

    public SceneMemoController(SceneMemoRepository sceneMemoRepository) {
        this.sceneMemoRepository = sceneMemoRepository;
    }

    @GetMapping
    public List<SceneMemo> getSceneMemo() {
        return sceneMemoRepository.findAll();
    }

    @GetMapping("/search/scene")
    public Optional<SceneMemo> searchBySceneName(@RequestParam String sceneName) {
        return sceneMemoRepository.findBySceneName(sceneName);
    }

    @PostMapping
    public void saveSceneMemo(@RequestBody SceneMemo newSceneMemo) {
        sceneMemoRepository.save(newSceneMemo);
    }

    @PutMapping("/{id}")
    public void putSceneMemo(@PathVariable Long id, @RequestBody SceneMemo updatedData) {
        updatedData.id = id;
        sceneMemoRepository.save(updatedData);
    }

    @DeleteMapping("/{id}")
    public void deleteSceneMemo(@PathVariable Long id) {
        sceneMemoRepository.deleteById(id);
    }
}
