<?php
function categoryDropdown($xoopsDB, $show, $cid) {
    require_once XOOPS_ROOT_PATH . '/class/tree.php';

    if ($show) {
        ob_start();
        $treeResult = $xoopsDB->query('SELECT `cid`, `pid`, `title` FROM ' . $xoopsDB->prefix('demo_cat') . ' ORDER BY `title`');
        if (!$xoopsDB->isResultSet($treeResult)) {
            throw new \RuntimeException('Cannot load tree options');
        }
        $treeNodes = [];
        while (false !== ($treeRow = $xoopsDB->fetchArray($treeResult))) {
            $treeNode = new \XoopsObject();
            $treeNode->initVar('cid', XOBJ_DTYPE_INT, $treeRow['cid']);
            $treeNode->initVar('pid', XOBJ_DTYPE_INT, $treeRow['pid']);
            $treeNode->initVar('title', XOBJ_DTYPE_TXTBOX, $treeRow['title']);
            $treeNodes[] = $treeNode;
        }
        $mytree = new \XoopsObjectTree($treeNodes, 'cid', 'pid');
        echo $mytree->makeSelectElement('cid', 'title', '--', $cid, true)->render();
        $html = ob_get_clean();
    }
}
