CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE author_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    pen_name VARCHAR(150) NOT NULL,
    proof_url VARCHAR(500) NOT NULL,
    bio TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    admin_note VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP NULL,
    version BIGINT NOT NULL DEFAULT 0,
    pending_user_id BIGINT GENERATED ALWAYS AS (IF(status = 'PENDING', user_id, NULL)) VIRTUAL,
    CONSTRAINT fk_author_requests_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT uq_author_requests_pending_user UNIQUE (pending_user_id)
);

CREATE TABLE books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    genre VARCHAR(100),
    isbn VARCHAR(20) UNIQUE,
    description TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    deleted_at TIMESTAMP NULL,
    added_by_user_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_books_added_by FOREIGN KEY (added_by_user_id) REFERENCES users(id)
);

CREATE TABLE user_books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'TO_READ',
    added_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_books_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_user_books_book FOREIGN KEY (book_id) REFERENCES books(id),
    CONSTRAINT uq_user_books_user_book UNIQUE (user_id, book_id)
);

CREATE TABLE reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    rating INT NOT NULL,
    raw_notes TEXT,
    polished_review TEXT,
    tagline VARCHAR(255),
    has_spoilers BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_reviews_book FOREIGN KEY (book_id) REFERENCES books(id),
    CONSTRAINT uq_reviews_user_book UNIQUE (user_id, book_id),
    CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5)
);

CREATE TABLE review_mood_tags (
    review_id BIGINT NOT NULL,
    tag VARCHAR(50) NOT NULL,
    PRIMARY KEY (review_id, tag),
    CONSTRAINT fk_mood_tags_review FOREIGN KEY (review_id) REFERENCES reviews(id) ON DELETE CASCADE
);