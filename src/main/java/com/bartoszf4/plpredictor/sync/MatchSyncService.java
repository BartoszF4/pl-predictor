package com.bartoszf4.plpredictor.sync;

import com.bartoszf4.plpredictor.match.Match;
import com.bartoszf4.plpredictor.match.MatchRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MatchSyncService {

    private static final Logger log = LoggerFactory.getLogger(MatchSyncService.class);

    private final MatchRepository repository;
    private final String apiKey;
    private final RestClient client = RestClient.create("https://api.football-data.org/v4");

    public MatchSyncService(MatchRepository repository, @Value("${football.api.key}") String apiKey) {
        this.repository = repository;
        this.apiKey = apiKey;
    }

    @Scheduled(initialDelay = 5_000, fixedDelay = 900_000)
    public void sync() {
        if (apiKey.isBlank()) {
            return;
        }
        try {
            ExternalMatches response = client.get()
                    .uri("/competitions/PL/matches")
                    .header("X-Auth-Token", apiKey)
                    .retrieve()
                    .body(ExternalMatches.class);
            save(Objects.requireNonNull(response));
        } catch (RestClientException exception) {
            log.warn("Match sync failed: {}", exception.getMessage());
        }
    }

    private void save(ExternalMatches response) {
        Map<Long, Match> existing = repository.findAll().stream()
                .filter(match -> match.getExternalId() != null)
                .collect(Collectors.toMap(Match::getExternalId, Function.identity()));

        repository.saveAll(response.matches().stream()
                .map(external -> merge(existing.get(external.id()), external))
                .toList());
        log.info("Synced {} matches", response.matches().size());
    }

    private Match merge(Match match, ExternalMatches.ExternalMatch external) {
        if (match == null) {
            match = new Match(external.homeTeam().shortName(), external.awayTeam().shortName(), external.utcDate());
            match.linkTo(external.id());
        }
        match.reschedule(external.utcDate());
        ExternalMatches.Goals goals = external.score().fullTime();
        if ("FINISHED".equals(external.status()) && goals.home() != null && goals.away() != null) {
            match.setResult(goals.home(), goals.away());
        }
        return match;
    }
}