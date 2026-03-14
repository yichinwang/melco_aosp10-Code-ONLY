/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ItemRestorerCommon {
    /**
     * This flag indicates whether a shortcut needs to be recovered. This flag is applicable when
     * user wants to restore deleted shortcut. Depending on this flag, for example, the appearance of a shortcut
     * can be updated.
     */
    public static final String EXTRA_SHORTCUT_RECOVERY_MODE = "recovery_mode";
}
