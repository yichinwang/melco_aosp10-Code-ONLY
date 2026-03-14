/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import android.widget.RemoteViews;
import android.graphics.Point;

public class ExtPopupReqInfo {

    public ExtPopupReqInfo setShowPriority(int priority) {
        return new ExtPopupReqInfo();
    }

    public ExtPopupReqInfo setRemovalType(int setRemovalType) {
        return new ExtPopupReqInfo();
    }

    public ExtPopupReqInfo setDisplayTime(int displayTime) {
        return new ExtPopupReqInfo();
    }

    public ExtPopupReqInfo setContent(RemoteViews views) {
        return new ExtPopupReqInfo();
    }

    public ExtPopupReqInfo setUserOperation(boolean state) {
        return new ExtPopupReqInfo();
    }

    public ExtPopupReqInfo setOperationEnabled(boolean state) {
        return new ExtPopupReqInfo();
    }

    public ExtPopupReqInfo setDisplayPosition(Point position, boolean onScreen) {
        return new ExtPopupReqInfo();
    }

    public ExtPopupReqInfo setCanceledOnTouchOutside(boolean cancel) {
        return new ExtPopupReqInfo();
    }
}
