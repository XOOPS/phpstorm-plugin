<?php
namespace XoopsModules\Demo\Form;
use XoopsModules\Demo\Helper;
$helper = Helper::getInstance();
class PartForm {
    public function __construct() {
        global $helper;
        $this->limit = $helper->getConfig('maxsize', false);
    }
}
function localHelper() { $helper = null; }
