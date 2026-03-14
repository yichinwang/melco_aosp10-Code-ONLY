/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

final class TbmPluginConstants {

    static final String USB_TBM_EXT_LINK_ENT_NAME = "tbm_link";
    static final String USB_TBM_EXT_PATH_ENT_NAME = "tbm_path";
    static final String USB_TBM_PATHNODE_ENTITY_NAME = "usb_tbm_plugin_pathnode";
    static final String USB_TBM_PATH_ENTITY_NAME = "usb_tbm_plugin_path";

    static final String ETH_TBM_EXT_LINK_ENTITY_NAME = "tbm_link_vlan";
    static final String ETH_TBM_EXT_PATH_ENTITY_NAME = "tbm_path_vlan";
    static final String ETH_TBM_PATHNODE_ENTITY_NAME = "eth_tbm_plugin_pathnode";
    static final String ETH_TBM_PATH_ENTITY_NAME = "eth_tbm_plugin_path";

    static final int NET_CAPABILITY_TCU = 61;

    private TbmPluginConstants() {
    }
}
