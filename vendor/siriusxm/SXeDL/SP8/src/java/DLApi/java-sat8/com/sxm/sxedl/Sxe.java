/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Sxe {

    static final String SERVICE_NAME = "sxe";

    /**
     * SXe configuration parameters.
     */
    public static class SxeConfiguration extends CObject {
        /** Optional */
        public String baseDir;
        /** Optional */
        public String devicePath;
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
     * Configures SXe SDK
     * @param input SXe configuration parameters.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sxe.SXMError configure(com.sxm.sxedl.Sxe.SxeConfiguration input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See ::SXMSdkEngControl.
     */
    public static enum SdkEngControl {
        SXM_SDK_ENG_DISABLED(0),
        SXM_SDK_ENG_ENABLED(1);

        private int value;

        private SdkEngControl(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SdkEngControl fromValue(int typeCode) {
            for (SdkEngControl c : SdkEngControl.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXMSdkI2SControl.
     */
    public static enum SdkI2SControl {
        SXM_SDK_I2S_SLAVE(0),
        SXM_SDK_I2S_MASTER(1);

        private int value;

        private SdkI2SControl(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SdkI2SControl fromValue(int typeCode) {
            for (SdkI2SControl c : SdkI2SControl.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXMSdkLBTODControl.
     */
    public static enum SdkLBTODControl {
        SXM_SDK_USE_LOW_BAND_LBTOD_WHEN_PRESENT(0),
        SXM_SDK_ALWAYS_ESTIMATE_LBTOD(1);

        private int value;

        private SdkLBTODControl(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SdkLBTODControl fromValue(int typeCode) {
            for (SdkLBTODControl c : SdkLBTODControl.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXMSdkReceiverClassControl.
     */
    public static enum SdkReceiverClassControl {
        SXM_SDK_RECEIVER_CLASS_A(0),
        SXM_SDK_RECEIVER_CLASS_B(1);

        private int value;

        private SdkReceiverClassControl(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SdkReceiverClassControl fromValue(int typeCode) {
            for (SdkReceiverClassControl c : SdkReceiverClassControl.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXMSdkSatIpDecodeControl.
     */
    public static enum SdkSatIpDecodeControl {
        SXM_SDK_DECODE_SAT_TABLES_ONLY(0),
        SXM_SDK_DECODE_SAT_AND_IP_TABLES(1);

        private int value;

        private SdkSatIpDecodeControl(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SdkSatIpDecodeControl fromValue(int typeCode) {
            for (SdkSatIpDecodeControl c : SdkSatIpDecodeControl.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXMSdkCbControl.
     */
    public static enum SdkCbControl {
        SXM_SDK_CALLBACK_DISABLED(0),
        SXM_SDK_CALLBACK_ENABLED(1);

        private int value;

        private SdkCbControl(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SdkCbControl fromValue(int typeCode) {
            for (SdkCbControl c : SdkCbControl.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum IOManagerProfile {
        SXM_IOMANAGER_POWER_DOWN_PROFILE(0),
        SXM_IOMANAGER_IMMEDIATE_PROFILE(1),
        SXM_IOMANAGER_SMALL_PROFILE(2),
        SXM_IOMANAGER_MEDIUM_PROFILE(3),
        SXM_IOMANAGER_LARGE_PROFILE(4);

        private int value;

        private IOManagerProfile(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IOManagerProfile fromValue(int typeCode) {
            for (IOManagerProfile c : IOManagerProfile.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXMSdkLanguage.
     */
    public static enum SdkLanguage {
        SXM_SDK_LANG_ENGLISH(0),
        SXM_SDK_LANG_SPANISH(1),
        SXM_SDK_LANG_FRENCH(2);

        private int value;

        private SdkLanguage(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SdkLanguage fromValue(int typeCode) {
            for (SdkLanguage c : SdkLanguage.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXMSdkUnit.
     */
    public static enum SdkUnit {
        SXM_SDK_UNIT_IMPERIAL(0),
        SXM_SDK_UNIT_METRIC(1);

        private int value;

        private SdkUnit(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SdkUnit fromValue(int typeCode) {
            for (SdkUnit c : SdkUnit.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXMSdkConfig.
     */
    public static class SdkConfig extends CObject {
        /** Optional */
        public com.sxm.sxedl.Sxe.SdkEngControl ENGControl;
        /** Optional */
        public com.sxm.sxedl.Sxe.SdkI2SControl I2SControl;
        /** Optional */
        public com.sxm.sxedl.Sxe.SdkLBTODControl LBTODControl;
        /** Optional */
        public Boolean MRefEnabled;
        /** Optional */
        public com.sxm.sxedl.Sxe.SdkReceiverClassControl ReceiverClassControl;
        /** Optional */
        public com.sxm.sxedl.Sxe.SdkSatIpDecodeControl SatIpWbmdTableControl;
        /** Optional */
        public Integer audioStartDebugFilter;
        /** Optional */
        public com.sxm.sxedl.Sxe.SdkCbControl cbControl;
        /** Optional */
        public com.sxm.sxedl.Sxe.IOManagerProfile ioman_profile_type;
        /** Optional */
        public com.sxm.sxedl.Sxe.SdkLanguage lang;
        /** Optional */
        public Integer playSeconds;
        /** Optional */
        public com.sxm.sxedl.Sxe.SdkUnit unit;
        /** Optional */
        public Integer wbmdDelayTime;
    }
    /**
     * Calls ::sxm_sdk_get_config
     * @param output See ::SXMSdkConfig.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sxe.SXMError getSdkConfig(com.sxm.sxedl.Sxe.SdkConfig output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_sdk_cfiles_clean
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sxe.SXMError sdkCfilesClean() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_sdk_set_config
     * @param input See ::SXMSdkConfig.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sxe.SXMError setSdkConfig(com.sxm.sxedl.Sxe.SdkConfig input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    public static final Class<?> EVENTS[] = new Class<?>[]{
    };
}
