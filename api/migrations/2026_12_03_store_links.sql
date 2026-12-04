-- Store install links shown at the very top of the landing page.
-- Additive migration. Rollback: DROP TABLE store_links;
--
-- enabled = 0 keeps a store hidden without deleting its URL. sort_order is
-- ascending. The site reads only enabled rows through api/store_links.php;
-- the admin panel is the only writer.

CREATE TABLE IF NOT EXISTS store_links (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    slug        VARCHAR(40) NOT NULL,
    label       VARCHAR(80) NOT NULL,
    url         VARCHAR(255) NOT NULL,
    enabled     TINYINT(1) NOT NULL DEFAULT 0,
    sort_order  INT NOT NULL DEFAULT 0,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uq_store_slug (slug),
    INDEX idx_store_enabled (enabled, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Myket is live; Bazaar stays hidden until the package is published there.
-- INSERT IGNORE is intentional: the live MariaDB rejects the
-- `INSERT ... SELECT ... WHERE NOT EXISTS` form without a FROM clause, and
-- the unique slug already makes a repeat run safe.
INSERT IGNORE INTO store_links (slug, label, url, enabled, sort_order)
VALUES ('myket', 'مایکت', 'https://myket.ir/app/ir.amiraligrr.blockboom', 1, 10);

INSERT IGNORE INTO store_links (slug, label, url, enabled, sort_order)
VALUES ('bazaar', 'بازار', 'https://cafebazaar.ir/app/ir.amiraligrr.blockboom', 0, 20);
