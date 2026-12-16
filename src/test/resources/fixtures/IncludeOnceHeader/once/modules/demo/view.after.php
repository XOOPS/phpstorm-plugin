<?php
require dirname(__DIR__, 2) . '/mainfile.php';
require_once XOOPS_ROOT_PATH . '/header.php';
$xoopsTpl->assign('demo', 1);
require_once XOOPS_ROOT_PATH . '/footer.php';
require 'include/functions.php';
require_once __DIR__ . '/header.php';
require_once __DIR__ . '/footer.php';
require dirname(__DIR__, 2) . '/mainfile.php';
if (file_exists((dirname(__DIR__) . '/language/' .$xoopsConfig['language']. '/main.php'))) {
    require dirname(__DIR__) . '/language/' .$xoopsConfig['language']. '/main.php';
}
require_once dirname(__DIR__, 3) . '/include/cp_header.php';
require dirname(__DIR__) . '/mainfile.php';
include dirname(__DIR__) . '/optional.php';
$optional = include '../optional.php';
echo "include '../sample.php';";
if (is_file(('../config.php'))) {
    $config = include '../config.php';
}
