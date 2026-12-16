<?php
require_once __DIR__ . '/header.php';
unset($moduleDirName);
$size = xoops_getModuleOption('maxsize', $moduleDirName);
unset($GLOBALS['helper']);
$title = xoops_getModuleOption('title', 'demo');
