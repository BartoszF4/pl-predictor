package com.bartoszf4.plpredictor.prediction;

import com.bartoszf4.plpredictor.match.Match;
import com.bartoszf4.plpredictor.user.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    Optional<Prediction> findByUserAndMatch(AppUser user, Match match);

    @Query("select p from Prediction p join fetch p.user join fetch p.match")
    List<Prediction> findAllWithUserAndMatch();

    @Query("select p from Prediction p join fetch p.match where p.user.username = :username")
    List<Prediction> findAllByUsername(String username);
}