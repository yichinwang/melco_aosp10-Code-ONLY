/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Sxi {

    static final String SERVICE_NAME = "sxi";

    /**
     * 
     */
    public static enum ModuleId {
        REFERENCE_RECEIVER(0),
        GEN8_CE_TEST_PRODUCT(1),
        X28B(2),
        X28Bf(3),
        X28A(4),
        X28Af(5),
        X28N(6),
        X28Nf(7),
        ENDEAVOR_CE_PRODUCT(8);

        private int value;

        private ModuleId(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ModuleId fromValue(int typeCode) {
            for (ModuleId c : ModuleId.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum TunerId {
        BROADCOM_MODEL_TBD(0),
        NXP_MODEL_TBD(1),
        ADI_MODEL_TBD(2);

        private int value;

        private TunerId(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TunerId fromValue(int typeCode) {
            for (TunerId c : TunerId.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See SXMRadio.
     */
    public static class Radio extends CObject {
        public int blen;
        public int capabilities;
        public int capfwVersion;
        public int copfwVersionA;
        public int copfwVersionB;
        public int copfwVersionC;
        public int[] ivsmId;
        public int max_smf;
        public int max_sptfl;
        public int max_tmix;
        public int moduleHwVersion;
        public com.sxm.sxedl.Sxi.ModuleId moduleId;
        public int[] productionData;
        public String radioIdString;
        public int sxi8VersionA;
        public int sxi8VersionB;
        public int tunerFWVersionA;
        public int tunerFWVersionB;
        public int tunerFWVersionC;
        public int tunerHwVersion;
        public com.sxm.sxedl.Sxi.TunerId tunerId;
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
     * Calls ::sxm_sxi_extract_radio.
     * @param output See SXMRadio.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sxi.SXMError extractRadio(com.sxm.sxedl.Sxi.Radio output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    public static final Class<?> EVENTS[] = new Class<?>[]{
    };
}
