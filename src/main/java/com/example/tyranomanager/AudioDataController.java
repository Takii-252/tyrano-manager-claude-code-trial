package com.example.tyranomanager;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/audio")
public class AudioDataController {
    AudioDataRepository audioDataRepository;

    public AudioDataController(AudioDataRepository audioDataRepository) {

        this.audioDataRepository = audioDataRepository;
    }

    @GetMapping
    public List<AudioData> getAudioData() {

        return audioDataRepository.findAll();
    }

    @GetMapping("/search/scene")
    public List<AudioData> searchBySceneName(

            @RequestParam String sceneName

    ) {

        return audioDataRepository.findBySceneName(sceneName);
    }

    @PostMapping
    public void saveAudioData(@RequestBody AudioData newAudioData) {

        audioDataRepository.save(newAudioData);
    }

    @PutMapping("/{id}")
    public void putAudioData(@PathVariable Long id, @RequestBody AudioData updatedData) {

        updatedData.id = id;

        audioDataRepository.save(updatedData);
    }

    @DeleteMapping("/{id}")
    public void deleteAudioData(@PathVariable Long id) {

        audioDataRepository.deleteById(id);
    }
}
