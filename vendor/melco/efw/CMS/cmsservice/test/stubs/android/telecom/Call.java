package android.telecom;

public class Call {
    public static class Details {
        public static final int CAPABILITY_HOLD = 1;
        public static final int CAPABILITY_SUPPORT_HOLD = 2;
        public static final int CAPABILITY_MERGE_CONFERENCE = 4;
        public static final int CAPABILITY_SWAP_CONFERENCE = 8;
        public static final int CAPABILITY_UNUSED_1 = 16;
        public static final int CAPABILITY_RESPOND_VIA_TEXT = 32;
        public static final int CAPABILITY_MUTE = 64;
        public static final int CAPABILITY_MANAGE_CONFERENCE = 128;
        public static final int CAPABILITY_SUPPORTS_VT_LOCAL_RX = 256;
        public static final int CAPABILITY_SUPPORTS_VT_LOCAL_TX = 512;
        public static final int CAPABILITY_SUPPORTS_VT_LOCAL_BIDIRECTIONAL = 768;
        public static final int CAPABILITY_SUPPORTS_VT_REMOTE_RX = 1024;
        public static final int CAPABILITY_SUPPORTS_VT_REMOTE_TX = 2048;
        public static final int CAPABILITY_SUPPORTS_VT_REMOTE_BIDIRECTIONAL = 3072;
        public static final int CAPABILITY_SEPARATE_FROM_CONFERENCE = 4096;
        public static final int CAPABILITY_DISCONNECT_FROM_CONFERENCE = 8192;
        public static final int CAPABILITY_SPEED_UP_MT_AUDIO = 262144;
        public static final int CAPABILITY_CAN_UPGRADE_TO_VIDEO = 524288;
        public static final int CAPABILITY_CAN_PAUSE_VIDEO = 1048576;
        public static final int CAPABILITY_CAN_SEND_RESPONSE_VIA_CONNECTION = 2097152;
        public static final int CAPABILITY_CANNOT_DOWNGRADE_VIDEO_TO_AUDIO = 4194304;
        public static final int CAPABILITY_CAN_PULL_CALL = 8388608;
        public static final int CAPABILITY_ADD_PARTICIPANT = 16777216;
        public static final int PROPERTY_CONFERENCE = 1;
        public static final int PROPERTY_GENERIC_CONFERENCE = 2;
        public static final int PROPERTY_EMERGENCY_CALLBACK_MODE = 4;
        public static final int PROPERTY_WIFI = 8;
        public static final int PROPERTY_HIGH_DEF_AUDIO = 16;
        public static final int PROPERTY_ENTERPRISE_CALL = 32;
        public static final int PROPERTY_IS_EXTERNAL_CALL = 64;
        public static final int PROPERTY_HAS_CDMA_VOICE_PRIVACY = 128;
        public static final int PROPERTY_SELF_MANAGED = 256;
        public static final int PROPERTY_ASSISTED_DIALING_USED = 512;
        private final String mTelecomCallId;
        //        private final Uri mHandle;
        //        private final int mHandlePresentation;
        //        private final String mCallerDisplayName;
        //        private final int mCallerDisplayNamePresentation;
        //        private final PhoneAccountHandle mAccountHandle;
        //        private final int mCallCapabilities;
        //        private final int mCallProperties;
        //        private final int mSupportedAudioRoutes = 15;
        //        private final DisconnectCause mDisconnectCause;
        //        private final long mConnectTimeMillis;
        //        private final GatewayInfo mGatewayInfo;
        //        private final int mVideoState;
        //        private final StatusHints mStatusHints;
        //        private final Bundle mExtras;
        //        private final Bundle mIntentExtras;
        //        private final long mCreationTimeMillis;

        //        public Details(String telecomCallId, Uri handle, int handlePresentation, String
        //        callerDisplayName, int callerDisplayNamePresentation, PhoneAccountHandle
        //        accountHandle, int capabilities, int properties, DisconnectCause
        //        disconnectCause, long connectTimeMillis, GatewayInfo gatewayInfo, int
        //        videoState, StatusHints statusHints, Bundle extras, Bundle intentExtras, long
        //        creationTimeMillis) {
        public Details(String telecomCallId) {
            this.mTelecomCallId = telecomCallId;
            //            this.mHandle = handle;
            //            this.mHandlePresentation = handlePresentation;
            //            this.mCallerDisplayName = callerDisplayName;
            //            this.mCallerDisplayNamePresentation = callerDisplayNamePresentation;
            //            this.mAccountHandle = accountHandle;
            //            this.mCallCapabilities = capabilities;
            //            this.mCallProperties = properties;
            //            this.mDisconnectCause = disconnectCause;
            //            this.mConnectTimeMillis = connectTimeMillis;
            //            this.mGatewayInfo = gatewayInfo;
            //            this.mVideoState = videoState;
            //            this.mStatusHints = statusHints;
            //            this.mExtras = extras;
            //            this.mIntentExtras = intentExtras;
            //            this.mCreationTimeMillis = creationTimeMillis;
        }

        //        public boolean can(int capability) {
        //            return can(this.mCallCapabilities, capability);
        //        }

        public static boolean can(int capabilities, int capability) {
            return (capabilities & capability) == capability;
        }

        //        public Uri getHandle() {
        //            return this.mHandle;
        //        }

        public static Call.Details createFromParcelableCall(ParcelableCall parcelableCall) {
            //            return new Call.Details(parcelableCall.getId(),
            //                    parcelableCall.getHandle(),
            // parcelableCall.getHandlePresentation(),
            //                    parcelableCall.getCallerDisplayName(), parcelableCall
            //                    .getCallerDisplayNamePresentation(),
            // parcelableCall.getAccountHandle(),
            //                    parcelableCall.getCapabilities(), parcelableCall.getProperties(),
            //                    parcelableCall.getDisconnectCause(),
            // parcelableCall.getConnectTimeMillis(),
            //                    parcelableCall.getGatewayInfo(), parcelableCall.getVideoState(),
            //                    parcelableCall.getStatusHints(), parcelableCall.getExtras(),
            // parcelableCall
            //                    .getIntentExtras(), parcelableCall.getCreationTimeMillis());
            return new Call.Details(parcelableCall.getId());
        }

        public String getTelecomCallId() {
            return this.mTelecomCallId;
        }

        public boolean equals(Object o) {
            //            if (!(o instanceof Call.Details)) {
            //                return false;
            //            } else {
            //                Call.Details d = (Call.Details)o;
            //                return Objects.equals(this.mHandle, d.mHandle) && Objects.equals(this
            //                .mHandlePresentation, d.mHandlePresentation) && Objects.equals(this
            //                .mCallerDisplayName, d.mCallerDisplayName) && Objects.equals(this
            //                .mCallerDisplayNamePresentation, d.mCallerDisplayNamePresentation) &&
            // Objects
            //                .equals(this.mAccountHandle, d.mAccountHandle) && Objects.equals(this
            //                .mCallCapabilities, d.mCallCapabilities) && Objects.equals(this
            //                .mCallProperties, d.mCallProperties) &&
            // Objects.equals(this.mDisconnectCause, d
            //                .mDisconnectCause) && Objects.equals(this.mConnectTimeMillis, d
            //                .mConnectTimeMillis) && Objects.equals(this.mGatewayInfo,
            // d.mGatewayInfo) &&
            //                Objects.equals(this.mVideoState, d.mVideoState) && Objects.equals(this
            //                .mStatusHints, d.mStatusHints) && Call.areBundlesEqual(this.mExtras,
            // d.mExtras)
            //                && Call.areBundlesEqual(this.mIntentExtras, d.mIntentExtras) &&
            // Objects.equals
            //                (this.mCreationTimeMillis, d.mCreationTimeMillis);
            //            }
            return false;
        }

        public int hashCode() {
            return 0;
            //            return Objects.hash(new Object[]{this.mHandle, this.mHandlePresentation,
            // this
            //            .mCallerDisplayName, this.mCallerDisplayNamePresentation,
            // this.mAccountHandle, this
            //            .mCallCapabilities, this.mCallProperties, this.mDisconnectCause, this
            //            .mConnectTimeMillis, this.mGatewayInfo, this.mVideoState,
            // this.mStatusHints, this
            //            .mExtras, this.mIntentExtras, this.mCreationTimeMillis});
        }
    }
}
