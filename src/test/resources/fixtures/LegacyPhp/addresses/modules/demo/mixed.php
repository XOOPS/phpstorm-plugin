<?php
function categoryDropdown($xoopsDB, $show, $cid) {
    include_once XOOPS_ROOT_PATH . '/class/xoopstree.php';
    $mytree = new XoopsTree($xoopsDB->prefix('demo_cat'), 'cid', 'pid');
    if ($show) {
        ob_start();
        $mytree->makeMySelBox('title', 'title', $cid, 1);
        $html = ob_get_clean();
    }
    $mytree->getPathFromId($cid, 'title');
}
