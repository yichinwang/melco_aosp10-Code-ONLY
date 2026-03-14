/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

public class ExtPopupNotificationListener {

    public void onSeekBarProgressChanged(int progress, int receiptNumber, int resourceId) {}

    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {}

    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        return null;
    }
}
