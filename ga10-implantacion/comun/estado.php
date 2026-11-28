<?php
// Verifica que Apache, PHP y MySQL trabajan juntos (GA10-AA5).
$host = getenv('DB_HOST') ?: '127.0.0.1';
$db = @new mysqli($host, 'plexplay', 'Plexplay2026', 'plexplay');
header('Content-Type: text/html; charset=utf-8');
echo "<h1>PLEX PLAY · estado del servidor</h1><ul>";
echo "<li>Servidor web: " . htmlspecialchars($_SERVER['SERVER_SOFTWARE']) . "</li>";
echo "<li>Sistema: " . htmlspecialchars(php_uname('s') . ' ' . php_uname('r') . ' (' . trim(@file_get_contents('/etc/hostname')) . ')') . "</li>";
echo "<li>PHP: " . PHP_VERSION . "</li>";
if ($db->connect_error) { echo "<li>MySQL: ERROR " . htmlspecialchars($db->connect_error) . "</li></ul>"; exit; }
echo "<li>MySQL: " . htmlspecialchars($db->server_info) . " en " . htmlspecialchars($host) . "</li></ul>";
echo "<table border=1 cellpadding=6><tr><th>Nivel</th><th>Nombre</th><th>Lecciones</th></tr>";
foreach ($db->query('SELECT * FROM nivel ORDER BY codigo') as $f)
  echo "<tr><td>{$f['codigo']}</td><td>" . htmlspecialchars($f['nombre']) . "</td><td>{$f['lecciones']}</td></tr>";
echo "</table>";
