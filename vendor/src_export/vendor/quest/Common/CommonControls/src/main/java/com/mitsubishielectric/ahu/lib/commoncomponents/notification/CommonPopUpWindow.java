package com.mitsubishielectric.ahu.lib.commoncomponents.notification;

import android.widget.PopupWindow;

public class CommonPopUpWindow extends PopupWindow {
    /**
     * instance of PopupWindow
     */
    private static PopupWindow sPopupWindow = null;

    /**
     * @brief private constructor
     */

    private CommonPopUpWindow() {
    }

    /**
     * @return PopupWindow : Instance of PopupWindow
     * @brief method will return the instance of PopupWindow class
     */

    public static synchronized PopupWindow getInstance() {
        if (sPopupWindow == null) {
            sPopupWindow = new PopupWindow();
        }
        return sPopupWindow;
    }
}
