<?php
class Utility {
    public static function cloneRecord($table) {
        $queryResult = false;
        $tempTable = $GLOBALS['xoopsDB']->fetchArray($GLOBALS['xoopsDB']->query("SELECT * FROM $table"), \MYSQLI_ASSOC) or exit('Could not select record');
        return $tempTable;
    }
}
$row = $xoopsDB->fetchArray($xoopsDB->query($sql), $mode) or exit('No row');
$row = $xoopsDB->fetchArray($other->query($sql)) or exit('No row');
