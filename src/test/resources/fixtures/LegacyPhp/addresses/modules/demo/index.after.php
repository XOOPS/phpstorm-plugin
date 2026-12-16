<?php
// <https://www.xoops.org/> and http://www.xoops.org.example/
$site = 'https://www.xoops.org/';
$myts = MyTextSanitizer::getInstance();
$notification_handler = xoops_getHandler('notification');
$GLOBALS['xoopsOption']['template_main'] = 'addresses_brokenaddress.html';
($result=$xoopsDB->query($sql)) || exit('Error');
$xoopsDB->exec($query) || exit();
while (false !== ($mod = $xoopsDB->fetchArray($mod_query))) {}
($query = $xoopsDB->query($sql)) || $eh->show('0013');
$xoopsDB->exec($sql) || $eh->show('0013');
$xoopsDB->query($sql) or $other->show('0013');
echo $xoopsConfig['sitename'];
echo $xoopsConfig['sitename'];
echo $other[sitename];
while ($other = $client->fetchArray($q)) {}
$otherHandler = null;
$other_handler = xoops_getHandler('other');
$other = &Other::getInstance();
$test = foo() or exit();
function local($xoopsOption) { $xoopsOption['template_main'] = 'local.tpl'; }
class CategoryHandler extends XoopsPersistableObjectHandler {
    function __construct(\XoopsDatabase $db) { parent::__construct($db, 'category'); }
}
class OptionalHandler extends XoopsPersistableObjectHandler {
    function __construct(?\XoopsDatabase $db = null) { parent::__construct($db, 'category'); }
}
class Other { function __construct(&$db) {} }
echo '<? echo example ?>';
?>
<a href="<?php echo XOOPS_URL; ?>"><?php echo($name); ?></a>
<?= $name ?>
