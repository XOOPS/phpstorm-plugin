<?php
include XOOPS_ROOT_PATH . '/modules/demo/output.php';
include XOOPS_ROOT_PATH . '/modules/other/output.php';
include XOOPS_ROOT_PATH . '/modules/demo/missing.php';
include_once XOOPS_ROOT_PATH . '/modules/demo/include/comment_functions.php';
if (file_exists(XOOPS_ROOT_PATH . '/modules/demo/include/' . $name)) {
    include_once XOOPS_ROOT_PATH . '/modules/demo/include/' . $name;
}
include 'header.php';
include_once 'footer.php';
require 'footer.php';
require_once 'header.php';
