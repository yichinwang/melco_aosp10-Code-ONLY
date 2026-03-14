/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Hap {

    static final String SERVICE_NAME = "hap";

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
     * Calls ::sxm_hap_abort_playback.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Hap.SXMError hapAbortPlayback() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See ::HAP_PLAYBACK_STATUS
     */
    public static enum HapPlaybackStatus {
        HAP_PLAYBACK_STOPPED(0),
        HAP_PLAYBACK_PLAYING(1),
        HAP_PLAYBACK_PAUSED(2);

        private int value;

        private HapPlaybackStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static HapPlaybackStatus fromValue(int typeCode) {
            for (HapPlaybackStatus c : HapPlaybackStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Progress information for currently playing audio data
     */
    public static class HapPlaybackInfo extends CObject {
        public int currentFragmentIndex;
        public int currentProgress;
        public int overallProgress;
        public com.sxm.sxedl.Hap.HapPlaybackStatus playbackStatus;
    }
    /**
     * Calls ::sxm_hap_extract_playback_info.
     * @param output Progress information for currently playing audio data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Hap.SXMError hapExtractPlaybackInfo(com.sxm.sxedl.Hap.HapPlaybackInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * TRUE if HAP service is running and FALSE otherwise
     */
    public static class HapState extends CObject {
        public boolean state;
    }
    /**
     * Calls ::sxm_hap_is_playback_in_progress.
     * @param output TRUE if HAP service is running and FALSE otherwise
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Hap.SXMError hapIsPlaybackInProgress(com.sxm.sxedl.Hap.HapState output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_hap_pause_playback.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Hap.SXMError hapPausePlayback() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_hap_resume_playback.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Hap.SXMError hapResumePlayback() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See ::SXMIVSMMessageDisplayType
     */
    public static enum IvsmMessageDisplayType {
        SXM_IVSM_DISP_TYPE_SUBS_NOTIFICATION(0),
        SXM_IVSM_DISP_TYPE_ONE_TOUCH(1);

        private int value;

        private IvsmMessageDisplayType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IvsmMessageDisplayType fromValue(int typeCode) {
            for (IvsmMessageDisplayType c : IvsmMessageDisplayType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class HapPlaybackParam extends CObject {
        public com.sxm.sxedl.Hap.IvsmMessageDisplayType type;
    }
    /**
     * Calls ::sxm_hap_start_playback.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Hap.SXMError hapStartPlayback(com.sxm.sxedl.Hap.HapPlaybackParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See ::HAP_OPERATION_RESULT
     */
    public static enum HapOperationResult {
        HAP_RESULT_SUCCESS(0),
        HAP_RESULT_FAIL_GENERAL(1),
        HAP_RESULT_FAIL_SXI_TIMEOUT(2),
        HAP_RESULT_FAIL_NOT_ALLOWED(3);

        private int value;

        private HapOperationResult(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static HapOperationResult fromValue(int typeCode) {
            for (HapOperationResult c : HapOperationResult.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::HAP_OPERATION_TYPE
     */
    public static enum HapOperationType {
        HAP_OP_PLAYBACK_START(0),
        HAP_OP_PLAYBACK_ABORT(1),
        HAP_OP_PLAYBACK_PAUSE(2),
        HAP_OP_PLAYBACK_RESUME(3),
        HAP_OP_PLAYBACK_PROGRESS(4),
        HAP_OP_PLAYBACK_COMPLETE(5),
        HAP_OP_SERVICE_STOP(6);

        private int value;

        private HapOperationType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static HapOperationType fromValue(int typeCode) {
            for (HapOperationType c : HapOperationType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class HapData extends CObject {
        public com.sxm.sxedl.Hap.HapOperationResult result;
        public com.sxm.sxedl.Hap.HapOperationType type;
    }

    /**
     * See SXMAudioCallbacks::content(type = ::SXM_AUDIO_CALLBACK_HOST_AUDIO_PLAYBACK, ...).
     */
    public static class EvtHapData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.hap.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends HapData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtHapData.class
    };
}
