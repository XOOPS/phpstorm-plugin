<?php
require_once XOOPS_ROOT_PATH . '/include/cp_header.php';
$values = ['_GET' => null];
function elsewhere($values) { extract($values); }
$tool->extract($values);
extract($values, EXTR_SKIP);
extract(['unrelated' => 1]);
if (isset($_GET)) { before(); }
extract($values);
if (isset($_GET)) { skipGet(); }
function checkPost() {
    if (isset($_POST)) { skipPost(); }
}
checkPost();
