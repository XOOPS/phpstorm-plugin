<?php
$queryResult = 'keep';
list($numrows) = $xoopsDB->fetchRow($xoopsDB->query('SELECT COUNT(*) FROM demo'));
function findRows($xoopsDB): array {
    $rows = $xoopsDB->fetchArray($xoopsDB->query('SELECT * FROM demo'));
    return $rows;
}
$ok && $xoopsDB->fetchRow($xoopsDB->query($sql));
function printJob($xoopsDB): PrintJob {
    $row = $xoopsDB->fetchArray($xoopsDB->query('SELECT * FROM jobs'));
    return new PrintJob($row);
}
