CREATE TABLE courses (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    institution_id BIGINT NOT NULL,

    CONSTRAINT fk_courses_institution
        FOREIGN KEY (institution_id)
        REFERENCES institutions(id)
);