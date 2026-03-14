/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

/** Interface is used to request Black Screen display/removal */
public interface IBlackScreenControl {
    /**
     * showBlackScreen - to be called when BlackScreen should be shown
     *
     * @param screenOff - true if current infotainment state is ScreenOff, false otherwise
     */
    void showBlackScreen(boolean screenOff);

    /**
     * hideBlackScreen - to be called when BlackScreen should be hidden
     *
     * @param screenOff - true if current infotainment state is ScreenOff, false otherwise
     */
    void hideBlackScreen(boolean screenOff);

    /**
     * removeBlackScreen - to be called when BlackScreen should be removed
     *
     * @param screenOff - true if current infotainment state is ScreenOff, false otherwise
     */
    void removeBlackScreen(boolean screenOff);
}
