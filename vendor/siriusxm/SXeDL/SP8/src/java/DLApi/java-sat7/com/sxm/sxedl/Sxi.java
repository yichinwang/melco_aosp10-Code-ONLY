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
        public com.sxm.sxedl.Sxi.Capabilites cap;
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
     * @param output See ::SXMRadio.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sxi.SXMError extractRadio(com.sxm.sxedl.Sxi.Radio output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Selects FA package send option.
     */
    public static enum FAOptions {
        FA_OPTION_QUERY(0),
        FA_OPTION_SELECT(1),
        FA_OPTION_VALIDATE(2),
        FA_OPTION_REPORT(3);

        private int value;

        private FAOptions(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static FAOptions fromValue(int typeCode) {
            for (FAOptions c : FAOptions.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXI FA PACKET COMMAND.
     */
    public static class PackageOptions extends CObject {
        public com.sxm.sxedl.Sxi.FAOptions option;
        public int pkgIndex;
    }
    /**
     * Calls ::sxm_sxi_package.
     * @param input See ::SXI FA PACKET COMMAND.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sxi.SXMError pkg(com.sxm.sxedl.Sxi.PackageOptions input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Selects Module generated audio alert type.
     */
    public static enum AlertType {
        ALERT_DISABLED(0),
        SUBSCRIBER_NOTIFICATION_ALERT(1),
        USER_ALERT_1(2);

        private int value;

        private AlertType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static AlertType fromValue(int typeCode) {
            for (AlertType c : AlertType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Control Left and Right audio channels of the Tone Generator.
     */
    public static enum LeftRightChannels {
        BOTH_DISABLED(0),
        RIGHT_ENABLE(1),
        LEFT_ENABLE(2),
        BOTH_ENABLED(3);

        private int value;

        private LeftRightChannels(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static LeftRightChannels fromValue(int typeCode) {
            for (LeftRightChannels c : LeftRightChannels.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class ToneGenIn extends CObject {
        public com.sxm.sxedl.Sxi.AlertType alertType;
        public com.sxm.sxedl.Sxi.LeftRightChannels leftRightEnable;
        public int toneFreqControl;
        public int toneVolumeAdj;
    }
    /**
     * Calls ::sxm_sxi_tonegen.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sxi.SXMError tonegen(com.sxm.sxedl.Sxi.ToneGenIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    public static final Class<?> EVENTS[] = new Class<?>[]{
    };
}
