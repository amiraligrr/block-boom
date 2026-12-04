<?php
/**
 * store_links.php — public store install links for the landing page.
 *
 * Only enabled rows are returned, ordered by the panel's sort_order. The site
 * renders this list at the very top and hides the bar when the list is empty.
 * Writes happen only in admin/stores.php.
 */
require_once __DIR__ . '/db.php';

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') { jsonResponse(['ok' => true]); }
if ($_SERVER['REQUEST_METHOD'] !== 'GET') { jsonResponse(['error' => 'Method not allowed'], 405); }

try {
    $pdo = getPDO();
    $rows = $pdo->query(
        "SELECT id, slug, label, url, sort_order
           FROM store_links
          WHERE enabled = 1
          ORDER BY sort_order ASC, id ASC
          LIMIT 10"
    )->fetchAll();
    jsonResponse(['ok' => true, 'stores' => $rows]);
} catch (Throwable $e) {
    error_log('store_links error: ' . $e->getMessage());
    // A missing table must not break the landing page; the client hides the
    // bar on any non-2xx response.
    jsonResponse(['ok' => false, 'stores' => []], 503);
}
