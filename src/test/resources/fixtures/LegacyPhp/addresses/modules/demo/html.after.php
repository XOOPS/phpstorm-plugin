<?php
$myts = MyTextSanitizer::getInstance();
echo htmlspecialchars($title);
echo htmlspecialchars($title);
echo htmlspecialchars($title);
echo $myts->htmlSpecialChars($title, ENT_QUOTES);
echo "<meta name='GENERATOR' content='" . XOOPS_VERSION . "'>\n";
echo 'line<br>two<br>three';
echo '<custom /><svg /><div />';
$xml = '<br />';
echo '<input value=example/>';
echo $other->htmlSpecialChars($title);
