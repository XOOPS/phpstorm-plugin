<?php
function addresses_com_update($id) {
    $db = \XoopsDatabaseFactory::getDatabaseConnection();
    $other = ThirdParty\Database::getInstance();
    $custom = Database::getInstance($id);
}
