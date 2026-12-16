<?php
require_once __DIR__ . '/header.php';
if ($keywords) {
    meta_keywords(xoops_getModuleOption('keywords', $moduleDirName) . ', ' . implode(', ', $keywords));
}
$GLOBALS['xoopsTpl']->assign('adv', xoops_getModuleOption('advertise', $moduleDirName));
$limit = xoops_getModuleOption('maxsize', 'demo');
$external = xoops_getModuleOption('maxsize', 'other');
$unknown = xoops_getModuleOption('maxsize', $other);
function local() { return xoops_getModuleOption('maxsize', 'demo'); }
function later() {
    global $helper;
    return xoops_getModuleOption('maxsize', 'demo');
}
$helper = new Other();
$changed = xoops_getModuleOption('maxsize', 'demo');
