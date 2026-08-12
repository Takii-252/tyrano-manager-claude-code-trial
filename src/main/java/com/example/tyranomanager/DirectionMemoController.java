package com.example.tyranomanager;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/direction-memos")
public class DirectionMemoController {

    DirectionMemoRepository directionMemoRepository;

    public DirectionMemoController(DirectionMemoRepository directionMemoRepository) {
        this.directionMemoRepository = directionMemoRepository;
    }

    @GetMapping
    public List<DirectionMemo> getDirectionMemos() {
        return directionMemoRepository.findAll();
    }

    @GetMapping("/search/tag")
    public List<DirectionMemo> searchByTag(@RequestParam String tag) {
        return directionMemoRepository.findByTag(tag);
    }

    @PostMapping
    public void addDirectionMemo(@RequestBody DirectionMemo newMemo) {
        directionMemoRepository.save(newMemo);
    }

    @PutMapping("/{id}")
    public void putDirectionMemo(@PathVariable Long id, @RequestBody DirectionMemo updatedData) {
        updatedData.id = id;
        directionMemoRepository.save(updatedData);
    }

    @DeleteMapping("/{id}")
    public void deleteDirectionMemo(@PathVariable Long id) {
        directionMemoRepository.deleteById(id);
    }
}
