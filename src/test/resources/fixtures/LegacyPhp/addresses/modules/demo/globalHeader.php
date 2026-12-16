<?php
require_once __DIR__ . '/header.php';
resetHelper();
$size = xoops_getModuleOption('maxsize', 'demo');
function resetHelper() { global $helper; $helper = null; }
