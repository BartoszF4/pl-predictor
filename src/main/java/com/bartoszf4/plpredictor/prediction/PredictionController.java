package com.bartoszf4.plpredictor.prediction;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PredictionController {

    private final PredictionService service;

    public PredictionController(PredictionService service) {
        this.service = service;
    }

    @PutMapping("/matches/{matchId}/prediction")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(@PathVariable Long matchId, @Valid @RequestBody PredictionRequest request,
                     Principal principal) {
        service.save(principal.getName(), matchId, request);
    }

    @GetMapping("/leaderboard")
    public List<LeaderboardEntry> leaderboard() {
        return service.leaderboard();
    }
    @GetMapping("/predictions/me")
    public List<MyPrediction> mine(Principal principal) {
        return service.findByUsername(principal.getName());
    }
}