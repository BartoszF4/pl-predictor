package com.bartoszf4.plpredictor.prediction;

import com.bartoszf4.plpredictor.match.Match;
import com.bartoszf4.plpredictor.match.MatchRepository;
import com.bartoszf4.plpredictor.scoring.PointsCalculator;
import com.bartoszf4.plpredictor.scoring.Score;
import com.bartoszf4.plpredictor.user.AppUser;
import com.bartoszf4.plpredictor.user.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PredictionService {

    private final PredictionRepository predictions;
    private final MatchRepository matches;
    private final AppUserRepository users;
    private final PointsCalculator calculator;

    public PredictionService(PredictionRepository predictions, MatchRepository matches,
                             AppUserRepository users, PointsCalculator calculator) {
        this.predictions = predictions;
        this.matches = matches;
        this.users = users;
        this.calculator = calculator;
    }

    public void save(String username, Long matchId, PredictionRequest request) {
        Match match = matches.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found"));
        if (match.hasStarted()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Match has already started");
        }
        AppUser user = users.findByUsername(username).orElseThrow();
        Prediction prediction = predictions.findByUserAndMatch(user, match)
                .orElseGet(() -> new Prediction(user, match));
        prediction.setScore(request.homeGoals(), request.awayGoals());
        predictions.save(prediction);
    }

    public List<LeaderboardEntry> leaderboard() {
        return predictions.findAllWithUserAndMatch().stream()
                .filter(prediction -> prediction.getMatch().hasResult())
                .collect(Collectors.groupingBy(
                        prediction -> prediction.getUser().getUsername(),
                        Collectors.summingInt(this::points)))
                .entrySet().stream()
                .map(entry -> new LeaderboardEntry(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingInt(LeaderboardEntry::points).reversed()
                        .thenComparing(LeaderboardEntry::username))
                .toList();
    }

    private int points(Prediction prediction) {
        Match match = prediction.getMatch();
        return calculator.calculate(
                new Score(prediction.getHomeGoals(), prediction.getAwayGoals()),
                new Score(match.getHomeGoals(), match.getAwayGoals()));
    }
    public List<MyPrediction> findByUsername(String username) {
        return predictions.findAllByUsername(username).stream()
                .map(p -> new MyPrediction(p.getMatch().getId(), p.getHomeGoals(), p.getAwayGoals()))
                .toList();
    }
}