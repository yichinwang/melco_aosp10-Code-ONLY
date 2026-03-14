/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface V2vCrl {

    static final String SERVICE_NAME = "v2vcrl";

    /**
     * V2v crl extract result.
     */
    public static class V2vCrlExtractResult extends CObject {
        /** Optional */
        public String name;
        /** Optional */
        public String url;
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
     * Calls ::sxm_v2v_crl_begin ::sxm_v2v_crl_extract ::sxm_v2v_crl_end
     * @param output V2v crl extract result.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.V2vCrl.SXMError extract(com.sxm.sxedl.V2vCrl.V2vCrlExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * V2v crl extract param.
     */
    public static class V2vCrlExtractParam extends CObject {
        public String name;
    }
    /**
     * return byte array
     * @param input V2v crl extract param.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.V2vCrl.SXMError extractcrl(com.sxm.sxedl.V2vCrl.V2vCrlExtractParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_v2vcrl_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.V2vCrl.SXMError getDebugLevel(com.sxm.sxedl.V2vCrl.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_v2v_crl_remove
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.V2vCrl.SXMError remove() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * V2v crl request param.
     */
    public static class V2vCrlRequestParam extends CObject {
        /** Optional */
        public String ignoreName;
    }
    /**
     * Calls ::sxm_v2v_crl_request
     * @param input V2v crl request param.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.V2vCrl.SXMError request(com.sxm.sxedl.V2vCrl.V2vCrlRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_v2vcrl_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.V2vCrl.SXMError setDebugLevel(com.sxm.sxedl.V2vCrl.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_v2vcrl_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.V2vCrl.SXMError start(com.sxm.sxedl.V2vCrl.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.V2vCrl.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.V2vCrl.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_v2vcrl_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.V2vCrl.SXMError status(com.sxm.sxedl.V2vCrl.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_v2vcrl_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.V2vCrl.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_v2vcrl_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.V2vCrl.SXMError version(com.sxm.sxedl.V2vCrl.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DsEmptyEvent extends CObject {
    }

    /**
     * See ::sxm_v2v_crl_request callback
     */
    public static class EvtDsV2vcrlData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.v2vcrl.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsEmptyEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static class V2vCrlProgress extends CObject {
        public int permilComplete;
    }

    /**
     * See ::sxm_v2v_crl_start callback for ::SXM_CALLBACK_PROGRESS
     */
    public static class EvtDsV2vcrlProgress implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.v2vcrl.progress";
        @Override
        public String getName() { return NAME; }

        public static class Data extends V2vCrlProgress {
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
     * See ::sxm_v2v_crl_start callback
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsV2vcrlStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.v2vcrl.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsV2vcrlData.class,
        EvtDsV2vcrlProgress.class,
        EvtDsV2vcrlStatus.class
    };
}
