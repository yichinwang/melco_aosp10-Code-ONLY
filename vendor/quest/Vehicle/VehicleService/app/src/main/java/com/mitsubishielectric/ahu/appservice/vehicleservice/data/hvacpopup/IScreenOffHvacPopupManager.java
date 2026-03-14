package com.mitsubishielectric.ahu.appservice.vehicleservice.data.hvacpopup;

import android.graphics.Point;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacData;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacUpdateData;

public interface IScreenOffHvacPopupManager {

    /**
     * @breif Method to show hvac popup.
     * @param width Current width of the view.
     * @param height Current height of the view.
     * @param x X position.
     * @param y Y position.
     * @param view Current Remote view.
     * @param buttonInfo Button info
     * @param seekBarInfo Seekbar Info
     */
    void showPopup(int width, int height, int x, int y, RemoteViews view, int [] buttonInfo,
                   int [] seekBarInfo);

    /**
     * @breif Method to show hvac popup.
     * @param hvacData Popup X,Y popup position.
     */
    void showPopup(HvacData hvacData);

    /**
     * @breif Method to show hvac popup.
     * @param width Current width of the view.
     * @param height Current height of the view.
     * @param mPoint Popup X,Y popup position.
     * @param view Current Remote view.
     */
    void showPopup(int width, int height, Point mPoint, RemoteViews view,
                   int[] buttons);

    /**
     * @breif Method to show hvac popup.
     * @param width Current width of the view.
     * @param height Current height of the view.
     * @param mPoint Popup X,Y popup position.
     * @param view Current Remote view.
     */
    void showPopup(int width, int height, Point mPoint, RemoteViews view,
                   int[] buttons, int[] seekbarids);

    /**
     * @breif Method to show hvac popup.
     * @param updateData Popup X,Y popup position.
     */
    void updateLastPopup(HvacUpdateData updateData);

    /**
     * @breif Method to close hvac popup.
     */
    void closePopup();

}
