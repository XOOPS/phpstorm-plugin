<?php
// <http://www.xoops.org/> and http://www.xoops.org.example/
$site = 'http://www.xoops.org/';
$myts = &MyTextSanitizer::getInstance();
$notification_handler =& xoops_gethandler('notification');
$xoopsOption['template_main'] = 'addresses_brokenaddress.html';
$result=$xoopsDB->query($sql) or exit('Error');
$xoopsDB->exec($query) or exit();
while ($mod = $xoopsDB->fetchArray($mod_query)) {}
$query = $xoopsDB->query($sql) or $eh->show('0013');
$xoopsDB->exec($sql) or $eh->show('0013');
$xoopsDB->query($sql) or $other->show('0013');
echo $xoopsConfig[sitename];
echo $xoopsConfig['sitename'];
echo $other[sitename];
while ($other = $client->fetchArray($q)) {}
$otherHandler = null;
$other_handler = xoops_gethandler('other');
$other = &Other::getInstance();
$test = foo() or exit();
function local($xoopsOption) { $xoopsOption['template_main'] = 'local.tpl'; }
class CategoryHandler extends XoopsPersistableObjectHandler {
    function __construct(&$db) { parent::__construct($db, 'category'); }
}
class OptionalHandler extends XoopsPersistableObjectHandler {
    function __construct(&$db = null) { parent::__construct($db, 'category'); }
}
class Other { function __construct(&$db) {} }
echo '<? echo example ?>';
?>
<a href="<? echo XOOPS_URL; ?>"><? echo($name); ?></a>
<?= $name ?>
