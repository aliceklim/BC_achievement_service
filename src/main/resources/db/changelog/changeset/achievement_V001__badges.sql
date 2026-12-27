CREATE TABLE activity_total (
    user_id UUID NOT NULL,
    type VARCHAR(32) NOT NULL,
    total BIGINT NOT NULL,
    counted_at TIMESTAMPTZ NOT NULL,

    PRIMARY KEY (user_id, type)
);

CREATE TABLE earned_badge (
    user_id UUID NOT NULL,
    badge VARCHAR(64) NOT NULL,
    earned_at TIMESTAMPTZ NOT NULL,

    PRIMARY KEY (user_id, badge)
);
