<?php
namespace XoopsModules\Birthday;

class UserBirthday
{
    public function deletePicture(): void
    {
        $utility = new Utility();
        if ($this->pictureExists()) {
            $unlinkPath = @($utility::getModuleOption('folder_path') . '/' . $this->getVar('birthday_photo'));
            if (@\is_file($unlinkPath)) {
                @\unlink($unlinkPath);
            }
        }
        $this->setVar('birthday_photo', '');
    }

    public function cleanup($src_path, $keep_original, $unlinkPath)
    {
        if (!$keep_original) {
            if (@\is_file($src_path)) {
                @\unlink($src_path);
            }
        }
        $unlinkPath2 = nextPath();
        if (\is_file($unlinkPath2)) {
            unlink($unlinkPath2);
        }
        if (\is_file($src_path)) {
            \unlink($src_path);
        }
        $done = unlink($src_path);
        if ($keep_original) unlink($src_path);
        return unlink($src_path);
    }
}
