<?php
$myts = MyTextSanitizer::getInstance();
$xoopsDB->exec($sql);
$escaped = $myts->makeTboxData4Save($input);
$body = $myts->makeTareaData4Save($text);
function addresses_save($value) { global $myts; return $myts->makeTboxData4Save($value); }
echo $myts->makeTareaData4Show($text);
echo $myts->makeTareaData4Show($text,0);
echo $myts->makeTboxData4Edit($title);
echo $myts->makeTboxData4Show($title);
echo $myts->makeTboxData4Show($title, 1);
echo $other->makeTareaData4Show($text);
