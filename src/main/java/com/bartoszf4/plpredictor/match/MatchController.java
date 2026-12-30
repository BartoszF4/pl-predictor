package com.bartoszf4.plpredictor.match;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchRepository repository;

    public MatchController(MatchRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<MatchResponse> findAll() {
        return repository.findAllByOrderByKickoffAsc().stream()
                .map(MatchResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MatchResponse create(@Valid @RequestBody CreateMatchRequest request) {
        Match match = new Match(request.homeTeam(), request.awayTeam(), request.kickoff());
        return MatchResponse.from(repository.save(match));
    }
    @PutMapping("/{id}/result")
    public MatchResponse setResult(@PathVariable Long id, @Valid @RequestBody ResultRequest request) {
        Match match = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found"));
        if (!match.hasStarted()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Match has not started yet");
        }
        match.setResult(request.homeGoals(), request.awayGoals());
        return MatchResponse.from(repository.save(match));
    }
}