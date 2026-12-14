PRAGMA foreign_keys = ON;
BEGIN;
CREATE TABLE Customer (
    customer_id INTEGER PRIMARY KEY,
    name TEXT NOT NULL
) STRICT;
CREATE TABLE Employee (
    employee_id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    role TEXT NOT NULL,
    speed REAL CHECK (speed > 0)
) STRICT;
CREATE TABLE Language (
    language_code TEXT PRIMARY KEY,
    name TEXT NOT NULL
) STRICT;
CREATE TABLE Competence (
    employee_id INTEGER NOT NULL REFERENCES Employee,
    language_code TEXT NOT NULL REFERENCES Language,
    PRIMARY KEY (employee_id, language_code)
) STRICT;
CREATE TABLE Project (
    project_id INTEGER PRIMARY KEY,
    title TEXT NOT NULL,
    customer_id INTEGER NOT NULL REFERENCES Customer,
    manager_id INTEGER NOT NULL REFERENCES Employee,
    source_language_code TEXT NOT NULL REFERENCES Language,
    deadline TEXT NOT NULL,
    status TEXT NOT NULL,
    weighted_words REAL CHECK (weighted_words >= 0),
    total_cost INTEGER CHECK (total_cost >= 0) -- сотые доли денежной единицы
) STRICT;
CREATE TABLE Segment (
    segment_id INTEGER PRIMARY KEY,
    project_id INTEGER NOT NULL REFERENCES Project,
    file_name TEXT NOT NULL,
    resource_key TEXT NOT NULL,
    source_text TEXT NOT NULL,
    word_count INTEGER NOT NULL CHECK (word_count >= 0),
    max_length INTEGER CHECK (max_length >= 0),
    UNIQUE (project_id, file_name, resource_key)
) STRICT;
CREATE TABLE Translation (
    translation_id INTEGER PRIMARY KEY,
    segment_id INTEGER NOT NULL REFERENCES Segment,
    language_code TEXT NOT NULL REFERENCES Language,
    translator_id INTEGER NOT NULL,
    target_text TEXT NOT NULL,
    status TEXT NOT NULL,
    match_type TEXT,
    is_approved INTEGER NOT NULL DEFAULT 0 CHECK (is_approved IN (0, 1)),
    UNIQUE (segment_id, language_code),
    FOREIGN KEY (translator_id, language_code) REFERENCES Competence
) STRICT;
CREATE TABLE Defect (
    defect_id INTEGER PRIMARY KEY,
    translation_id INTEGER NOT NULL REFERENCES Translation,
    tester_id INTEGER REFERENCES Employee,
    code TEXT NOT NULL,
    description TEXT NOT NULL
) STRICT;
CREATE TABLE Term (
    term_id INTEGER PRIMARY KEY,
    project_id INTEGER NOT NULL REFERENCES Project,
    language_code TEXT NOT NULL REFERENCES Language,
    source_term TEXT NOT NULL,
    target_term TEXT NOT NULL,
    UNIQUE (project_id, language_code, source_term)
) STRICT;
CREATE VIEW ProjectMemory AS
SELECT current.project_id, t.language_code, s.source_text, t.target_text
FROM Project AS current
JOIN Project AS prior ON prior.customer_id = current.customer_id
    AND prior.source_language_code = current.source_language_code
JOIN Segment AS s ON s.project_id = prior.project_id
JOIN Translation AS t ON t.segment_id = s.segment_id AND t.is_approved = 1;
COMMIT;
