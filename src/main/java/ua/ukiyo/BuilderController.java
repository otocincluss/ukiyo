package ua.ukiyo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/builder")
public class BuilderController {

    private final BuilderRepository repository;

    public BuilderController(BuilderRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public BuilderOptions getBuilderOptions() {
        return repository.findAll();
    }
}