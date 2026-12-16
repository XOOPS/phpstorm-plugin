<?php
$member_handler = xoops_getHandler('member');
$groups = $member_handler->getGroups();
if ($groups) {
    $member = $member_handler->getUser($uid);
}
function memberGroups() {
    global $member_handler;
    return $member_handler->getGroups();
}
function separateMember(XoopsMemberHandler $member_handler) {
    return $member_handler->getGroups();
}
function notify() {
    $notification_handler = xoops_getHandler('notification');
    $notification_handler->triggerEvent('global', 0, 'address_broken', []);
}
function unrelated($notification_handler) { return $notification_handler; }
function loadHandlers($kind) {
    $module_handler = xoops_getHandler('module');
    $group_perm_handler = xoops_getHandler('groupperm');
    $comments_Handler = xoops_getHandler('comment');
    $user_h = xoops_getHandler('user');
    $custom_handler = xoops_getHandler($kind);
    return [$module_handler, $group_perm_handler, $comments_Handler, $user_h, $custom_handler];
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
