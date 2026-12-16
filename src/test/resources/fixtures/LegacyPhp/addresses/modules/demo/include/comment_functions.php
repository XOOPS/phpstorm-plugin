<?php
function addresses_com_update($id) {
    $db = Database::getInstance();
    $other = ThirdParty\Database::getInstance();
    $custom = Database::getInstance($id);
}
