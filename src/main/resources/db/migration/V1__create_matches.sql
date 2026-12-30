CREATE TABLE matches (
                         id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         home_team VARCHAR(255) NOT NULL,
                         away_team VARCHAR(255) NOT NULL,
                         kickoff TIMESTAMPTZ NOT NULL,
                         home_goals INTEGER,
                         away_goals INTEGER
);