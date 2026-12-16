<?php
$helper = \XoopsModules\Demo\Helper::getInstance();
function resetHelper() { global $helper; $helper = null; }
function size() {
    global $helper;
    return xoops_getModuleOption('maxsize', 'demo');
}
resetHelper();
size();
