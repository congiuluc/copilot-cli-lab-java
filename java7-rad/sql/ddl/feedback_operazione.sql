-- =====================================================================
-- Banca Demo Home Banking - feedback distinta (situazione in produzione)
-- DDL di riferimento delle tabelle della funzionalita, sintassi Oracle.
--
-- Questo file descrive lo schema ATTUALE: non va eseguito di nuovo.
-- Ogni modifica di schema si consegna ai DBA come script separato in
-- sql/dba/AAAAMMGG_<descrizione>.sql (vedi sql/dba/LEGGIMI.md).
--
-- Nota DB2: VARCHAR2 -> VARCHAR, NUMBER(p,s) -> DECIMAL(p,s),
-- NUMBER(1) -> SMALLINT; COMMENT ON e' supportato con la stessa sintassi.
-- La tabella DISTINTA appartiene alla piattaforma dispositiva e non e'
-- gestita da questo modulo.
-- =====================================================================

CREATE TABLE HB_FEEDBACK_OPERAZIONE (
    COD_CONTRATTO      VARCHAR2(20)    NOT NULL,
    NUM_DISTINTA       NUMBER(12)      NOT NULL,
    FEEDBACK           NUMBER(1)       NOT NULL,
    NOTE               VARCHAR2(1000),
    TIPO_DISTINTA      VARCHAR2(10),
    TOTALE_IMPORTO     NUMBER(17,2),
    DATA_INSERIMENTO   TIMESTAMP       NOT NULL,
    DIVISA             VARCHAR2(3),
    TIPO_LOGIN         VARCHAR2(1)     NOT NULL,
    TAGS               VARCHAR2(200),
    COD_UTENTE         VARCHAR2(30)    NOT NULL,
    COD_SERVIZIO       VARCHAR2(10),
    TIPO_DISPOSIZIONE  VARCHAR2(30),
    USER_AGENT         VARCHAR2(200),
    CONSTRAINT PK_HB_FEEDBACK_OPERAZIONE PRIMARY KEY (COD_CONTRATTO, NUM_DISTINTA)
);

CREATE INDEX IX_HB_FEEDBACK_OPERAZIONE_UTENTE ON HB_FEEDBACK_OPERAZIONE (COD_UTENTE, DATA_INSERIMENTO);

COMMENT ON TABLE HB_FEEDBACK_OPERAZIONE IS 'Feedback del cliente sulle distinte di pagamento (solo App)';
COMMENT ON COLUMN HB_FEEDBACK_OPERAZIONE.FEEDBACK IS 'Voto da 1 (pessimo) a 5 (ottimo)';
COMMENT ON COLUMN HB_FEEDBACK_OPERAZIONE.TIPO_DISTINTA IS 'Copiato dalla distinta al momento dell''inserimento';
COMMENT ON COLUMN HB_FEEDBACK_OPERAZIONE.TOTALE_IMPORTO IS 'Copiato dalla distinta al momento dell''inserimento';
COMMENT ON COLUMN HB_FEEDBACK_OPERAZIONE.TIPO_LOGIN IS 'Canale di provenienza: sempre A (App)';
COMMENT ON COLUMN HB_FEEDBACK_OPERAZIONE.TAGS IS 'Tag selezionati dal cliente, separati da virgola';

CREATE TABLE HB_FEEDBACK_TIPO_OPERAZIONE (
    TIPO_DISPOSIZIONE  VARCHAR2(30)    NOT NULL,
    DESCRIZIONE        VARCHAR2(100),
    ABILITATO          CHAR(1)         DEFAULT 'S' NOT NULL,
    CONSTRAINT PK_FEEDBACK_TIPO_DISP PRIMARY KEY (TIPO_DISPOSIZIONE)
);

COMMENT ON TABLE HB_FEEDBACK_TIPO_OPERAZIONE IS 'Tipi di disposizione per cui l''App puo'' inviare un feedback';

INSERT INTO HB_FEEDBACK_TIPO_OPERAZIONE (TIPO_DISPOSIZIONE, DESCRIZIONE, ABILITATO) VALUES ('BONIFICI', 'Bonifico SEPA / ordinario', 'S');
INSERT INTO HB_FEEDBACK_TIPO_OPERAZIONE (TIPO_DISPOSIZIONE, DESCRIZIONE, ABILITATO) VALUES ('BONIFICI_RICORRENTI', 'Bonifico ricorrente / permanente', 'S');
INSERT INTO HB_FEEDBACK_TIPO_OPERAZIONE (TIPO_DISPOSIZIONE, DESCRIZIONE, ABILITATO) VALUES ('GIROCONTO', 'Giroconto tra rapporti dello stesso cliente', 'S');
INSERT INTO HB_FEEDBACK_TIPO_OPERAZIONE (TIPO_DISPOSIZIONE, DESCRIZIONE, ABILITATO) VALUES ('F24', 'Pagamento modello F24', 'N');
INSERT INTO HB_FEEDBACK_TIPO_OPERAZIONE (TIPO_DISPOSIZIONE, DESCRIZIONE, ABILITATO) VALUES ('RICARICHE', 'Ricariche telefoniche/prepagate', 'N');
COMMIT;
