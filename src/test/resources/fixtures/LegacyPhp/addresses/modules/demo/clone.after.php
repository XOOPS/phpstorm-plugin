<?php
class Utility {
    public static function cloneRecord($table) {
        $queryResult = false;
        $queryResult2 = $GLOBALS['xoopsDB']->query("SELECT * FROM $table");
        if (!$GLOBALS['xoopsDB']->isResultSet($queryResult2) || !($tempTable = $GLOBALS['xoopsDB']->fetchArray($queryResult2))) {
            exit('Could not select record');
        }
        return $tempTable;
    }
}
$row = $xoopsDB->fetchArray($xoopsDB->query($sql), $mode) or exit('No row');
$row = $xoopsDB->fetchArray($other->query($sql)) or exit('No row');
