/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Wxalerts {

    static final String SERVICE_NAME = "wxalerts";

    /**
     * WxAlerts extract param.
     */
    public static class WxAlertsExtractParam extends CObject {
        /** Optional */
        public Integer list_size;
        /** Optional */
        public Integer start_index;
    }

    /**
     * Alert type object.
     */
    public static class WxAlertType extends CObject {
        /** Optional */
        public Integer code;
        /** Optional */
        public String extref;
        /** Optional */
        public Integer priority;
        /** Optional */
        public String text;
    }

    /**
     * See ::SXMTime.
     */
    public static class Time extends CObject {
        public int day;
        public int hour;
        public int min;
        public int mon;
        public int sec;
        public int year;
    }

    /**
     * 
     */
    public static enum WxAlertsLanguageEnum {
        SXM_WXALERTS_MSG_LANG_ENGLISH(0),
        SXM_WXALERTS_MSG_LANG_SPANISH(1),
        SXM_WXALERTS_MSG_LANG_FRENCH(2);

        private int value;

        private WxAlertsLanguageEnum(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static WxAlertsLanguageEnum fromValue(int typeCode) {
            for (WxAlertsLanguageEnum c : WxAlertsLanguageEnum.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * SXMPoint
     */
    public static class Point extends CObject {
        public double lat;
        public double lon;
    }

    /**
     * 
     */
    public static enum WxAlertLocationTypeEnum {
        SXM_WXALERTS_LOC_TYPE_STATE(0),
        SXM_WXALERTS_LOC_TYPE_MARINE(1),
        SXM_WXALERTS_LOC_TYPE_FIRE(2),
        SXM_WXALERTS_LOC_TYPE_RIVER_GAGE(3);

        private int value;

        private WxAlertLocationTypeEnum(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static WxAlertLocationTypeEnum fromValue(int typeCode) {
            for (WxAlertLocationTypeEnum c : WxAlertLocationTypeEnum.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Alert location object.
     */
    public static class WxAlertLocation extends CObject {
        /** Optional */
        public String extref;
        /** Optional */
        public String exttype;
        /** Optional */
        public Integer locid;
        /** Optional */
        public com.sxm.sxedl.Wxalerts.Point[] points;
        /** Optional */
        public Integer state;
        /** Optional */
        public String text;
        /** Optional */
        public com.sxm.sxedl.Wxalerts.WxAlertLocationTypeEnum type;
    }

    /**
     * Polygon object. Contains point for polygon.
     */
    public static class WxAlertPolygon extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxalerts.Point[] points;
    }

    /**
     * Alert object.
     */
    public static class WxAlertObject extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxalerts.WxAlertType[] alerts;
        /** Optional */
        public com.sxm.sxedl.Wxalerts.Time end_time;
        /** Optional */
        public com.sxm.sxedl.Wxalerts.WxAlertsLanguageEnum language;
        /** Optional */
        public com.sxm.sxedl.Wxalerts.WxAlertLocation[] locations;
        /** Optional */
        public com.sxm.sxedl.Wxalerts.WxAlertPolygon[] polygons;
        /** Optional */
        public Integer priority;
        /** Optional */
        public Integer signature;
        /** Optional */
        public com.sxm.sxedl.Wxalerts.Time start_time;
        /** Optional */
        public Integer state;
        /** Optional */
        public String text;
    }

    /**
     * 
     */
    public static class WxAlertsExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxalerts.WxAlertObject[] data;
    }

    /**
     * See ::SXMResultCode.
     */
    public static enum SXMError {
        SXM_ERR_OK(0),
        SXM_ERR_BUSY(1),
        SXM_ERR_ERROR(2),
        SXM_ERR_FAULT(3),
        SXM_ERR_INVAL(4),
        SXM_ERR_NOENT(5),
        SXM_ERR_NOMEM(6),
        SXM_ERR_PIPE(7),
        SXM_ERR_STATE(8),
        SXM_ERR_THREAD(9),
        SXM_ERR_TIMEOUT(10),
        SXM_ERR_CORRUPT(11),
        SXM_ERR_UNSUPPORTED(12),
        SXM_ERR_RESOURCE(13),
        SXM_ERR_UPDATING(14),
        SXM_ERR_RESET(15),
        SXM_ERR_NO_DB(16),
        SXM_ERR_BAD_DB(17),
        SXM_ERR_NO_LOCS(514),
        SXM_ERR_BAD_LOCS(515),
        SXM_ERR_NO_STATES(516),
        SXM_ERR_BAD_STATES(517),
        SXM_ERR_NO_SUBNOTIFICATION(518),
        SXM_ERR_BAD_CRC(600),
        SXM_ERR_PATHFILE_ERROR(601),
        SXM_ERR_LINK_ESTABLISHED(700),
        SXM_ERR_LINK_PENDING(701),
        SXM_ERR_LINK_LOSS(702),
        SXM_ERR_MOD_TEMP_CRITICAL(703),
        SXM_ERR_MOD_RECONFIGURATION(704),
        SXM_ERR_OTHER(65520),
        SXM_ERR_PARAM(65521);

        private int value;

        private SXMError(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SXMError fromValue(int typeCode) {
            for (SXMError c : SXMError.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }
    /**
     * Calls ::sxm_wxalerts_begin ::sxm_wxalerts_extract/sxm_wxalerts_end
     * @param input WxAlerts extract param.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxalerts.SXMError extract(com.sxm.sxedl.Wxalerts.WxAlertsExtractParam input, com.sxm.sxedl.Wxalerts.WxAlertsExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_wxalerts_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxalerts.SXMError getDebugLevel(com.sxm.sxedl.Wxalerts.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * SXMMBR
     */
    public static class MBR extends CObject {
        public com.sxm.sxedl.Wxalerts.Point ll;
        public com.sxm.sxedl.Wxalerts.Point ur;
    }

    /**
     * WxAlerts modify param.
     */
    public static class WxAlertsModifyParam extends CObject {
        public com.sxm.sxedl.Wxalerts.MBR mbr;
    }
    /**
     * Calls ::sxm_wxalerts_modify
     * @param input WxAlerts modify param.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxalerts.SXMError modify(com.sxm.sxedl.Wxalerts.WxAlertsModifyParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_wxalerts_remove
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxalerts.SXMError remove() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * WxAlerts request param.
     */
    public static class WxAlertsRequestParam extends CObject {
        public com.sxm.sxedl.Wxalerts.MBR mbr;
    }
    /**
     * Calls ::sxm_wxalerts_request
     * @param input WxAlerts request param.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxalerts.SXMError request(com.sxm.sxedl.Wxalerts.WxAlertsRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_wxalerts_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxalerts.SXMError setDebugLevel(com.sxm.sxedl.Wxalerts.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_wxalerts_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxalerts.SXMError start(com.sxm.sxedl.Wxalerts.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static enum ServiceStatus {
        SXM_SERVICE_OK(0),
        SXM_SERVICE_STOPPED(1),
        SXM_SERVICE_STOPPING(2);

        private int value;

        private ServiceStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ServiceStatus fromValue(int typeCode) {
            for (ServiceStatus c : ServiceStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum ServiceSubStatus {
        SXM_SUBS_NONE(0),
        SXM_SUBS_PARTIAL(1),
        SXM_SUBS_FULL(2),
        SXM_SUBS_UNKNOWN(3);

        private int value;

        private ServiceSubStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ServiceSubStatus fromValue(int typeCode) {
            for (ServiceSubStatus c : ServiceSubStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class Status extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxalerts.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Wxalerts.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_wxalerts_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxalerts.SXMError status(com.sxm.sxedl.Wxalerts.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_wxalerts_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxalerts.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_wxalerts_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxalerts.SXMError version(com.sxm.sxedl.Wxalerts.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum WxAlertsStateActionEnum {
        SXM_WXALERTS_ADDED(0),
        SXM_WXALERTS_MODIFIED(1),
        SXM_WXALERTS_REMOVED(2);

        private int value;

        private WxAlertsStateActionEnum(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static WxAlertsStateActionEnum fromValue(int typeCode) {
            for (WxAlertsStateActionEnum c : WxAlertsStateActionEnum.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class WxAlertsEvent extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxalerts.WxAlertsStateActionEnum action;
        /** Optional */
        public Boolean isMarine;
        /** Optional */
        public Integer state;
    }

    /**
     * See ::sxm_wxalerts_request callback
     */
    public static class EvtDsWxalertsData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.wxalerts.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends WxAlertsEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static class DsStatusEvent extends CObject {
        /** Optional */
        public Integer param;
        /** Optional */
        public Integer type;
    }

    /**
     * See ::sxm_wxalerts_start callback
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsWxalertsStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.wxalerts.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsWxalertsData.class,
        EvtDsWxalertsStatus.class
    };
}
