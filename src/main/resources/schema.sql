DROP TABLE IF EXISTS handover_records;
DROP TABLE IF EXISTS item_claims;
DROP TABLE IF EXISTS loss_reports;
DROP TABLE IF EXISTS found_items;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
                       id    BIGSERIAL PRIMARY KEY,
                       name  VARCHAR(100) NOT NULL,
                       email VARCHAR(100) NOT NULL UNIQUE,
                       phone VARCHAR(20)
);

CREATE TABLE found_items (
                             id          BIGSERIAL PRIMARY KEY,
                             description VARCHAR(500) NOT NULL,
                             category    VARCHAR(50),
                             location    VARCHAR(100),
                             status      VARCHAR(20) NOT NULL DEFAULT 'FOUND'
                                 CHECK (status IN ('FOUND', 'CLAIMED', 'HANDED_OVER')),
                             text        VARCHAR(500)
);

CREATE TABLE loss_reports (
                              id          BIGSERIAL PRIMARY KEY,
                              user_id     BIGINT NOT NULL REFERENCES users(id),
                              description VARCHAR(500) NOT NULL,
                              category    VARCHAR(50),
                              status      VARCHAR(20) NOT NULL DEFAULT 'OPEN'
                                  CHECK (status IN ('OPEN', 'CLOSED'))
);

CREATE TABLE item_claims (
                             id             BIGSERIAL PRIMARY KEY,
                             loss_report_id BIGINT NOT NULL REFERENCES loss_reports(id),
                             found_item_id  BIGINT NOT NULL REFERENCES found_items(id),
                             evidence       VARCHAR(500),
                             status         VARCHAR(20) NOT NULL DEFAULT 'SUBMITTED'
                                 CHECK (status IN ('SUBMITTED', 'APPROVED', 'REJECTED'))
);

CREATE TABLE handover_records (
                                  id            BIGSERIAL PRIMARY KEY,
                                  claim_id      BIGINT NOT NULL UNIQUE REFERENCES item_claims(id),
                                  handover_date VARCHAR(50) NOT NULL,
                                  confirmed     BOOLEAN NOT NULL DEFAULT FALSE
);
