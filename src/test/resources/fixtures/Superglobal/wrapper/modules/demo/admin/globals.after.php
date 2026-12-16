<?php
require_once XOOPS_ROOT_PATH . '/include/cp_header.php';
$GLOBALS['other'] = null;
$read = $GLOBALS[$key];
if (isset($GLOBALS['_GET'])) { run(); }
run();
$GLOBALS['_GET'] = null;
if (isset($_GET)) { skipGet(); }
post();
unset($GLOBALS["_POST"]);
if (isset($_POST)) { skipPost(); }
