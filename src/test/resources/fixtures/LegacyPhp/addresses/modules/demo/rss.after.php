<?php
$rsstpl = new \XoopsTpl();
$rsstpl->caching = 2;
$cacheLifetime = (int) ($cache_time);
if ($cacheLifetime > 0) {
    $rsstpl->cache_lifetime = $cacheLifetime;
} else {
    $rsstpl->caching = 0;
}
$xoopsTpl->cache_lifetime = 123;
$GLOBALS['xoopsTpl']->caching = 0;
$xoopsTpl->caching = 0;
$xoopsTpl->caching = 0;
$used = $xoopsTpl->xoops_setCacheTime(42);
$other->xoops_setCacheTime(60);
$xoopsTpl->xoops_setCacheTime(5, 10);
