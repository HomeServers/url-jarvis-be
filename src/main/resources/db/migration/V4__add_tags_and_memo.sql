-- URL 메모 (사용자가 직접 남기는 코멘트)
ALTER TABLE urls ADD COLUMN memo TEXT;

-- 태그 (사용자별로 독립, 이름은 정규화된 소문자로 저장)
CREATE TABLE tags (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id),
    name            VARCHAR(30) NOT NULL,
    color           VARCHAR(20),
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),

    UNIQUE (user_id, name)
);

CREATE INDEX idx_tags_user_id ON tags(user_id);

-- URL - 태그 N:M 연결
CREATE TABLE url_tags (
    url_id          BIGINT NOT NULL REFERENCES urls(id) ON DELETE CASCADE,
    tag_id          BIGINT NOT NULL REFERENCES tags(id) ON DELETE CASCADE,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),

    PRIMARY KEY (url_id, tag_id)
);

-- 태그로 URL을 역방향 조회할 때 사용 (PK가 url_id 선두라 tag_id 단독 조회는 인덱스가 필요)
CREATE INDEX idx_url_tags_tag_id ON url_tags(tag_id);

-- 메모 청크(chunk_index = -1)를 URL당 1건으로 강제
CREATE UNIQUE INDEX uq_url_chunks_memo ON url_chunks(url_id) WHERE chunk_index = -1;
