CREATE TABLE IF NOT EXISTS site (
  id            VARCHAR(36) PRIMARY KEY,
  title         VARCHAR(255) NOT NULL,
  url           VARCHAR(512) NOT NULL UNIQUE,
  description   TEXT NULL,
  image_url     VARCHAR(512) NULL,
  order_index   INT NOT NULL DEFAULT 0,
  total_visits  BIGINT NOT NULL DEFAULT 0,
  created_at    DATETIME NOT NULL,
  updated_at    DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS global_stat (
  id           INT PRIMARY KEY,
  portal_views BIGINT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT IGNORE INTO global_stat (id, portal_views) VALUES (1, 0);

CREATE TABLE IF NOT EXISTS admin_user (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  username      VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  enabled       TINYINT(1) NOT NULL DEFAULT 1,
  created_at    DATETIME NOT NULL,
  updated_at    DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;