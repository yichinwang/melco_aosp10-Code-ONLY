/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Ca {

    static final String SERVICE_NAME = "ca";

    /**
     * Unpacked bitmask of Authorization State Identifier for ASU status. Field 'rawValue' contains packed bitmask from SXe.
     */
    public static class ASidSlotStatus extends CObject {
        /** Optional */
        public Boolean expired;
        /** Optional */
        public Integer expiryDayCount;
        /** Optional */
        public Integer expiryDayFrac;
        /** Optional */
        public Boolean mpfaPending;
        /** Optional */
        public Boolean pending;
        /** Optional */
        public Integer rawValue;
    }

    /**
     * Unpacked bitmask of Global Authorization Status for ASU. Field 'rawValue' contains packed bitmask from SXe.
     */
    public static class GlobalStatus extends CObject {
        /** Optional */
        public Boolean blocked;
        /** Optional */
        public Boolean defaultPending;
        /** Optional */
        public Boolean dmiDelta;
        /** Optional */
        public Boolean keyed;
        /** Optional */
        public Boolean latched;
        /** Optional */
        public Boolean mpfaPreselect;
        /** Optional */
        public Integer rawValue;
        /** Optional */
        public Boolean scMismatch;
        /** Optional */
        public Boolean sidDelta;
    }

    /**
     * See SXMAuthDetailedStatus.
     */
    public static class AuthDetailedStatus extends CObject {
        /** Optional */
        public Integer aSid1;
        /** Optional */
        public int[] aSid1DmiVector;
        /** Optional */
        public int[] aSid1SidVector;
        /** Optional */
        public com.sxm.sxedl.Ca.ASidSlotStatus aSid1SlotStatus;
        /** Optional */
        public Integer aSid2;
        /** Optional */
        public int[] aSid2DmiVector;
        /** Optional */
        public int[] aSid2SidVector;
        /** Optional */
        public com.sxm.sxedl.Ca.ASidSlotStatus aSid2SlotStatus;
        /** Optional */
        public int[] defaultDmiVector;
        /** Optional */
        public int[] defaultSidVector;
        /** Optional */
        public com.sxm.sxedl.Ca.GlobalStatus globalStatus;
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
     * Calls ::sxm_audio_extract_authorization_detailed_status.
     * @param output See SXMAuthDetailedStatus.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ca.SXMError extractAuthDetailedStatus(com.sxm.sxedl.Ca.AuthDetailedStatus output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXMAuthStatus.
     */
    public static class AuthStatus extends CObject {
        /** Optional */
        public Integer aSID1;
        /** Optional */
        public com.sxm.sxedl.Ca.ASidSlotStatus aSID1SlotStatus;
        /** Optional */
        public Integer aSID2;
        /** Optional */
        public com.sxm.sxedl.Ca.ASidSlotStatus aSID2SlotStatus;
    }
    /**
     * Calls ::sxm_audio_extract_authorization_status.
     * @param output See ::SXMAuthStatus.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ca.SXMError extractAuthStatus(com.sxm.sxedl.Ca.AuthStatus output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXMPackage and ::SXM8Package.
     */
    public static class Package extends CObject {
        /** Optional */
        public Integer asid1;
        /** Optional */
        public Integer asid2;
        /** Optional */
        public int[] buffer;
        /** Optional */
        public int[] selectionPellet;
    }
    /**
     * Calls ::sxm_audio_extract_package.
     * @param output See ::SXMPackage and ::SXM8Package.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ca.SXMError extractPackage(com.sxm.sxedl.Ca.Package output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum CAPErrorCode {
        CAP_ERROR_OTHER(-1),
        CAP_ERROR_CYNVHBUSY(82),
        CAP_ERROR_CYNVHFAULT(86),
        CAP_ERROR_CYPENDING(87),
        CAP_ERROR_CYOTPINVALID(91),
        CAP_ERROR_CYINVALIDPARAMETERS(93),
        CAP_ERROR_CYINVALIDRESPONSESIZE(95),
        CAP_ERROR_CYDBINVALID(98),
        CAP_ERROR_CYMPSINDEX(145),
        CAP_ERROR_CYMPSREVOKED(146),
        CAP_ERROR_CYMPSALREADYSELECTED(147),
        CAP_ERROR_CYMPSEMPTY(148),
        CAP_ERROR_CYMPSUNSELECTED(149),
        CAP_ERROR_CYMPSINVALID(150),
        CAP_ERROR_CYMPSMISSING(151);

        private int value;

        private CAPErrorCode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CAPErrorCode fromValue(int typeCode) {
            for (CAPErrorCode c : CAPErrorCode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum CAErrorCode {
        CA_ERROR_CAP_PARAM1(0),
        CA_ERROR_CAP_PARAM2(1),
        CA_ERROR_CAP_RETURNED_AN_ERROR_CODE(2),
        CA_ERROR_CAP_DID_NOT_RESPOND_TO_COMMAND(3),
        CA_ERROR_CAP_FATALLY_UNRESPONSIVE(4),
        CA_ERROR_CAP_FAILED_TO_BOOT_OR_INITIALIZE(5);

        private int value;

        private CAErrorCode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CAErrorCode fromValue(int typeCode) {
            for (CAErrorCode c : CAErrorCode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXMModuleCAPErrorResponse.
     */
    public static class CapErrorResponse extends CObject {
        /** Optional */
        public com.sxm.sxedl.Ca.CAPErrorCode capErrorCode;
        /** Optional */
        public com.sxm.sxedl.Ca.CAErrorCode errorCode;
        /** Optional */
        public String errorText;
    }

    /**
     * See ::SXMAudioAuthPelletObject.
     */
    public static class AudioAuthPelletObject extends CObject {
        public int[] authStatePellet;
    }

    /**
     * See ::SXMModuleAuthPelletResponse and ::SXMModuleAuthPelletErrorResponse.
     */
    public static class AuthPelletExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Ca.CapErrorResponse authError;
        /** Optional */
        public com.sxm.sxedl.Ca.AudioAuthPelletObject authPellet;
    }
    /**
     * Calls ::sxm_audio_auth_pellet_get.
     * @param output See ::SXMModuleAuthPelletResponse and ::SXMModuleAuthPelletErrorResponse.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ca.SXMError getAuthPellet(com.sxm.sxedl.Ca.AuthPelletExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Input parameter for deviceAuth.
     */
    public static class IPDeviceAuthIn extends CObject {
        public int[] challengeRequest;
    }

    /**
     * See ::SXMIPDeviceAuth.
     */
    public static class IPDeviceAuth extends CObject {
        public int[] challengeResponse;
    }

    /**
     * See ::SXMModuleIpDeviceAuthResponse and ::SXMModuleIpDeviceAuthErrorResponse.
     */
    public static class IpDeviceAuthExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Ca.CapErrorResponse authError;
        /** Optional */
        public com.sxm.sxedl.Ca.IPDeviceAuth ipDeviceAuth;
    }
    /**
     * Calls ::sxm_audio_ip_device_auth_get.
     * @param input Input parameter for deviceAuth.
     * @param output See ::SXMModuleIpDeviceAuthResponse and ::SXMModuleIpDeviceAuthErrorResponse.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ca.SXMError getIpDeviceAuth(com.sxm.sxedl.Ca.IPDeviceAuthIn input, com.sxm.sxedl.Ca.IpDeviceAuthExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum SelectPackageCommand {
        SELECT_PACKAGE_PELLET_REQUEST(0),
        SELECT_PACKAGE_FACTORY_ACTIVATION(1),
        LEGACY_VALIDATE_COMMAND_SEQUENCE(2);

        private int value;

        private SelectPackageCommand(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SelectPackageCommand fromValue(int typeCode) {
            for (SelectPackageCommand c : SelectPackageCommand.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::sxm_audio_select_package().
     */
    public static class SelectPackageIn extends CObject {
        public com.sxm.sxedl.Ca.SelectPackageCommand command;
        /** Optional */
        public Integer index;
    }
    /**
     * Calls ::sxm_audio_select_package.
     * @param input See ::sxm_audio_select_package().
     * @param output See ::SXMModuleCAPErrorResponse.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ca.SXMError selectPackage(com.sxm.sxedl.Ca.SelectPackageIn input, com.sxm.sxedl.Ca.CapErrorResponse output) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_audio_ca_container_set.
     * @param output See ::SXMModuleCAPErrorResponse.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ca.SXMError setCaContainer(com.sxm.sxedl.Binary input, com.sxm.sxedl.Ca.CapErrorResponse output) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See SXMAudioCallbacks::radio(type = ::SXM_AUDIO_CALLBACK_RADIO, SXM_AUDIO_RADIO_AUTH_STATUS).
     */
    public static class EvtCaAuth implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ca.auth";
        @Override
        public String getName() { return NAME; }

        public static class Data extends AuthStatus {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static class DsEmptyEvent extends CObject {
    }

    /**
     * See SXMAudioCallbacks::radio(type = ::SXM_AUDIO_CALLBACK_RADIO, SXM_AUDIO_RADIO_AUTH_DETAILED_STATUS).
     */
    public static class EvtCaAuthdetail implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ca.authdetail";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsEmptyEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * See SXMAudioCallbacks::radio(type = ::SXM_AUDIO_CALLBACK_RADIO, SXM_AUDIO_RADIO_PACKAGE).
     */
    public static class EvtCaPackage implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ca.package";
        @Override
        public String getName() { return NAME; }

        public static class Data extends Package {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtCaAuth.class,
        EvtCaAuthdetail.class,
        EvtCaPackage.class
    };
}
