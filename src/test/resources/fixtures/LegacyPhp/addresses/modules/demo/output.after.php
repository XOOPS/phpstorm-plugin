<?php
$myts = MyTextSanitizer::getInstance();
$xoopsDB->exec($sql);
$escaped = $GLOBALS['xoopsDB']->escape($input);
$body = $GLOBALS['xoopsDB']->escape($text);
function addresses_save($value) { global $myts; return $GLOBALS['xoopsDB']->escape($value); }
echo $myts->displayTarea($text, 1);
echo $myts->displayTarea($text,0);
echo $myts->htmlSpecialChars($title);
echo $myts->htmlSpecialChars($title);
echo $myts->makeTboxData4Show($title, 1);
echo $other->makeTareaData4Show($text);
