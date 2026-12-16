<?php
$memberHandler = xoops_getHandler('member');
$groups = $memberHandler->getGroups();
if ($groups) {
    $member = $memberHandler->getUser($uid);
}
function memberGroups() {
    global $memberHandler;
    return $memberHandler->getGroups();
}
function separateMember(XoopsMemberHandler $member_handler) {
    return $member_handler->getGroups();
}
function notify() {
    $notificationHandler = xoops_getHandler('notification');
    $notificationHandler->triggerEvent('global', 0, 'address_broken', []);
}
function unrelated($notification_handler) { return $notification_handler; }
function loadHandlers($kind) {
    $moduleHandler = xoops_getHandler('module');
    $groupPermHandler = xoops_getHandler('groupperm');
    $commentsHandler = xoops_getHandler('comment');
    $userHandler = xoops_getHandler('user');
    $customHandler = xoops_getHandler($kind);
    return [$moduleHandler, $groupPermHandler, $commentsHandler, $userHandler, $customHandler];
}
function keepNames() {
    $user_h = xoops_getHandler('user');
    $user_handler = xoops_getHandler('user');
    $configHandler = xoops_getHandler('config');
    $config_handler = xoops_getHandler('config');
    $other_handler = otherFactory('other');
    $result_handler = xoops_getHandler('module')->get(1);
    return [$configHandler, $config_handler, $other_handler, $result_handler];
}
