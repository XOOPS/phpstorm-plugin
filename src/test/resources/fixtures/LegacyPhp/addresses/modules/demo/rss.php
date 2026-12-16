<?php
$rsstpl = new \XoopsTpl();
$rsstpl->caching = 2;
$rsstpl->xoops_setCacheTime($cache_time);
$xoopsTpl->xoops_setCacheTime(123);
$GLOBALS['xoopsTpl']->xoops_setCacheTime(0);
$xoopsTpl->xoops_setCacheTime(-1);
$xoopsTpl->xoops_setCacheTime();
$used = $xoopsTpl->xoops_setCacheTime(42);
$other->xoops_setCacheTime(60);
$xoopsTpl->xoops_setCacheTime(5, 10);
