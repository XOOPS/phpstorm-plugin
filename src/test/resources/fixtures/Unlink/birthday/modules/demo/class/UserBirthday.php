<?php
namespace XoopsModules\Birthday;

class UserBirthday
{
    public function deletePicture(): void
    {
        $utility = new Utility();
        if ($this->pictureExists()) {
            @\unlink($utility::getModuleOption('folder_path') . '/' . $this->getVar('birthday_photo'));
        }
        $this->setVar('birthday_photo', '');
    }

    public function cleanup($src_path, $keep_original, $unlinkPath)
    {
        if (!$keep_original) {
            @\unlink($src_path);
        }
        unlink(nextPath());
        if (\is_file($src_path)) {
            \unlink($src_path);
        }
        $done = unlink($src_path);
        if ($keep_original) unlink($src_path);
        return unlink($src_path);
    }
}
