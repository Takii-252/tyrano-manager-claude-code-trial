package com.example.tyranomanager;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appearances")
public class CharacterAppearanceController {

    CharacterAppearanceRepository characterAppearanceRepository;

    public CharacterAppearanceController(CharacterAppearanceRepository characterAppearanceRepository) {

        this.characterAppearanceRepository = characterAppearanceRepository;
    }

    @GetMapping
    public List<CharacterAppearance> getCharacterAppearances() {

        return characterAppearanceRepository.findAll();
    }

    @GetMapping("/search/character")
    public List<CharacterAppearance> searchByCharacterName(

            @RequestParam String characterName

    ) {

        return characterAppearanceRepository.findByCharacterName(characterName);
    }

    @GetMapping("/search/scene")
    public List<CharacterAppearance> searchBySceneName(

            @RequestParam String sceneName

    ) {

        return characterAppearanceRepository.findBySceneName(sceneName);
    }

    @PostMapping
    public void addAppearance(@RequestBody CharacterAppearance newAppearance) {

        characterAppearanceRepository.save(newAppearance);
    }

    @DeleteMapping("/{id}")
    public void deleteAppearance(@PathVariable Long id) {

        characterAppearanceRepository.deleteById(id);
    }

    @PutMapping("/{id}")
    public void putAppearanc(@PathVariable Long id, @RequestBody CharacterAppearance updatedData) {

        updatedData.id = id;

        characterAppearanceRepository.save(updatedData);
    }
}
