<?php
if ($ready) {
    require_once __DIR__ . '/header.php';
}
$option = xoops_getModuleOption('maxsize', 'demo');
if ($ready) {
    $helper = \XoopsModules\Demo\Helper::getInstance();
}
$next = xoops_getModuleOption('maxsize', 'demo');
