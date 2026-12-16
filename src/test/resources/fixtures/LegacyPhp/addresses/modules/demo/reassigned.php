<?php
use XoopsModules\Demo\Helper;
$helper = Helper::getInstance();
function getSize() {
    global $helper;
    return xoops_getModuleOption('maxsize', 'demo');
}
$helper = new Other();
getSize();
