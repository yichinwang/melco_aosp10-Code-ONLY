package com.mitsubishielectric.ahu.android.carplay;

import java.lang.Object;
import java.lang.String;


public class CarPlayResourceManager extends Object {
    private static final String TAG = "CarPlayResourceManager";

    public static final int APPSTATE_NONE = 0;
    public static final int APPSTATE_SPEECH = 1;
    public static final int APPSTATE_PHONECALL = 2;
    public static final int APPSTATE_TURNBYTURN = 3;

    public static final int SCREEN = 1;
    public static final int AUDIO = 2;

    public static final int CONSTRAINT_INVALID = 0;
    public static final int CONSTRAINT_ANYTIME = 1;
    public static final int CONSTRAINT_USER = 2;
    public static final int CONSTRAINT_NEVER = 3;

    public static final int ENTITY_NONE = 0;
    public static final int ENTITY_CONTROLLER = 1;
    public static final int ENTITY_ACCESSORY = 2;
    public static final int ENTITY_WAITING_AVAILABLE = 3;

    public static final int PRIORITY_INVALID = 0;
    public static final int PRIORITY_NICETOHAVE = 1;
    public static final int PRIORITY_USER = 2;

    public static final int SPEECH_NONE = -1;
    public static final int SPEECH_INVALID = 0;
    public static final int SPEECH_SPEAKING = 1;
    public static final int SPEECH_RECOGNIZING = 2;

    public static final int STATUS_BUSY = 0;
    public static final int STATUS_AVAILABLE = 1;

    public static final int TRANSFER_NONE = 0 ;
    public static final int TRANSFER_TAKE = 1;
    public static final int TRANSFER_UNTAKE = 2;
    public static final int TRANSFER_BORROW = 3;
    public static final int TRANSFER_UNBORROW = 4;

    public static final String BorrowID_NativeVR = "nativeVR";
    public static final String BorrowID_BackupCamera = "backupCamera";
    public static final String BorrowID_PhoneCall = "phoneCall";
    public static final String BorrowID_UINotification = "uiNotification";
    public static final String BorrowID_Standby = "standby";
    public static final String BorrowID_DisplayOff = "displayOff";
    public static final String BorrowID_AudioOff = "audioOff";
    public static final String BORROWID_3RDAPP = "3rdPartyApp";

    public static final int TRISTATE_FALSE = 0 ;
    public static final int TRISTATE_INVALID = -1 ;
    public static final int TRISTATE_TRUE = 1;

    public static abstract class AppFocus {
        protected CarPlayNative mNative = null;
        public abstract int release() throws java.lang.Exception;
        public abstract int request() throws java.lang.Exception;
    }
    AudioResource mAudioResource;
    NavigationFocus mNavigationFocus;
    PhoneCallFocus mPhoneCallFocus;
    ScreenResource mScreenResource;
    VoiceFocus mVoiceFocus;

    public AudioResource audioResource() {
        if (mAudioResource == null) {
            mAudioResource = new AudioResource();
        }
        return mAudioResource;
    }

    public int changeAppState(int speechMode, boolean phoneCall, boolean turnByTurn) {
        return CarPlayNative.getInstance().changeAppState(speechMode, phoneCall, turnByTurn);
    }

    public int changeResourceStates(AudioResource.Change audioChange, ScreenResource.Change screenChange, CarPlayResourceManager.AppStateChange appStateChange) {
        return 1;
    }

    public NavigationFocus navigationFocus() {
        if (mNavigationFocus == null) {
            mNavigationFocus = new NavigationFocus();
        }
        return mNavigationFocus;
    }

    public PhoneCallFocus phoneFocus() {
        if (mPhoneCallFocus == null) {
            mPhoneCallFocus = new PhoneCallFocus();
        }
        return mPhoneCallFocus;
    }

    public ScreenResource screenResource() {
        if (mScreenResource == null) {
            mScreenResource = new ScreenResource();
        }
        return mScreenResource;
    }

    public VoiceFocus voiceFocus() {
        if (mVoiceFocus == null) {
            mVoiceFocus = new VoiceFocus();
        }
        return mVoiceFocus;
    }

    public static final class AppStateChange {
        public AppStateChange(int phoneActive, int turnByturnActive, int speechMode) {
            mPhone = phoneActive;
            mTbt = turnByturnActive;
            mSpeech = speechMode;
        }
        public int mPhone;
        public int mTbt;
        public int mSpeech;
    }

    public static abstract class Resource extends Object {
        protected CarPlayNative mNative = null;
        public abstract int acquire(ResourceChange resourceChange) throws java.lang.Exception;
        public abstract int available() throws java.lang.Exception;
        public abstract int release(int transfer) throws java.lang.Exception;
    }

    public static class PermanentResource extends Object {
        public int mPermanentEntity;
        public int mTakeConstraint;
        public int mBorrowConstraint;

        /**
         * default Constructor.
         */
        public PermanentResource() {
            mPermanentEntity = ENTITY_CONTROLLER;
            mTakeConstraint = CONSTRAINT_INVALID;
            mBorrowConstraint = CONSTRAINT_INVALID;
        }

        /**
         * PermanentResource.
         * @param permanentEntity  see CarPlayResourceManager.ENTITY_*
         * @param takeConstraint  see CarPlayResourceManager.CONSTRAINT_*
         * @param borrowConstraint  see CarPlayResourceManager.CONSTRAINT_*
         */
        public PermanentResource(int permanentEntity, int takeConstraint, int borrowConstraint) {
            mPermanentEntity = permanentEntity;
            if (ENTITY_CONTROLLER == mPermanentEntity) {
                LogUtil.info(TAG, "mPermanentEntity is ENTITY_CONTROLLER, not need Constraint");
                mTakeConstraint = CONSTRAINT_INVALID;
                mBorrowConstraint = CONSTRAINT_INVALID;
            } else {
                mTakeConstraint = takeConstraint;
                mBorrowConstraint = borrowConstraint;
            }
        }

        /**
         * Copy Constructor.
         * @param that  PermanentResource
         */
        public PermanentResource(PermanentResource that) {
            this.mPermanentEntity = that.mPermanentEntity;
            this.mTakeConstraint = that.mTakeConstraint;
            this.mBorrowConstraint = that.mBorrowConstraint;
        }
    }

    public static class ResourceChange extends Object {
        public ResourceChange() {
            mTransferType = TRANSFER_NONE;
            mTransferPriority = PRIORITY_NICETOHAVE;
            mTakeConstraint = CONSTRAINT_ANYTIME;
            mBorrowOrUnborrowConstraint = CONSTRAINT_ANYTIME;
            mBorrowID = "";
        }
        public ResourceChange(int transferType,
                              int transferPriority,
                              int takeConstraint,
                              int borrowOrUnborrowConstraint,
                              String borrowID) {
            mTransferType = transferType;
            mTransferPriority = transferPriority;
            mTakeConstraint = takeConstraint;
            mBorrowOrUnborrowConstraint = borrowOrUnborrowConstraint;
            mBorrowID = borrowID;
        }

        /**
         * Copy Constructor.
         * @param res ResourceChange
         */
        public ResourceChange(ResourceChange res) {
            mTransferType = res.mTransferType;
            mTransferPriority = res.mTransferPriority;
            mTakeConstraint = res.mTakeConstraint;
            mBorrowOrUnborrowConstraint = res.mBorrowOrUnborrowConstraint;
            mBorrowID = res.mBorrowID;
        }

        public int mTransferType;
        public int mTransferPriority;
        public int mTakeConstraint;
        public int mBorrowOrUnborrowConstraint;
        public String mBorrowID;
    }

}
