/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.hmiinteraction;

final class HmiInteractionConstants {

    static final String RES_MGR_PKG_NAME = "hmi.common.resources";

    static final String ICON_SOS = "ic_sos_help_menubar_icon_selector";
    static final String ICON_ASSIST = "ic_assist_menubar_icon_selector";

    static final String SOS_APP_PACKAGE_NAME = "com.fca.uconnect.sos";
    static final String ASSIST_APP_PACKAGE_NAME = "com.fca.uconnect.assist";

    static final int SOS_ICON_LABEL = hmi.common.resources.R.string.navbar_item_sos;
    static final int HELP_ICON_LABEL = hmi.common.resources.R.string.navbar_item_help;
    static final int ASSIST_ICON_LABEL = hmi.common.resources.R.string.navbar_item_assist;

    private HmiInteractionConstants() {
    }
}
