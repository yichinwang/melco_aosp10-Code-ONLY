/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

public interface ExtPopupNotificationListener {

    /**
     * State change notification of the popup
     * Notified when the status is changed in one of the requested popups.
     *
     * @param displayStatus popup display status
     *    Value can be  DISPLAY_STATUS_SHOW, DISPLAY_STATUS_REMAIN or DISPLAY_STATUS_DISPOSE
     *        DISPLAY_STATUS_SHOW Notified when the popup status becomes shown.
     *        DISPLAY_STATUS_REMAIN Notified when the popup status becomes remained.
     *        DISPLAY_STATUS_DISPOSE Notified when the shown popup is deleted.
     * @param extInfo Supplementary information
     *    The reason why the popup display status is judged as DISPLAY_STATUS_DISPOSE is notified.
     * @param receiptNumber Receipt number of the requested popup.
     */
    default void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
    }

    /**
     * List part getView occurrence notification
     * It is notified that getView () occurred in the list part in Popup.
     * Return View information of the list item at the list position in RemoteViews.
     * @param position List position
     * @param receiptNumber Popup receipt number
     * @param resourceId Resource ID of the corresponding List part
     * @return PopupListItemViewInfo Store RemoteViews of View information of list items in
     *         the list position and return them
     */
    default PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        return null;
    }

    /**
     * Notify seekbar part progress occurrence
     * It is notified that occurred changing thumb position in the SeekBar part in Popup.
     * @param progress Thumb position
     * @param receiptNumber Popup receipt number
     * @param resourceId Resource ID of the corresponding SeekBar part
     */
    default void onSeekBarProgressChanged(int progress, int receiptNumber, int resourceId) {
    }
}
