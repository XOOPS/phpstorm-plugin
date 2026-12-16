<?php
$queryResult = 'keep';
$queryResult2 = $xoopsDB->query('SELECT COUNT(*) FROM demo');
if (!$xoopsDB->isResultSet($queryResult2)) {
    return;
}
list($numrows) = $xoopsDB->fetchRow($queryResult2);
function findRows($xoopsDB): array {
    $queryResult3 = $xoopsDB->query('SELECT * FROM demo');
    if (!$xoopsDB->isResultSet($queryResult3)) {
        return [];
    }
    $rows = $xoopsDB->fetchArray($queryResult3);
    return $rows;
}
$ok && $xoopsDB->fetchRow($xoopsDB->query($sql));
function printJob($xoopsDB): PrintJob {
    $row = $xoopsDB->fetchArray($xoopsDB->query('SELECT * FROM jobs'));
    return new PrintJob($row);
}
