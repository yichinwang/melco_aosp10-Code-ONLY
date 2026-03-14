/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.systemui.privacy;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public interface PrivacyListener {
    /**
     * Callback to receive popup change events
     *
     * @param displayStatus duplicate of PopupService's constants :
     * DISPLAY_STATUS_SHOW(0), DISPLAY_STATUS_REMAIN(1), DISPLAY_STATUS_DISPOSE(2)
     * @param extInfo duplicate of PopupService's constants:
     * DISPOSE_OTHER_REQUEST(0), DISPOSE_EXPIRED(1), DISPOSE_CANCELED(2),DISPOSE_TOUCH_OUTSIDE(3)
     */
    void onStateChanged(int displayStatus, int extInfo);
}
