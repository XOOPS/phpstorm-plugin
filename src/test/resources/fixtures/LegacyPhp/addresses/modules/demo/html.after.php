<?php
namespace Demo;
$myts = MyTextSanitizer::getInstance();
echo \htmlspecialchars($title, \ENT_QUOTES | \ENT_SUBSTITUTE, 'UTF-8');
echo \htmlspecialchars($title, \ENT_QUOTES | \ENT_SUBSTITUTE, 'UTF-8');
echo \htmlspecialchars($title, \ENT_QUOTES | \ENT_SUBSTITUTE, 'UTF-8');
echo $myts->htmlSpecialChars($title, ENT_QUOTES);
echo "<meta name='GENERATOR' content='" . XOOPS_VERSION . "'>\n";
echo 'line<br>two<br>three';
echo '<custom /><svg /><div />';
$xml = '<br />';
echo '<input value=example/>';
echo $other->htmlSpecialChars($title);
echo '<textarea><br /></textarea>';
echo '<input value="<br />">';
echo '<textarea>' . '<hr />' . '</textarea>';
