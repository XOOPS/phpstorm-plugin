<?php
$sql = sprintf('DELETE FROM %s WHERE aid = %u', $xoopsDB->prefix('demo'), \Xmf\Request::getText('aid', '', 'GET'));
$xoopsDB->exec($sql);
$sql = 'UPDATE demo SET status=2';
$sql .= ' WHERE requestid=' .\Xmf\Request::getText('requestid', '', 'POST'). '';
$xoopsDB->exec($sql);
$xoopsDB->query('SELECT * FROM demo WHERE title=' . \Xmf\Request::getText('title', '', 'GET'));
$xoopsDB->query('SELECT * FROM demo WHERE aid=' . Other\Request::getText('aid', '', 'GET'));
$xoopsDB->query('SELECT * FROM demo WHERE uuid=' . \Xmf\Request::getText('uuid', '', 'GET'));
