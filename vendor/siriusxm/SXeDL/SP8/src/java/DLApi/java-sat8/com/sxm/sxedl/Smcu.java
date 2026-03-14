/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Smcu {

    static final String SERVICE_NAME = "smcu";

    /**
     * See ::SXMAudioCAPFWOpObject::CAPStatus.
     */
    public static enum CapStatus {
        SXM_CAPFW_OPERABLE(0),
        SXM_CAPFW_INOPERABLE(1);

        private int value;

        private CapStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CapStatus fromValue(int typeCode) {
            for (CapStatus c : CapStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * CAP Status Object.
     */
    public static class CapStatusObject extends CObject {
        /** Optional */
        public com.sxm.sxedl.Smcu.CapStatus status;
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
     * Calls ::sxm_audio_extract_CAP_status.
     * @param output CAP Status Object.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Smcu.SXMError extractCapStatus(com.sxm.sxedl.Smcu.CapStatusObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXM_APPLY_STATUS_FILE_STATUS.
     */
    public static enum ApplyStatusFileStatus {
        SXM_FILESTATE_NOT_ATTEMPTED(0),
        SXM_FILESTATE_SUCCESS(1),
        SXM_FILESTATE_FAIL(2),
        SXM_FILESTATE_INVALID(3);

        private int value;

        private ApplyStatusFileStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ApplyStatusFileStatus fromValue(int typeCode) {
            for (ApplyStatusFileStatus c : ApplyStatusFileStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum ModFwuErrorCode {
        FWU_NOT_IN_PROGRESS_CMD_INVALID(0),
        PACKET_IGNORED_FIRST_PACKET_ID_ERROR(1),
        PACKET_IGNORED_PACKET_ID_OUT_OF_SEQ(2),
        PACKET_IGNORED_ALL_PACKETS_RECEIVED(3),
        FWU_ABORTED_INVALID_HDR_START_BYTES(4),
        FWU_ABORTED_INVALID_HDR_END_BYTES(5),
        FWU_ABORTED_UNKNOWN_BINARY_TYPE(6),
        FWU_ABORTED_INVALID_HDR_NUM_OF_BYTES(7),
        FWU_ABORTED_HDR_NUM_OF_BYTES_DISPATCH_MISMATCH(8),
        FWU_ABORTED_HDR_CHECKSUM_INVALID(9),
        FWU_ABORTED_FIRMWARE_CHECKSUM_INVALID(10),
        FWU_ABORTED_MISSING_MOD_RESET(11),
        FWU_ABORTED_INVALID_BINARY_HEADER_VERSION(12),
        FWU_ABORTED_INVALID_BINARY_HEADER_VARIABLE_FIELD(13),
        FWU_ABORTED_DIGITAL_SIG_MISSING_FROM_BINARY_HEADER(14),
        FWU_ABORTED_INVALID_NUMBER_OF_HEADER_BYTES(16),
        FWU_ABORTED_ATTEMPT_TO_REVERT_TO_PREV_COP_FW(17),
        FWU_ABORTED_MAX_NUM_OF_ATTEMPTS_FOR_THIS_BINARY(18),
        SXM_APPLY_PKT_ERR_DEFAULT(255);

        private int value;

        private ModFwuErrorCode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ModFwuErrorCode fromValue(int typeCode) {
            for (ModFwuErrorCode c : ModFwuErrorCode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXM_APPLY_STATUS_STATE.
     */
    public static enum ApplyStatusState {
        SXM_USTATE_IDLE(0),
        SXM_USTATE_APPLYING(1),
        SXM_USTATE_DONE(2),
        SXM_USTATE_PREEMPTED(3),
        SXM_USTATE_WAITING(4);

        private int value;

        private ApplyStatusState(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ApplyStatusState fromValue(int typeCode) {
            for (ApplyStatusState c : ApplyStatusState.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::APPLY_STATUS_TYPE.
     */
    public static class ApplyStatusType extends CObject {
        /** Optional */
        public Integer CAPFileComplete;
        /** Optional */
        public String CAPFileName;
        /** Optional */
        public com.sxm.sxedl.Smcu.ApplyStatusFileStatus CAPFileStatus;
        /** Optional */
        public Integer COPFileComplete;
        /** Optional */
        public String COPFileName;
        /** Optional */
        public com.sxm.sxedl.Smcu.ApplyStatusFileStatus COPFileStatus;
        /** Optional */
        public com.sxm.sxedl.Smcu.ModFwuErrorCode ModFwuCapErrorCode;
        /** Optional */
        public com.sxm.sxedl.Smcu.ModFwuErrorCode ModFwuCopErrorCode;
        /** Optional */
        public com.sxm.sxedl.Smcu.SXMError fail_code;
        /** Optional */
        public com.sxm.sxedl.Smcu.ApplyStatusState state;
    }
    /**
     * Calls ::sxm_audio_extract_cuds_update_apply_status.
     * @param output See ::APPLY_STATUS_TYPE.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Smcu.SXMError extractCudsUpdateApplyStatus(com.sxm.sxedl.Smcu.ApplyStatusType output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_audio_extract_smcu_update_apply_status.
     * @param output See ::APPLY_STATUS_TYPE.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Smcu.SXMError extractSmcuUpdateApplyStatus(com.sxm.sxedl.Smcu.ApplyStatusType output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
        public com.sxm.sxedl.Smcu.ModuleId moduleId;
        public int[] productionData;
        public String radioIdString;
        public int sxi8VersionA;
        public int sxi8VersionB;
        public int tunerFWVersionA;
        public int tunerFWVersionB;
        public int tunerFWVersionC;
        public int tunerHwVersion;
        public com.sxm.sxedl.Smcu.TunerId tunerId;
    }
    /**
     * Calls ::sxm_audio_extract_smcu_update_radio.
     * @param output See SXMRadio.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Smcu.SXMError extractSmcuUpdateRadio(com.sxm.sxedl.Smcu.Radio output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Start DL SMCU service in standalone mode. Must be called only in case of Audio is not started.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Smcu.SXMError startStandalone() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Stop standalone DL SMCU service. Must be called after update process complete only in case of Audio is not started. It cannot abort active update process (returns SXM_ERR_STATE).
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Smcu.SXMError stopStandalone() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See ::SXM_AUDIO_UPDATE_VALID.
     */
    public static class AudioUpdateValid extends CObject {
        /** Optional */
        public com.sxm.sxedl.Smcu.SXMError CAPResult;
        /** Optional */
        public com.sxm.sxedl.Smcu.SXMError COPResult;
    }
    /**
     * Calls ::sxm_audio_update_host_apply.
     * @param output See ::SXM_AUDIO_UPDATE_VALID.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Smcu.SXMError updateHostApply(com.sxm.sxedl.Smcu.AudioUpdateValid output) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Uploads CAP firmware image. Must be called prior to calling updateHostApply().
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Smcu.SXMError uploadCap(com.sxm.sxedl.Binary input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Uploads COP firmware image. Must be called prior to calling updateHostApply().
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Smcu.SXMError uploadCop(com.sxm.sxedl.Binary input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See ::SXM_AUDIO_CALLBACK_RADIO (type = ::SXM_AUDIO_RADIO_CAP_INOP_UPDATE)
     */
    public static class EvtSmcuCapStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.smcu.cap.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends CapStatusObject {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * See ::SXM_AUDIO_CALLBACK_RADIO (type = ::SXM_AUDIO_RADIO_CUDS_FW_UPDATE)
     */
    public static class EvtSmcuCudsUpdateApplyStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.smcu.cuds.update.apply.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends ApplyStatusType {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * See ::SXM_AUDIO_CALLBACK_SMCU_DONE
     */
    public static class EvtSmcuHostUpdateApplyDone implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.smcu.host.update.apply.done";
        @Override
        public String getName() { return NAME; }

        public static class Data extends ApplyStatusType {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * See ::SXM_AUDIO_CALLBACK_RADIO (type = ::SXM_AUDIO_RADIO_SMCU_FW_UPDATE)
     */
    public static class EvtSmcuHostUpdateApplyStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.smcu.host.update.apply.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends ApplyStatusType {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtSmcuCapStatus.class,
        EvtSmcuCudsUpdateApplyStatus.class,
        EvtSmcuHostUpdateApplyDone.class,
        EvtSmcuHostUpdateApplyStatus.class
    };
}
