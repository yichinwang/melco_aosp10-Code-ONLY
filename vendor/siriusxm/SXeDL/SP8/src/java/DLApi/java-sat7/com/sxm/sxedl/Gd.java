/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Gd {

    static final String SERVICE_NAME = "gd";

    /**
     * 
     */
    public static class GdExtractParam extends CObject {
        public String name;
        /** Optional */
        public Boolean skipCurrentPayload;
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
     * Calls ::sxm_gd_begin ::sxm_gd_extract ::sxm_gd_end
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Gd.SXMError extract(com.sxm.sxedl.Gd.GdExtractParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_gd_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Gd.SXMError getDebugLevel(com.sxm.sxedl.Gd.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GdGetDmisParam extends CObject {
        public String name;
    }

    /**
     * 
     */
    public static class GdDmis extends CObject {
        /** Optional */
        public int[] dmis;
    }
    /**
     * Calls ::sxm_gd_get_dmis
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Gd.SXMError getDmis(com.sxm.sxedl.Gd.GdGetDmisParam input, com.sxm.sxedl.Gd.GdDmis output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GdModifyParam extends CObject {
        /** Optional */
        public int[] dmis;
        public String name;
    }
    /**
     * Calls ::sxm_gd_modify
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Gd.SXMError modify(com.sxm.sxedl.Gd.GdModifyParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class GdRemoveParam extends CObject {
        public String name;
    }
    /**
     * Calls ::sxm_gd_remove
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Gd.SXMError remove(com.sxm.sxedl.Gd.GdRemoveParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See ::SXM_GD_DATA_TYPE.
     */
    public static enum GdDataType {
        SXM_GD_XMAPP_DATA_TYPE(0),
        SXM_GD_SDTP_DATA_TYPE(1),
        SXM_GD_RAW_DATA_TYPE(2);

        private int value;

        private GdDataType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GdDataType fromValue(int typeCode) {
            for (GdDataType c : GdDataType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class GdRequestParam extends CObject {
        public int count;
        public int dsi;
        public int maxau;
        public String name;
        public com.sxm.sxedl.Gd.GdDataType type;
    }
    /**
     * Calls ::sxm_gd_request
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Gd.SXMError request(com.sxm.sxedl.Gd.GdRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_gd_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Gd.SXMError setDebugLevel(com.sxm.sxedl.Gd.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_gd_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Gd.SXMError start(com.sxm.sxedl.Gd.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.Gd.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Gd.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_gd_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Gd.SXMError status(com.sxm.sxedl.Gd.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_gd_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Gd.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_gd_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Gd.SXMError version(com.sxm.sxedl.Gd.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GdNotificationData extends CObject {
        public String name;
        public int param1;
        public int param2;
        public int type;
    }

    /**
     * See ::sxm_gd_request callback.
     */
    public static class EvtDsGdNotification implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.gd.notification";
        @Override
        public String getName() { return NAME; }

        public static class Data extends GdNotificationData {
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
     * See ::sxm_gd_start callback.
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsGdStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.gd.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsGdNotification.class,
        EvtDsGdStatus.class
    };
}
