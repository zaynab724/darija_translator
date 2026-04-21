<?php
/**
 * PHP Client for the Darija Translator Spring Boot REST Service.
 * Uses cURL. Demonstrates GET (QueryParam + PathParam) and POST (JSON body).
 * Includes Basic Authentication.
 *
 * CLI usage:   php translator_client.php
 * Browser:     php -S localhost:8000 translator_client.php
 */

define('BASE_URL',  'http://localhost:8080/darija-translator-rest-service/api/translator');
define('USERNAME',  'student');
define('PASSWORD',  'darija123');

function authHeader() {
    return 'Authorization: Basic ' . base64_encode(USERNAME . ':' . PASSWORD);
}

// GET /api/translator/translate?text=...&sourceLang=...  → plain text
function translateWithGet($text, $sourceLang = 'English') {
    $url = BASE_URL . '/translate?' . http_build_query(['text' => $text, 'sourceLang' => $sourceLang]);
    $ch  = curl_init($url);
    curl_setopt_array($ch, [
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_HTTPHEADER     => ['Accept: text/plain', authHeader()]
    ]);
    $res  = curl_exec($ch);
    $code = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);
    if ($code === 401) return 'Error 401: Unauthorized.';
    if ($code !== 200) return "Error $code from server.";
    return $res;
}

// POST /api/translator/  with JSON body  → TranslationResponse JSON
function translateWithPost($text, $sourceLang = 'English') {
    $body = json_encode(['text' => $text, 'sourceLang' => $sourceLang]);
    $ch   = curl_init(BASE_URL . '/');
    curl_setopt_array($ch, [
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_POST           => true,
        CURLOPT_POSTFIELDS     => $body,
        CURLOPT_HTTPHEADER     => [
            'Content-Type: application/json',
            'Accept: application/json',
            authHeader()
        ]
    ]);
    $res  = curl_exec($ch);
    $code = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);
    if ($code !== 200) return null;
    return json_decode($res, true);
}

// GET /api/translator/translate/{text}  → TranslationResponse JSON
function translateWithPathParam($text) {
    $url = BASE_URL . '/translate/' . urlencode($text);
    $ch  = curl_init($url);
    curl_setopt_array($ch, [
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_HTTPHEADER     => ['Accept: application/json', authHeader()]
    ]);
    $res  = curl_exec($ch);
    $code = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);
    if ($code !== 200) return null;
    return json_decode($res, true);
}

// ---------- CLI DEMO ----------
if (php_sapi_name() === 'cli') {
    echo "=== Darija Translator PHP Client ===" . PHP_EOL . PHP_EOL;

    echo "1. GET /translate?text=Hello&sourceLang=English" . PHP_EOL;
    echo "   " . translateWithGet("Hello, how are you?") . PHP_EOL . PHP_EOL;

    echo "2. POST / with JSON body" . PHP_EOL;
    $r = translateWithPost("I love Morocco");
    if ($r) {
        echo "   Original   : {$r['originalText']}"   . PHP_EOL;
        echo "   Translated : {$r['translatedText']}" . PHP_EOL;
        echo "   {$r['sourceLang']} → {$r['targetLang']}" . PHP_EOL . PHP_EOL;
    }

    echo "3. GET /translate/{text}" . PHP_EOL;
    $r = translateWithPathParam("Good morning");
    if ($r) {
        echo "   Original   : {$r['originalText']}"   . PHP_EOL;
        echo "   Translated : {$r['translatedText']}" . PHP_EOL;
    }
    exit;
}
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Darija Translator — PHP Client</title>
    <style>
        body   { font-family:Arial,sans-serif; max-width:650px; margin:40px auto; padding:20px; background:#f5f5f5; }
        h1     { color:#2c6e49; }
        .card  { background:white; border-radius:8px; padding:20px; margin:14px 0; box-shadow:0 2px 6px rgba(0,0,0,.1); }
        label  { font-weight:bold; display:block; margin-bottom:5px; }
        textarea,select { width:100%; padding:8px; border:1px solid #ccc; border-radius:4px; font-size:14px; margin-bottom:12px; }
        button { background:#2c6e49; color:white; padding:10px 20px; border:none; border-radius:6px; cursor:pointer; font-size:15px; }
        button:hover { background:#52b788; }
        #result { background:#f0faf4; border:1px solid #b7e4c7; border-radius:6px; padding:12px; direction:rtl; text-align:right; font-size:16px; min-height:40px; }
    </style>
</head>
<body>
<h1>🇲🇦 Darija Translator — PHP Client</h1>
<div class="card">
    <form method="POST">
        <label>Text to Translate:</label>
        <textarea name="text" rows="4" placeholder="Enter text..."><?= htmlspecialchars($_POST['text'] ?? '') ?></textarea>
        <label>Source Language:</label>
        <select name="sourceLang">
            <?php foreach (['English','French','Spanish'] as $l): ?>
                <option value="<?=$l?>" <?=(($_POST['sourceLang']??'')===$l)?'selected':''?>><?=$l?></option>
            <?php endforeach; ?>
        </select>
        <button type="submit">Translate to Darija</button>
    </form>
</div>
<?php
if ($_SERVER['REQUEST_METHOD'] === 'POST' && !empty($_POST['text'])) {
    $res = translateWithPost(trim($_POST['text']), $_POST['sourceLang'] ?? 'English');
    if ($res) {
        echo '<div class="card"><label>Translation (Darija):</label>';
        echo '<div id="result">' . htmlspecialchars($res['translatedText']) . '</div>';
        echo '<p style="color:#888;font-size:12px;margin-top:8px">' . htmlspecialchars($res['sourceLang']) . ' → ' . htmlspecialchars($res['targetLang']) . '</p></div>';
    } else {
        echo '<div class="card" style="color:red">Translation failed. Is Spring Boot running?</div>';
    }
}
?>
</body>
</html>
