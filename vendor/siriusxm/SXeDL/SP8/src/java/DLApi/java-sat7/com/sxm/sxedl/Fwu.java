/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Fwu {

    static final String SERVICE_NAME = "fwu";

    /**
     * FW update progress
     */
    public static class FwuProgress extends CObject {
        /** Optional */
        public Integer percentCompleted;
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
     * Calls ::sxm_fwu_progress.
     * @param output FW update progress
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Fwu.SXMError progress(com.sxm.sxedl.Fwu.FwuProgress output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * FW update start params
     */
    public static class FwuStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
        /** Optional */
        public Boolean getRadioInfoOnly;
    }
    /**
     * Calls ::sxm_fwu_start.
     * @param input FW update start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Fwu.SXMError start(com.sxm.sxedl.Fwu.FwuStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.Fwu.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Fwu.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_fwu_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Fwu.SXMError status(com.sxm.sxedl.Fwu.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_fwu_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Fwu.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Uploads firmware image. Must be called prior to calling start().
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Fwu.SXMError upload(com.sxm.sxedl.Binary input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See ::sxm_fwu_start callback (type = ::SXM_CALLBACK_FWU_PROGRESS, ...)
     */
    public static class EvtFwuProgress implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.fwu.progress";
        @Override
        public String getName() { return NAME; }

        public static class Data extends FwuProgress {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * Unpacked bitmask of module capabilities. Field 'rawValue' contains packed bitmask from SXe.
     */
    public static class Capabilites extends CObject {
        public boolean advIR;
        public boolean expSmartFavs;
        public boolean extended;
        public boolean ipAuth;
        public boolean ir;
        public int rawValue;
        public boolean recording;
        public boolean slave;
    }

    /**
     * See ::SXMRadio.
     */
    public static class Radio extends CObject {
        public int[] bb_rev;
        public int blen;
        public com.sxm.sxedl.Fwu.Capabilites cap;
        public int[] hdec_rev;
        public int[] hw_rev;
        public int max_smf;
        public int max_sptfl;
        public int max_tmix;
        public int max_twnow;
        public int[] rf_rev;
        public int[] spl_rev;
        public int[] sw_rev;
        public int[] sxi_rev;
        public int[] type;
    }

    /**
     * FW update result of getting radio info only
     */
    public static class FwuRadioInfo extends CObject {
        /** Optional */
        public com.sxm.sxedl.Fwu.SXMError code;
        /** Optional */
        public com.sxm.sxedl.Fwu.Radio radio;
    }

    /**
     * See ::sxm_fwu_start callback (type = ::SXM_CALLBACK_FWU_RADIO_INFO, ...) and ::sxm_sxi_extract_radio function
     */
    public static class EvtFwuRadioinfo implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.fwu.radioinfo";
        @Override
        public String getName() { return NAME; }

        public static class Data extends FwuRadioInfo {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * FW update result
     */
    public static class FwuResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Fwu.SXMError code;
    }

    /**
     * See ::sxm_fwu_start callback (type = ::SXM_CALLBACK_FWU_RESULT, ...)
     */
    public static class EvtFwuResult implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.fwu.result";
        @Override
        public String getName() { return NAME; }

        public static class Data extends FwuResult {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtFwuProgress.class,
        EvtFwuRadioinfo.class,
        EvtFwuResult.class
    };
}
