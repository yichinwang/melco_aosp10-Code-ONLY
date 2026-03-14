/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

/**
 * The class providing definition value.
 */
public class LogConstants {

    public static final int POPM_FID = 1019;
    public static final int POPS_FID = 1020;

    public static final int LOGID_PM_SHOW_START = 1000;
    public static final int LOGID_PM_SHOW_END = 1001;
    public static final int LOGID_PM_CANCEL_START = 1010;
    public static final int LOGID_PM_CANCEL_END = 1011;
    public static final int LOGID_PM_UPDATE_START = 1020;
    public static final int LOGID_PM_UPDATE_END = 1021;
    public static final int LOGID_PM_ISCHECKED_START = 1030;
    public static final int LOGID_PM_ISCHECKED_END = 1031;
    public static final int LOGID_PM_ADDOBSERVER_START = 1100;
    public static final int LOGID_PM_ADDOBSERVER_END = 1101;
    public static final int LOGID_PM_REMOVEOBSERVER_START = 1110;
    public static final int LOGID_PM_REMOVEOBSERVER_END = 1111;

    public static final int LOGID_PM_SETBINDER = 1200;

    public static final int LOGID_PM_ONSTATECHANGED_RECEIVE = 1300;
    public static final int LOGID_PM_ONSTATECHANGED_CALL = 1301;
    public static final int LOGID_PM_ONLISTVIEWGETVIEW_RECEIVE = 1310;
    public static final int LOGID_PM_ONLISTVIEWGETVIEW_CALL = 1311;
    public static final int LOGID_PM_ONSEEKBARPROGRESSCHANGED_RECEIVE = 1320;
    public static final int LOGID_PM_ONSEEKBARPROGRESSCHANGED_CALL = 1321;

    public static final int LOGID_PM_CREATEINTENT = 1500;
    public static final int LOGID_PM_REGISTERINTENT_START = 1510;
    public static final int LOGID_PM_REGISTERINTENT_END = 1511;
    public static final int LOGID_PM_REGISTERINTENT_ARRAY_START = 1520;
    public static final int LOGID_PM_REGISTERINTENT_ARRAY_END = 1521;
    public static final int LOGID_PM_GET_RECEIPT_NUMBER = 1530;

    public static final int LOGID_PS_SHOW = 2000;
    public static final int LOGID_PS_CANCEL = 2010;
    public static final int LOGID_PS_UPDATE = 2020;
    public static final int LOGID_PS_ISCHECKED = 2030;
    public static final int LOGID_PS_ADDOBSERVER = 2100;
    public static final int LOGID_PS_REMOVEOBSERVER = 2110;

    public static final int LOGID_PS_ONSTATECHANGED = 2300;
    public static final int LOGID_PS_ONCHANGE = 2310;
    public static final int LOGID_PS_ONCHANGE_NONE = 2311;
    public static final int LOGID_PS_TOUCHOUTSIDEDISABLED = 2320;

    public static final int LOGID_PS_BINDERDIED = 2500;
    public static final int LOGID_PS_LOCALECHANGE = 2510;
    public static final int LOGID_PS_ESM_REBOOT = 2520;
    public static final int LOGID_PS_POPUP_STACK_SIZE_OVER = 2530;

    public static final int LOGID_PS_ONAPPSTART_START = 2600;
    public static final int LOGID_PS_ONAPPSTART_FINISH = 2601;
    public static final int LOGID_PS_ONAPPSTART_ERROR = 2602;
    public static final int LOGID_PS_ONAPPRESTART_START = 2610;
    public static final int LOGID_PS_ONAPPRESTART_FINISH = 2611;
    public static final int LOGID_PS_ONAPPRESTART_ERROR = 2612;
    public static final int LOGID_PS_ONAPPSTOP_START = 2620;
    public static final int LOGID_PS_ONAPPSTOP_FINISH = 2621;
    public static final int LOGID_PS_ONAPPSTOP_ERROR = 2622;
    public static final int LOGID_PS_ONAPPRESUME_START = 2630;
    public static final int LOGID_PS_ONAPPRESUME_FINISH = 2631;
    public static final int LOGID_PS_ONAPPRESUME_ERROR = 2632;

    public static final int LOGID_PS_ADDVIEW = 3000;
    public static final int LOGID_PS_REMOVEVIEW = 3010;
    public static final int LOGID_PS_EXTENSION_REMAINTIME = 3020;
    public static final int LOGID_PS_RESTART_TIMER = 3030;
    public static final int LOGID_PS_ONLAYOUT = 3040;
    public static final int LOGID_PS_ONTOTALLAYOUT = 3041;

    public static final int LOGID_PS_PADDING_APPLY = 3050;
    public static final int LOGID_PS_PADDING_ONLAYOUT = 3060;
    public static final int LOGID_PS_MARGIN_APPLY = 3070;
    public static final int LOGID_PS_MARGIN_ONLAYOUT = 3080;

    public static final int LOGID_PS_ONCREATE_START = 3500;
    public static final int LOGID_PS_ONCREATE_END = 3501;
    public static final int LOGID_PS_ONDESTROY_START = 3510;
    public static final int LOGID_PS_ONDESTROY_END = 3511;
    public static final int LOGID_PS_ONSTARTCOMMAND_START = 3520;
    public static final int LOGID_PS_ONSTARTCOMMAND_END = 3521;
    public static final int LOGID_PS_ONBIND_START = 3530;
    public static final int LOGID_PS_ONBIND_END = 3531;

    public static final int LOGID_PS_ONSERVICECONNECTED_START = 3600;
    public static final int LOGID_PS_ONSERVICECONNECTED_END = 3601;
    public static final int LOGID_PS_ONSERVICEDISCONNECTED_START = 3610;
    public static final int LOGID_PS_ONSERVICEDISCONNECTED_END = 3611;

    public static final int PS_ONSTATECHANGED_CALLNO_SHOW_JUDGE_TOP = 1;
    public static final int PS_ONSTATECHANGED_CALLNO_SHOW_JUDGE_REQ = 2;
    public static final int PS_ONSTATECHANGED_CALLNO_CANCEL_REQ = 3;
    public static final int PS_ONSTATECHANGED_CALLNO_CANCEL_TOP = 4;
    public static final int PS_ONSTATECHANGED_CALLNO_CANCEL_UID_TOP = 5;
    public static final int PS_ONSTATECHANGED_CALLNO_TIMEOUT_REQ = 6;
    public static final int PS_ONSTATECHANGED_CALLNO_TIMEOUT_TOP = 7;
    public static final int PS_ONSTATECHANGED_CALLNO_TOUCH_OUTSIDE_REQ = 8;
    public static final int PS_ONSTATECHANGED_CALLNO_TOUCH_OUTSIDE_TOP = 9;
    public static final int PS_ONSTATECHANGED_CALLNO_MIN_TIMEOUT_REQ = 10;
    public static final int PS_ONSTATECHANGED_CALLNO_MIN_TIMEOUT_TOP = 11;

    private LogConstants() {
    }
}
