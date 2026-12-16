<?php
use XoopsModules\Demo\Helper;
$helper = Helper::getInstance();
unset($helper);
$size = xoops_getModuleOption('maxsize', 'demo');
