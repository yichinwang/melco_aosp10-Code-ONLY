/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Promo {

    static final String SERVICE_NAME = "promo";

    /**
     * 
     */
    public static class PromoExtractParam extends CObject {
        public int promoKey;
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
     * Calls ::sxm_promo_extract
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Promo.SXMError extractPromoImage(com.sxm.sxedl.Promo.PromoExtractParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum Code {
        SXM_PROMO_CODE_SHOW(0),
        SXM_PROMO_CODE_EVENT(1),
        SXM_PROMO_CODE_CHANNEL(2),
        SXM_PROMO_CODE_AOD(3),
        SXM_PROMO_CODE_IPASSET(4);

        private int value;

        private Code(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static Code fromValue(int typeCode) {
            for (Code c : Code.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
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
    public static class PromoInfo extends CObject {
        /** Optional */
        public Integer aodRef;
        /** Optional */
        public com.sxm.sxedl.Promo.Code code;
        /** Optional */
        public Integer display;
        /** Optional */
        public Integer eventID;
        /** Optional */
        public com.sxm.sxedl.Promo.Time expires;
        /** Optional */
        public Integer imageSize;
        /** Optional */
        public Integer ipref;
        /** Optional */
        public Integer live;
        /** Optional */
        public Integer promoCode;
        /** Optional */
        public Integer promoKey;
        /** Optional */
        public com.sxm.sxedl.Promo.Time start;
        /** Optional */
        public String text1;
        /** Optional */
        public String text2;
        /** Optional */
        public String text3;
        /** Optional */
        public Integer wsid;
    }
    /**
     * Calls ::sxm_promo_extract
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Promo.SXMError extractPromoInfo(com.sxm.sxedl.Promo.PromoExtractParam input, com.sxm.sxedl.Promo.PromoInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_promo_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Promo.SXMError getDebugLevel(com.sxm.sxedl.Promo.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_promo_request
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Promo.SXMError request() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_promo_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Promo.SXMError setDebugLevel(com.sxm.sxedl.Promo.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_promo_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Promo.SXMError start(com.sxm.sxedl.Promo.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.Promo.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Promo.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_promo_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Promo.SXMError status(com.sxm.sxedl.Promo.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_promo_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Promo.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_promo_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Promo.SXMError version(com.sxm.sxedl.Promo.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class PromoDataEvent extends CObject {
        /** Optional */
        public Integer promoKey;
    }

    /**
     * See ::sxm_promo_request callback
     */
    public static class EvtDsPromoData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.promo.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends PromoDataEvent {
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
     * See ::sxm_promo_start callback
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsPromoStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.promo.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsPromoData.class,
        EvtDsPromoStatus.class
    };
}
