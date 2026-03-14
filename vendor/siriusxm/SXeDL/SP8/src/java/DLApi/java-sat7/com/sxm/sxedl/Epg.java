/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Epg {

    static final String SERVICE_NAME = "epg";

    /**
     * 
     */
    public static class EpgExtractParam extends CObject {
        public int day;
        public int sid;
        /** Optional */
        public Integer time;
    }

    /**
     * 
     */
    public static enum EpgRecordingOption {
        EPG_PROGRAM_RECORD_UNDEFINED(0),
        EPG_PROGRAM_RECORD_NONE(1),
        EPG_PROGRAM_RECORD_RESTRICTED(2),
        EPG_PROGRAM_RECORD_APPROVED(3),
        EPG_PROGRAM_RECORD_ALWAYS(4);

        private int value;

        private EpgRecordingOption(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static EpgRecordingOption fromValue(int typeCode) {
            for (EpgRecordingOption c : EpgRecordingOption.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EpgProgramFlags extends CObject {
        /** Optional */
        public Boolean featured;
        /** Optional */
        public Boolean highlighted;
        /** Optional */
        public Boolean live;
        /** Optional */
        public Boolean new_this;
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
     * See ::SXMEPGProgram.
     */
    public static class EPGProgram extends CObject {
        public int duration;
        public com.sxm.sxedl.Epg.EpgRecordingOption eRecordingOption;
        public com.sxm.sxedl.Epg.EpgProgramFlags flags;
        public String lpname;
        public int original_air_date;
        public String pdesc;
        public int program_id;
        public String sdesc;
        public int series_id;
        public int sid;
        public String spname;
        public com.sxm.sxedl.Epg.Time start_time;
        public int[] topic;
    }

    /**
     * SX-9845-0318 Electronic Program Guide extract object
     */
    public static class EpgExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Epg.EPGProgram[] data;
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
     * Calls ::sxm_epg_begin, ::sxm_epg_extract and ::sxm_epg_end
     * @param output SX-9845-0318 Electronic Program Guide extract object
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Epg.SXMError extract(com.sxm.sxedl.Epg.EpgExtractParam input, com.sxm.sxedl.Epg.EpgExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_epg_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Epg.SXMError getDebugLevel(com.sxm.sxedl.Epg.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_epg_request
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Epg.SXMError request() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_epg_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Epg.SXMError setDebugLevel(com.sxm.sxedl.Epg.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_epg_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Epg.SXMError start(com.sxm.sxedl.Epg.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.Epg.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Epg.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_epg_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Epg.SXMError status(com.sxm.sxedl.Epg.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_epg_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Epg.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_epg_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Epg.SXMError version(com.sxm.sxedl.Epg.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class EpgDataEvent extends CObject {
        /** Optional */
        public Integer day;
    }

    /**
     * See ::sxm_epg_request callback.
     */
    public static class EvtDsEpgData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.epg.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EpgDataEvent {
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
     * See ::sxm_epg_start callback.
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsEpgStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.epg.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsEpgData.class,
        EvtDsEpgStatus.class
    };
}
