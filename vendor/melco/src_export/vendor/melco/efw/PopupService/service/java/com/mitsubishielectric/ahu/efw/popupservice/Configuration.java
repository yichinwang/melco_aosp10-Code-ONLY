/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice;


/**
 * Configuring Popup service.
 */
public final class Configuration {

    /**
     * Maximum number of Popup stack.
     */
    public static final int POPUP_STACK_MAX = 10;
    /**
     * Popup modal setting.
     */
    public static final boolean POPUP_IS_MODAL = false;
    /**
     * Popup allow bind.
     */
    public static final boolean POPUP_ALLOW_BIND = false;

    /**
     * Check if locale change is enabeld.
     * In case of project changing,it should be adapted.
     */
    private static boolean islocaleChangeEnabled() {
        return false;
    }

    /**
     * Locale change enable / disable.
     */
    public static final boolean LOCALE_CHANGE_ENABLED = islocaleChangeEnabled();
    /**
     * Debug mode.
     */
    public static final boolean DEBUG = false;
    /**
     * Same TAG.
     */
    public static final boolean IS_SAME_TAG = false;
    /**
     * Same TAG.
     */
    public static final String TAG = "PopupService";

    /**
     * Constructor.
     */
    private Configuration() {
    }
}
