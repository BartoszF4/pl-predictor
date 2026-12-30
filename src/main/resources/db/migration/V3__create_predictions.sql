CREATE TABLE predictions (
                             id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                             user_id BIGINT NOT NULL REFERENCES users (id),
                             match_id BIGINT NOT NULL REFERENCES matches (id),
                             home_goals INTEGER NOT NULL,
                             away_goals INTEGER NOT NULL,
                             UNIQUE (user_id, match_id)
);