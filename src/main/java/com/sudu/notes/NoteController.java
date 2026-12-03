package com.sudu.notes;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/notes")
class NoteController {
    private final NoteRepository repository;

    NoteController(NoteRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    List<Note> list() {
        return repository.findAllByOrderByUpdatedAtDescIdDesc();
    }

    @GetMapping("/{id}")
    Note get(@PathVariable long id) {
        return findNote(id);
    }

    @PostMapping
    ResponseEntity<Note> create(@Valid @RequestBody NoteInput input) {
        Note note = repository.save(new Note(input.title(), input.content()));
        return ResponseEntity.created(URI.create("/api/notes/" + note.getId())).body(note);
    }

    @PutMapping("/{id}")
    @Transactional
    Note update(@PathVariable long id, @Valid @RequestBody NoteInput input) {
        Note note = findNote(id);
        note.update(input.title(), input.content());
        return repository.saveAndFlush(note);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    void delete(@PathVariable long id) {
        repository.delete(findNote(id));
    }

    private Note findNote(long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));
    }

    record NoteInput(
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 10000) String content
    ) {}
}
