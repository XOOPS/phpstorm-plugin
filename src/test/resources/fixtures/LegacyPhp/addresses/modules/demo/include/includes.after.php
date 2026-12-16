<?php
require dirname(__DIR__) . '/output.php';
include XOOPS_ROOT_PATH . '/modules/other/output.php';
include XOOPS_ROOT_PATH . '/modules/demo/missing.php';
require_once __DIR__ . '/comment_functions.php';
if (file_exists(__DIR__ . '/' . $name)) {
    require_once __DIR__ . '/' . $name;
}
include_once 'header.php';
include_once 'footer.php';
require_once 'footer.php';
require_once 'header.php';
