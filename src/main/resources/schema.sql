DROP SCHEMA IF EXISTS cosmos CASCADE;
CREATE SCHEMA cosmos;

CREATE TABLE cosmos.worker (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    number_phone VARCHAR(20),
    rank VARCHAR(50)
);

CREATE TABLE cosmos.crew (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    crew_name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE cosmos.worker_crew (
    worker_id INT NOT NULL REFERENCES cosmos.worker(id) ON DELETE CASCADE,
    crew_id INT NOT NULL REFERENCES cosmos.crew(id) ON DELETE CASCADE,
    PRIMARY KEY (worker_id, crew_id)
);

CREATE TABLE cosmos.capsule_type (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    class VARCHAR(50) NOT NULL UNIQUE,
    price NUMERIC(10,2) NOT NULL CHECK (price >= 0)
);

CREATE TABLE cosmos.ship (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type_ship VARCHAR(100) NOT NULL,
    crew_id INT NOT NULL REFERENCES cosmos.crew(id) ON DELETE RESTRICT
);

CREATE TABLE cosmos.ship_capsule (
    ship_id INT NOT NULL REFERENCES cosmos.ship(id) ON DELETE CASCADE,
    capsule_type_id INT NOT NULL REFERENCES cosmos.capsule_type(id) ON DELETE RESTRICT,
    quantity INT NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (ship_id, capsule_type_id)
);

CREATE TABLE cosmos.results (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    stage VARCHAR(50) NOT NULL,
    result VARCHAR(50) NOT NULL,
    UNIQUE(stage, result)
);

CREATE TABLE cosmos.luggage (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    mass NUMERIC(10,2) NOT NULL CHECK (mass > 0),
    food VARCHAR(100),
    client_id INT UNIQUE
);

CREATE TABLE cosmos.race (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ship_id INT NOT NULL REFERENCES cosmos.ship(id) ON DELETE RESTRICT,
    direction VARCHAR(100) NOT NULL CHECK (direction IN ('Mars', 'Moon', 'Earth Orbit'))
);

CREATE TABLE cosmos.clients (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    luggage_id INT NOT NULL REFERENCES cosmos.luggage(id) ON DELETE RESTRICT,
    result_centrifuge INT REFERENCES cosmos.results(id),
    result_nevesomost INT REFERENCES cosmos.results(id),
    result_psychology INT REFERENCES cosmos.results(id)
);

ALTER TABLE cosmos.luggage
ADD CONSTRAINT fk_luggage_client FOREIGN KEY (client_id) REFERENCES cosmos.clients(id) ON DELETE SET NULL;

CREATE TABLE cosmos.tickets (
    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    client_id INT NOT NULL REFERENCES cosmos.clients(id) ON DELETE CASCADE,
    race_id INT NOT NULL REFERENCES cosmos.race(id) ON DELETE CASCADE,
    capsule_type_id INT REFERENCES cosmos.capsule_type(id),
    final_price NUMERIC(10,2),
    UNIQUE(race_id, client_id)
);

CREATE INDEX idx_worker_crew_worker ON cosmos.worker_crew(worker_id);
CREATE INDEX idx_worker_crew_crew ON cosmos.worker_crew(crew_id);
CREATE INDEX idx_ship_crew ON cosmos.ship(crew_id);
CREATE INDEX idx_ship_capsule_ship ON cosmos.ship_capsule(ship_id);
CREATE INDEX idx_ship_capsule_type ON cosmos.ship_capsule(capsule_type_id);
CREATE INDEX idx_race_ship ON cosmos.race(ship_id);
CREATE INDEX idx_clients_luggage ON cosmos.clients(luggage_id);
CREATE INDEX idx_luggage_client ON cosmos.luggage(client_id);
CREATE INDEX idx_tickets_client ON cosmos.tickets(client_id);
CREATE INDEX idx_tickets_race ON cosmos.tickets(race_id);