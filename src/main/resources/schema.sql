CREATE TABLE IF NOT EXISTS project(
    id INTEGER PRIMARY KEY AUTO_INCREMENT,
    name TEXT,
    budget DOUBLE
);

CREATE TABLE IF NOT EXISTS researcher(
    id INTEGER PRIMARY KEY AUTO_INCREMENT,
    name TEXT,
    specialization TEXT
);

CREATE TABLE IF NOT EXISTS researcher_project(
    projectId INTEGER,
    researcherId INTEGER,
    PRIMARY KEY (projectId,researcherId),
    FOREIGN KEY(projectId) REFERENCES project(id),
    FOREIGN KEY(researcherId) REFERENCES researcher(id)
);