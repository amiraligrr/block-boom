<?php
/**
 * Store install links.
 *
 * The landing page shows enabled rows at the very top. Myket is seeded live;
 * Bazaar stays hidden until its package is published. The admin can change the
 * label, URL, visibility and order without touching the site.
 */
require_once __DIR__ . '/config.php';
require_once __DIR__ . '/db.php';
require_once __DIR__ . '/layout.php';
requireAuth();

$pdo = getPDO();
$notice = null;
$error = null;

function bb_store_slug(string $value): string
{
    $slug = strtolower(trim($value));
    $slug = preg_replace('/[^a-z0-9_-]+/', '-', $slug) ?? '';
    return trim($slug, '-_');
}

function bb_store_url(string $url): ?string
{
    $url = trim($url);
    if ($url === '' || !filter_var($url, FILTER_VALIDATE_URL)) return null;
    $scheme = strtolower((string)parse_url($url, PHP_URL_SCHEME));
    return in_array($scheme, ['http', 'https'], true) ? $url : null;
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    requirePost();
    $action = (string)($_POST['action'] ?? '');

    if ($action === 'add' || $action === 'save') {
        $id = (int)($_POST['id'] ?? 0);
        $slug = bb_store_slug((string)($_POST['slug'] ?? ''));
        $label = mb_substr(trim((string)($_POST['label'] ?? '')), 0, 80, 'UTF-8');
        $url = bb_store_url((string)($_POST['url'] ?? ''));
        $enabled = isset($_POST['enabled']) ? 1 : 0;
        $sort = (int)($_POST['sort_order'] ?? 0);

        if ($label === '' || $slug === '' || $url === null) {
            $error = 'نام، کلید و لینک معتبر (http/https) الزامی است';
        } elseif ($action === 'add') {
            try {
                $pdo->prepare(
                    "INSERT INTO store_links (slug, label, url, enabled, sort_order)
                     VALUES (?,?,?,?,?)"
                )->execute([$slug, $label, $url, $enabled, $sort]);
                $notice = 'فروشگاه اضافه شد';
            } catch (PDOException $e) {
                $error = 'این کلید قبلاً استفاده شده است';
            }
        } else {
            try {
                $pdo->prepare(
                    "UPDATE store_links
                        SET slug = ?, label = ?, url = ?, enabled = ?, sort_order = ?
                      WHERE id = ?"
                )->execute([$slug, $label, $url, $enabled, $sort, $id]);
                $notice = 'لینک فروشگاه ذخیره شد';
            } catch (PDOException $e) {
                $error = 'این کلید قبلاً استفاده شده است';
            }
        }
    } elseif ($action === 'delete') {
        $id = (int)($_POST['id'] ?? 0);
        if ($id > 0) {
            $pdo->prepare("DELETE FROM store_links WHERE id = ?")->execute([$id]);
            $notice = 'فروشگاه حذف شد';
        }
    }
}

$rows = $pdo->query(
    "SELECT * FROM store_links ORDER BY sort_order ASC, id ASC"
)->fetchAll();

renderHead('لینک استورها', 'stores');
?>
<?php renderPageHeader('لینک استورها', 'دکمه‌های نصب بالای صفحهٔ سایت را همین‌جا کنترل کن'); ?>

<?php if ($notice): ?>
<div class="mb-6 bg-emerald-50 border border-emerald-200 text-emerald-800 rounded-2xl p-4 text-sm font-medium">
    <i class="fas fa-circle-check ml-2"></i><?= e($notice) ?>
</div>
<?php endif; ?>
<?php if ($error): ?>
<div class="mb-6 bg-rose-50 border border-rose-200 text-rose-700 rounded-2xl p-4 text-sm font-medium">
    <i class="fas fa-circle-exclamation ml-2"></i><?= e($error) ?>
</div>
<?php endif; ?>

<div class="grid grid-cols-1 lg:grid-cols-3 gap-5 mb-8">
    <div class="lg:col-span-2 bg-white/90 rounded-2xl shadow-lg border border-emerald-100 p-6">
        <h3 class="font-black text-emerald-900 mb-4">فروشگاه جدید</h3>
        <form method="post" class="space-y-4">
            <?= csrfField() ?>
            <input type="hidden" name="action" value="add">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                    <label class="block text-sm font-semibold text-emerald-800 mb-2">کلید (انگلیسی)</label>
                    <input type="text" name="slug" required maxlength="40" dir="ltr"
                        placeholder="myket" class="w-full px-4 py-3 border border-emerald-200 rounded-xl outline-none focus:ring-2 focus:ring-emerald-500">
                </div>
                <div>
                    <label class="block text-sm font-semibold text-emerald-800 mb-2">نام نمایشی</label>
                    <input type="text" name="label" required maxlength="80"
                        placeholder="مایکت" class="w-full px-4 py-3 border border-emerald-200 rounded-xl outline-none focus:ring-2 focus:ring-emerald-500">
                </div>
            </div>
            <div>
                <label class="block text-sm font-semibold text-emerald-800 mb-2">لینک نصب</label>
                <input type="url" name="url" required maxlength="255" dir="ltr"
                    placeholder="https://myket.ir/app/ir.amiraligrr.blockboom"
                    class="w-full px-4 py-3 border border-emerald-200 rounded-xl outline-none focus:ring-2 focus:ring-emerald-500">
            </div>
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4 items-end">
                <div>
                    <label class="block text-sm font-semibold text-emerald-800 mb-2">ترتیب</label>
                    <input type="number" name="sort_order" value="30" class="w-full px-4 py-3 border border-emerald-200 rounded-xl outline-none focus:ring-2 focus:ring-emerald-500">
                </div>
                <label class="flex items-center gap-2 text-sm font-semibold text-emerald-800 py-3">
                    <input type="checkbox" name="enabled" value="1">
                    همین حالا در سایت نمایش داده شود
                </label>
            </div>
            <button class="px-5 py-3 bg-emerald-600 text-white rounded-xl font-bold hover:bg-emerald-700">
                <i class="fas fa-plus ml-2"></i>افزودن فروشگاه
            </button>
        </form>
    </div>

    <div class="bg-white/90 rounded-2xl shadow-lg border border-emerald-100 p-6">
        <h3 class="font-black text-emerald-900 mb-2">راهنما</h3>
        <p class="text-xs leading-6 text-emerald-600">
            فقط ردیف‌هایی که تیک «فعال» دارند در نوار بالای سایت دیده می‌شوند.
            ترتیب عددی از کوچک به بزرگ است. لینک باید با <code>https://</code>
            شروع شود. اگر هر دو فروشگاه خاموش باشند، نوار نصب به‌کل مخفی می‌شود.
        </p>
        <p class="text-xs leading-6 text-emerald-500 mt-3">
            کلید ردیف‌های آماده: <code>myket</code> و <code>bazaar</code>.
            کلید فقط برای تشخیص آیکون استفاده می‌شود و بعداً قابل تغییر است.
        </p>
    </div>
</div>

<div class="bg-white/90 rounded-2xl shadow-lg border border-emerald-100 overflow-hidden">
    <div class="px-5 py-4 border-b border-emerald-100 flex items-center justify-between">
        <h3 class="font-black text-emerald-900">فروشگاه‌ها</h3>
        <span class="text-xs text-emerald-500"><?= faNum(count($rows)) ?> ردیف</span>
    </div>
    <div class="divide-y divide-emerald-50">
        <?php foreach ($rows as $r): ?>
            <div class="p-4 md:p-5">
                <form method="post" class="grid grid-cols-1 md:grid-cols-12 gap-3 items-end">
                    <?= csrfField() ?>
                    <input type="hidden" name="action" value="save">
                    <input type="hidden" name="id" value="<?= (int)$r['id'] ?>">
                    <div class="md:col-span-2">
                        <label class="block text-[11px] font-bold text-emerald-600 mb-1">کلید</label>
                        <input type="text" name="slug" value="<?= e((string)$r['slug']) ?>" dir="ltr" maxlength="40"
                            class="w-full px-3 py-2 border border-emerald-200 rounded-lg text-sm">
                    </div>
                    <div class="md:col-span-2">
                        <label class="block text-[11px] font-bold text-emerald-600 mb-1">نام</label>
                        <input type="text" name="label" value="<?= e((string)$r['label']) ?>" maxlength="80"
                            class="w-full px-3 py-2 border border-emerald-200 rounded-lg text-sm">
                    </div>
                    <div class="md:col-span-5">
                        <label class="block text-[11px] font-bold text-emerald-600 mb-1">لینک</label>
                        <input type="url" name="url" value="<?= e((string)$r['url']) ?>" dir="ltr" maxlength="255"
                            class="w-full px-3 py-2 border border-emerald-200 rounded-lg text-sm">
                    </div>
                    <div class="md:col-span-1">
                        <label class="block text-[11px] font-bold text-emerald-600 mb-1">ترتیب</label>
                        <input type="number" name="sort_order" value="<?= (int)$r['sort_order'] ?>"
                            class="w-full px-2 py-2 border border-emerald-200 rounded-lg text-sm">
                    </div>
                    <div class="md:col-span-2 flex flex-wrap items-center gap-2">
                        <label class="flex items-center gap-1.5 text-xs font-bold text-emerald-800">
                            <input type="checkbox" name="enabled" value="1" <?= (int)$r['enabled'] === 1 ? 'checked' : '' ?>>
                            فعال
                        </label>
                        <button class="px-3 py-2 bg-emerald-600 text-white rounded-lg text-xs font-bold hover:bg-emerald-700">
                            ذخیره
                        </button>
                    </div>
                </form>
                <div class="mt-2 flex items-center gap-3">
                    <span class="badge <?= (int)$r['enabled'] === 1 ? 'bg-emerald-100 text-emerald-700' : 'bg-amber-100 text-amber-700' ?>">
                        <?= (int)$r['enabled'] === 1 ? 'در سایت دیده می‌شود' : 'مخفی' ?>
                    </span>
                    <a href="<?= e((string)$r['url']) ?>" target="_blank" rel="noopener"
                       class="text-[11px] text-sky-600 font-bold" dir="ltr">بازکردن لینک ↗</a>
                    <form method="post" onsubmit="return confirm('این فروشگاه از لیست حذف شود؟')" class="mr-auto">
                        <?= csrfField() ?>
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="<?= (int)$r['id'] ?>">
                        <button class="px-2.5 py-1.5 bg-rose-100 text-rose-700 rounded-lg text-xs font-bold">
                            <i class="fas fa-trash"></i>
                        </button>
                    </form>
                </div>
            </div>
        <?php endforeach; ?>
        <?php if (!$rows): ?>
            <div class="px-5 py-12 text-center text-emerald-400">هنوز فروشگاهی ثبت نشده</div>
        <?php endif; ?>
    </div>
</div>

<?php renderFoot(); ?>
