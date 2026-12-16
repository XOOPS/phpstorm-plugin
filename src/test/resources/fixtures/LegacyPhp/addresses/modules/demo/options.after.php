<?php
require_once __DIR__ . '/header.php';
if ($keywords) {
    meta_keywords($helper->getConfig('keywords', false) . ', ' . implode(', ', $keywords));
}
$GLOBALS['xoopsTpl']->assign('adv', $helper->getConfig('advertise', false));
$limit = $helper->getConfig('maxsize', false);
$external = xoops_getModuleOption('maxsize', 'other');
$unknown = xoops_getModuleOption('maxsize', $other);
function local() { return xoops_getModuleOption('maxsize', 'demo'); }
function later() {
    global $helper;
    return xoops_getModuleOption('maxsize', 'demo');
}
$helper = new Other();
$changed = xoops_getModuleOption('maxsize', 'demo');
