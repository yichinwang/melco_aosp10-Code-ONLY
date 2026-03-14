/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Ivsm {

    static final String SERVICE_NAME = "ivsm";

    /**
     * 
     */
    public static enum IvsmAckType {
        SXM_IVSM_ACK_NORMAL(0),
        SXM_IVSM_ACK_HIDE(1),
        SXM_IVSM_ACK_NONE(2);

        private int value;

        private IvsmAckType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IvsmAckType fromValue(int typeCode) {
            for (IvsmAckType c : IvsmAckType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class IvsmAckParam extends CObject {
        public com.sxm.sxedl.Ivsm.IvsmAckType ackType;
        public int msgUid;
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
     * Calls ::sxm_ivsm_acknowledge.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError acknowledge(com.sxm.sxedl.Ivsm.IvsmAckParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class IvsmAckTypeResult extends CObject {
        public com.sxm.sxedl.Ivsm.IvsmAckType ackType;
    }
    /**
     * Calls ::sxm_ivsm_current_acknowledgment_type.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError currentAcknowledgmentType(com.sxm.sxedl.Ivsm.IvsmAckTypeResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
    public static class IvsmExtractParam extends CObject {
        public com.sxm.sxedl.Ivsm.IvsmMessageDisplayType type;
    }

    /**
     * 
     */
    public static enum IvsmClipStatus {
        SXM_IVSM_CLIP_STATUS_EMPTY(0),
        SXM_IVSM_CLIP_STATUS_PENDING(1),
        SXM_IVSM_CLIP_STATUS_COLLECTED(2);

        private int value;

        private IvsmClipStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IvsmClipStatus fromValue(int typeCode) {
            for (IvsmClipStatus c : IvsmClipStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class IvsmAudioProps extends CObject {
        /** Optional */
        public Integer bitrate;
        /** Optional */
        public Integer encoderType;
        /** Optional */
        public Integer numDataBytes;
        /** Optional */
        public com.sxm.sxedl.Ivsm.IvsmClipStatus status;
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
    public static enum IvsmMtype {
        SXM_IVSM_MTYPE_UNDEFINED(0),
        SXM_IVSM_MTYPE_TRIAL_WELCOME(1),
        SXM_IVSM_MTYPE_END_OF_TRIAL(2),
        SXM_IVSM_MTYPE_WINBACK_GAWB(4),
        SXM_IVSM_MTYPE_FTA(8),
        SXM_IVSM_MTYPE_SELF_ACTIVATE_TRIAL(16),
        SXM_IVSM_MTYPE_SELF_PAY_ONBOARDING(32),
        SXM_IVSM_MTYPE_SELF_PAY_ENGAGEMENT(64),
        SXM_IVSM_MTYPE_SELF_PAY_NON_PAY(128),
        SXM_IVSM_MTYPE_SPECIAL_OFFER(256),
        SXM_IVSM_MTYPE_SELF_PAY(512),
        SXM_IVSM_MTYPE_UNSUPPORTED(32768);

        private int value;

        private IvsmMtype(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IvsmMtype fromValue(int typeCode) {
            for (IvsmMtype c : IvsmMtype.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class IvsmMessage extends CObject {
        /** Optional */
        public com.sxm.sxedl.Ivsm.Time endTime;
        /** Optional */
        public com.sxm.sxedl.Ivsm.IvsmMtype msgType;
        /** Optional */
        public Integer msgUid;
        /** Optional */
        public String phone;
        /** Optional */
        public Integer recipeId;
        /** Optional */
        public Integer seqNum;
        /** Optional */
        public String textLong;
        /** Optional */
        public String textShort;
        /** Optional */
        public Integer tuneSid;
    }

    /**
     * 
     */
    public static class IvsmExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Ivsm.IvsmAudioProps clipProps;
        /** Optional */
        public String clipurl;
        /** Optional */
        public com.sxm.sxedl.Ivsm.IvsmAudioProps logoProps;
        /** Optional */
        public String logourl;
        /** Optional */
        public com.sxm.sxedl.Ivsm.IvsmMessage msg;
    }
    /**
     * Calls ::sxm_ivsm_extract_message.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError extract(com.sxm.sxedl.Ivsm.IvsmExtractParam input, com.sxm.sxedl.Ivsm.IvsmExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class IvsmMtypes extends CObject {
        public boolean isEndOfTrial;
        public boolean isFta;
        public boolean isSelfActivateTrial;
        public boolean isSelfPay;
        public boolean isSelfPayEngagement;
        public boolean isSelfPayNonPay;
        public boolean isSelfPayOnboarding;
        public boolean isSpecialOffer;
        public boolean isTrialWelcome;
        public boolean isWinbackGawb;
    }

    /**
     * 
     */
    public static class IvsmAssignmentInfo extends CObject {
        /** Optional */
        public com.sxm.sxedl.Ivsm.Time assignmentReceiptTime;
        /** Optional */
        public com.sxm.sxedl.Ivsm.Time audioRefDate;
        /** Optional */
        public com.sxm.sxedl.Ivsm.Time dataRefDate;
        /** Optional */
        public Integer ftaAssignmentSignature;
        /** Optional */
        public Integer ftaRecipeId;
        /** Optional */
        public Integer ftaRecipeSignature;
        /** Optional */
        public com.sxm.sxedl.Ivsm.Time hideFlagsReceiptTime;
        /** Optional */
        public Integer hideFlagsSignature;
        /** Optional */
        public Integer mainAssignmentSignature;
        /** Optional */
        public Integer mainRecipeId;
        /** Optional */
        public Integer mainRecipeSignature;
        /** Optional */
        public com.sxm.sxedl.Ivsm.IvsmMtypes receivedHideFlags;
        /** Optional */
        public com.sxm.sxedl.Ivsm.IvsmMtypes savedHideFlags;
    }

    /**
     * 
     */
    public static class IvsmAssignmentExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Ivsm.IvsmAssignmentInfo ret;
    }
    /**
     * Calls ::sxm_ivsm_get_assignment_info.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError extractassignment(com.sxm.sxedl.Ivsm.IvsmAssignmentExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class IvsmClipExtractParam extends CObject {
        public int id;
    }
    /**
     * return byte array.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError extractclip(com.sxm.sxedl.Ivsm.IvsmClipExtractParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * return byte array.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError extractlogo(com.sxm.sxedl.Ivsm.IvsmClipExtractParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_ivsm_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError getDebugLevel(com.sxm.sxedl.Ivsm.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum IvsmIntParamTag {
        SXM_IVSM_CFG_PARAM_REMIND_ME_LATER_DELAY(0),
        SXM_IVSM_CFG_PARAM_DEFAULT_TUNE_SID(1);

        private int value;

        private IvsmIntParamTag(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IvsmIntParamTag fromValue(int typeCode) {
            for (IvsmIntParamTag c : IvsmIntParamTag.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class IvsmCfgIntParam extends CObject {
        public com.sxm.sxedl.Ivsm.IvsmIntParamTag tag;
    }

    /**
     * 
     */
    public static class IvsmCfgIntParamResult extends CObject {
        /** Optional */
        public Integer ret;
    }
    /**
     * Calls ::sxm_ivsm_config_get_int_param.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError getintparam(com.sxm.sxedl.Ivsm.IvsmCfgIntParam input, com.sxm.sxedl.Ivsm.IvsmCfgIntParamResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum IvsmTxtParamTag {
        SXM_IVSM_CFG_PARAM_IP_URL(0),
        SXM_IVSM_CFG_PARAM_PAG_URL(1);

        private int value;

        private IvsmTxtParamTag(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IvsmTxtParamTag fromValue(int typeCode) {
            for (IvsmTxtParamTag c : IvsmTxtParamTag.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class IvsmCfgTxtParam extends CObject {
        public com.sxm.sxedl.Ivsm.IvsmTxtParamTag tag;
    }

    /**
     * 
     */
    public static class IvsmCfgTxtParamResult extends CObject {
        /** Optional */
        public String ret;
    }
    /**
     * Calls ::sxm_ivsm_config_get_int_param.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError gettextparam(com.sxm.sxedl.Ivsm.IvsmCfgTxtParam input, com.sxm.sxedl.Ivsm.IvsmCfgTxtParamResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_ivsm_remove.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError remove() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class IvsmRequestParam extends CObject {
        /** Optional */
        public Boolean isAssignment;
        /** Optional */
        public Boolean isAudioClip;
        /** Optional */
        public Boolean isConfig;
        /** Optional */
        public Boolean isFtaRecipe;
        /** Optional */
        public Boolean isHideFlags;
        /** Optional */
        public Boolean isMainRecipe;
        /** Optional */
        public Boolean isMessage;
    }
    /**
     * Calls ::sxm_ivsm_request.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError request(com.sxm.sxedl.Ivsm.IvsmRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_ivsm_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError setDebugLevel(com.sxm.sxedl.Ivsm.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static enum IvsmSubsType {
        SXM_IVSM_SUBS_TYPE_AUDIO(0),
        SXM_IVSM_SUBS_TYPE_DATA(1),
        SXM_IVSM_SUBS_TYPE_ALL(2);

        private int value;

        private IvsmSubsType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IvsmSubsType fromValue(int typeCode) {
            for (IvsmSubsType c : IvsmSubsType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * IVSM data service start params
     */
    public static class IvsmStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
        public boolean newStart;
        public com.sxm.sxedl.Ivsm.IvsmSubsType subscriptionType;
    }
    /**
     * Calls ::sxm_ivsm_start.
     * @param input IVSM data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError start(com.sxm.sxedl.Ivsm.IvsmStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.Ivsm.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Ivsm.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_ivsm_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError status(com.sxm.sxedl.Ivsm.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_ivsm_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_ivsm_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ivsm.SXMError version(com.sxm.sxedl.Ivsm.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class IvsmUpdate extends CObject {
        public boolean isAssignment;
        public boolean isAudioClip;
        public boolean isConfig;
        public boolean isFtaRecipe;
        public boolean isHideFlags;
        public boolean isMainRecipe;
        public boolean isMessage;
    }

    /**
     * See ::sxm_ivsm_request callback
     */
    public static class EvtDsIvsmData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.ivsm.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends IvsmUpdate {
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
     * See ::sxm_ivsm_start callback
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsIvsmStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.ivsm.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsIvsmData.class,
        EvtDsIvsmStatus.class
    };
}
