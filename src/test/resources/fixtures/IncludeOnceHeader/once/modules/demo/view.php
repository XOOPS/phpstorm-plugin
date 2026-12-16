<?php
require dirname(__DIR__, 2) . '/mainfile.php';
include XOOPS_ROOT_PATH . '/header.php';
$xoopsTpl->assign('demo', 1);
include_once XOOPS_ROOT_PATH . '/footer.php';
require 'include/functions.php';
include_once 'header.php';
include "footer.php";
include '../../mainfile.php';
if (file_exists(('../language/' .$xoopsConfig['language']. '/main.php'))) {
    include '../language/' .$xoopsConfig['language']. '/main.php';
}
include_once '../../../include/cp_header.php';
include'../mainfile.php';
include '../optional.php';
$optional = include '../optional.php';
echo "include '../sample.php';";
if (is_file(('../config.php'))) {
    $config = include '../config.php';
}
include __DIR__ . '/../../mainfile.php';
if (file_exists(__DIR__ . '/../language/' . $lang) && is_file(__DIR__ . '/../optional.php')) {
    include __DIR__ . '/../optional.php';
}
