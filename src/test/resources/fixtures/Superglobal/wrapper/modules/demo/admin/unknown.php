<?php
require_once XOOPS_ROOT_PATH . '/include/cp_header.php';
$GLOBALS[$key] = null;
if (isset($_GET)) { run(); }
if (isset($_POST)) { run(); }
