/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base;

public final class XmlConfigurationConstants {

    public static final String TAG_LINK = "Link";
    public static final String TAG_PATHNODE = "PathNode";
    public static final String TAG_PATH = "Path";
    public static final String TAG_DEVICE = "Device";
    public static final String TAG_NET_CONFIG = "NetConfig";
    public static final String TAG_IP_CONFIG = "IPConfig";
    public static final String TAG_IP_PREFIX = "IPPrefix";
    public static final String TAG_IP_ROUTE = "IPRoute";
    public static final String TAG_IP_FILTER = "IPFilter";
    public static final String TAG_IP_FCHAIN = "Chain";
    public static final String TAG_IP_FTARGET = "Target";
    public static final String TAG_IP_FTABLE = "Table";
    public static final String TAG_IP_FACTION = "Action";
    public static final String TAG_IP_FTEMPLATE = "Template";
    public static final String TAG_TABLE = "Table";
    public static final String TAG_SCOPE = "Scope";
    public static final String TAG_SRC = "Src";
    public static final String TAG_GATEWAY = "Gateway";
    public static final String TAG_NETWORK_AGENT = "NetworkAgent";
    public static final String TAG_DNS_SERVERS = "DnsServers";
    public static final String TAG_SPECIFIC = "Specific";
    public static final String PPP_CONFIG = "PppConfig";
    public static final String TAG_PPPD_OPTIONS_FILE = "OptionsFile";
    public static final String TAG_PPPD_CHAT_SCRIPT = "ChatScript";
    public static final String TAG_PPPD_CHAP_SECRETS = "ChapSecrets";
    public static final String TAG_PPPD_ARGS = "Args";
    public static final String TAG_PPP_VENDOR_ID = "PppVendorId";
    public static final String TAG_PPP_PRODUCT_ID = "PppProductId";
    public static final String TAG_RESTRICTION = "Restriction";
    public static final String TAG_PACKAGE_LIST = "PackageList";
    public static final String TAG_AID_LIST = "AidList";
    public static final String TAG_ITEM = "Item";
    public static final String TAG_PARAM = "Param";
    public static final String TAG_CONDITION = "Condition";
    public static final String TAG_OR_CONDITION = "OrCondition";
    public static final String TAG_AND_CONDITION = "AndCondition";
    public static final String TAG_ARP_ENTRY = "Arp";
    public static final String TAG_ARP_IP_ADDRESS = "IPAddr";
    public static final String TAG_ARP_MAC_ADDRESS = "MACAddr";
    public static final String TAG_MAC_ADDRESS = "MacAddress";
    public static final String TAG_MTU = "MTU";

    public static final String ATTR_REF = "ref";
    public static final String ATTR_NAME = "name";
    public static final String ATTR_SUBTYPE = "subtype";
    public static final String ATTR_TYPE = "type";
    public static final String ATTR_CAPABILITIES = "capabilities";
    public static final String ATTR_TRANSPORT = "transport";
    public static final String ATTR_SCORE = "score";
    public static final String ATTR_IS_AVAILABLE = "isAvailable";
    public static final String ATTR_WHEN_ADD = "whenAdd";
    public static final String ATTR_DEFAULT_POLICY = "default";
    public static final String ATTR_POLICY = "policy";
    public static final String ATTR_PACKAGE_BLOCK_TYPE = "type";
    public static final String ATTR_VALUE = "value";
    public static final String ATTR_COND = "cond";

    public static final String WHEN_ADD_STARTUP = "startup";
    public static final String WHEN_ADD_DETECTED = "detected";
    public static final String BUS_TYPE_USB = "usb";
    public static final String SPACE_DELIMITER = " ";
    public static final String EMPTY_STRING = "";
    public static final String PACKAGE_BLOCK_MATCHES = "matches";
    public static final String PACKAGE_BLOCK_BELONGS = "belongs";
    public static final String NETWORK_POLICY_ALLOW = "allow";
    public static final String COND_PARAM_TYPE_CARLINE = "carline";
    public static final String COND_PARAM_TYPE_TBM_PRESENT = "TBM_Present";
    public static final String COND_PARAM_TYPE_TBM_SECOND_GEN = "TBM_Second_Generation";
    public static final String COND_PARAM_TYPE_NET_CFG_TBM = "NetCfg_TBM";
    public static final String COND_PARAM_TYPE_DEBUG = "Debug_Only";
    public static final String COND_PARAM_VALUE_ABSENT = "absent";
    public static final String COND_PARAM_VALUE_PRESENT = "present";

    private XmlConfigurationConstants() {}
}
