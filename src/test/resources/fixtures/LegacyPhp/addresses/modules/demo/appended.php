<?php
$sql = 'UPDATE %s';
$sql .= " SET title = '%s'";
$sql .= ' WHERE aid = %u';
$sql = sprintf($sql, $xoopsDB->prefix('demo'), $title, $aid);
$xoopsDB->queryF($sql) || $eh->show('0013');
$sql = 'SELECT * FROM demo';
if ($flag) { $sql = 'DELETE FROM demo'; }
$xoopsDB->queryF($sql);
