/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public enum DefinedShortcutType {
    BACKUP_CAM("com.mitsubishielectric.ahu.app.appdrawerservice.ShortcutProvider", "com.mitsubishielectric.ahu.app.appdrawer.stub.backup_cam"),
    CARGO_CAM("com.mitsubishielectric.ahu.app.appdrawerservice.ShortcutProvider", "com.mitsubishielectric.ahu.app.appdrawer.stub.cargo_cam"),
    TRAILER_CAM("com.mitsubishielectric.ahu.app.appdrawerservice.ShortcutProvider", "com.mitsubishielectric.ahu.app.appdrawer.stub.trailer_surround_camera"),
    DEPLOYABLE_STEP("com.mitsubishielectric.ahu.app.appdrawerservice.ShortcutProvider", "packageName"); // todo@ fake data

    private final String mCategoryName;
    private final String mUniqueName;

    DefinedShortcutType(String categoryName, String uniqueName) {
        mCategoryName = categoryName;
        mUniqueName = uniqueName;
    }

    public String getCategoryName() {
        return mCategoryName;
    }

    public String getUniqueName() {
        return mUniqueName;
    }
}
