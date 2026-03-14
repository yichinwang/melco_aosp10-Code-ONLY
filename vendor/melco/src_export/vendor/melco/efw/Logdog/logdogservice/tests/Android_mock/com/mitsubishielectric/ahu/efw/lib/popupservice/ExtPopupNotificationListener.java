package com.mitsubishielectric.ahu.efw.lib.popupservice;

public interface ExtPopupNotificationListener {

    default public void onSeekBarProgressChanged(int progress, int receiptNumber, int resourceId) {}

    default public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {}

    default public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        return null;
    }
}