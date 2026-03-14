/*
 * @file      EngModeInfo.java
 * @brief     This is the class for EngModeInfo.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief EngModeInfo class model class for engineering mode.
 */
public class EngModeInfo implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     * field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<EngModeInfo> CREATOR = new Creator<EngModeInfo>() {
        @Override
        public EngModeInfo createFromParcel(Parcel in) {
            return new EngModeInfo(in);
        }

        @Override
        public EngModeInfo[] newArray(int size) {
            return new EngModeInfo[size];
        }
    };

    /**
     * Member variable to store signal strength.
     */
    private int mSignalStrength;

    /**
     * Member to store tuner
     */
    private int mTunerStatus;

    /**
     * Member to store ensA lock status.
     */
    private int mEnsALockStatus;

    /**
     * Member to store emsb lock status.
     */
    private int mEnsBLockStatus;

    /**
     * Member to store berS1
     */
    private double mBerS1;

    /**
     * Member to store berS2.
     */
    private double mBerS2;

    /**
     * Member to store berT.
     */
    private double mBerT;

    /**
     * Member to store Cn1A.
     */
    private double mCn1A;

    /**
     * Member to store Cn1B.
     */
    private double mCn1B;

    /**
     * Member to store Cn2A.
     */
    private double mCn2A;

    /**
     * Member to store Cn2B.
     */
    private double mCn2B;

    /**
     * Member to store rsw.
     */
    private double mRsw;

    /**
     * Member to store rss.
     */
    private double mRss;

    /**
     * Member to store rst.
     */
    private double mRst;

    /**
     * Member to store Tf.
     */
    private int mTf;

    /**
     * Member to store rssi.
     */
    private int mRssi;

    /**
     * Member to store receiver state.
     */
    private int mReceiverState;

    /**
     * Member to store oberS1A.
     */
    private double mOberS1A;

    /**
     * Member to store oberS2A.
     */
    private double mOberS2A;

    /**
     * Member to store oberS1B.
     */
    private double mOberS1B;

    /**
     * Member to store oberS2B.
     */
    private double mOberS2B;

    /**
     * Member to store oberTA.
     */
    private double mOberTa;

    /**
     * Member to store oberTb.
     */
    private double mOberTb;

    /**
     * Member to store turbo word error rate 0A.
     */
    private double mTurboWordErrorRate0A;

    /**
     * Member to store turbo word error rate 0B.
     */
    private double mTurboWordErrorRate0B;

    /**
     * Member to store subscription status.
     */
    private String mSubscriptionStatus;

    /**
     * Member to store reason code.
     */
    private int mReasonCode;

    /**
     * Member to store suspend date.
     */
    private String mSuspendDate;

    /**
     * Member to store module type Id.
     */
    private String mModeTypeId;

    /**
     * Member to store ModHwRev.
     */
    private String mModHwRev;

    /**
     * Member to store ModSwRev.
     */
    private String mModSwRev;

    /**
     * Member to store SxiRev.
     */
    private String mSxiRev;

    /**
     * Member to store bbRev.
     */
    private String mBbRev;

    /**
     * Member to store hdecRev.
     */
    private String mHdecRev;

    /**
     * Member to store rfRev.
     */
    private String mRfRev;

    /**
     * Member to store capabilities.
     */
    private CapabilityInfo mCapability;

    /**
     * Member to store mute status.
     */
    private boolean mMuteStatus;

    /**
     * Member to store instance of HighBandQualityInfo.
     */
    private HighBandQualityInfo mHighBandQualityInfo;

    /**
     * Member to store instance of LowBandQualityInfo.
     */
    private LowBandQualityInfo mLowBandQualityInfo;

    /**
     * Variable to store TurboWordErrorRate1A.
     */
    private double mTurboWordErrorRate1A;

    /**
     * Variable to store TurboWordErrorRate2A.
     */
    private double mTurboWordErrorRate2A;

    /**
     * Variable to store TurboWordErrorRate1B.
     */
    private double mTurboWordErrorRate1B;

    /**
     * Variable to store TurboWordErrorRate2B.
     */
    private double mTurboWordErrorRate2B;

    /**
     * Variable to store bars.
     */
    private int mBars;

    /**
     * Variable to store antenna.
     */
    private int mAntenna;

    /**
     * Variable to store Aim1.
     */
    private int mAim1;

    /**
     * Variable to store Aim2.
     */
    private int mAim2;

    /**
     * Variable to store audio presence.
     */
    private boolean mAudioPresence;

    /**
     * Variable to store ivsm Id.
     */
    private String mIvsmId;

    /**
     * Variable to store module Id.
     */
    private int mModuleId;

    /**
     * Variable to store tuner Id.
     */
    private int mTunerId;

    /**
     * Variable to store module version.
     */
    private int mModuleVersion;

    /**
     * Variable to store Tuner version.
     */
    private int mTunerVersion;

    /**
     * Variable to store CopfwVersionA.
     */
    private int mCopfwVersionA;

    /**
     * Variable to store CopfwVersionB.
     */
    private int mCopfwVersionB;

    /**
     * Variable to store CopfwVersionC.
     */
    private int mCopfwVersionC;

    /**
     * Variable to store CapfwVersion.
     */
    private int mCapfwVersion;

    /**
     * Variable to store Sxi8VersionA.
     */
    private int mSxi8VersionA;

    /**
     * Variable to store Sxi8VersionB.
     */
    private int mSxi8VersionB;

    /**
     * Variable to store Capabilities.
     */
    private int mCapabilities;

    /**
     * Variable to store ProductionData.
     */
    private String mProductionData;

    /**
     * Variable to store TunerFWVersionA.
     */
    private int mTunerFWVersionA;

    /**
     * Variable to store TunerFWVersionB.
     */
    private int mTunerFWVersionB;

    /**
     * Variable to store TunerFWVersionC.
     */
    private int mTunerFWVersionC;

    /**
     * @brief Empty constructor for EngModeInfo
     */
    public EngModeInfo() {

    }

    /**
     * @param in: parcel object
     * @brief Constructor for parcel class
     */
    protected EngModeInfo(Parcel in) {
        mSignalStrength = in.readInt();
        mTunerStatus = in.readInt();
        mEnsALockStatus = in.readInt();
        mEnsBLockStatus = in.readInt();
        mBerS1 = in.readDouble();
        mBerS2 = in.readDouble();
        mBerT = in.readDouble();
        mCn1A = in.readDouble();
        mCn1B = in.readDouble();
        mCn2A = in.readDouble();
        mCn2B = in.readDouble();
        mRsw = in.readDouble();
        mRss = in.readDouble();
        mRst = in.readDouble();
        mTf = in.readInt();
        mRssi = in.readInt();
        mReceiverState = in.readInt();
        mOberS1A = in.readDouble();
        mOberS2A = in.readDouble();
        mOberS1B = in.readDouble();
        mOberS2B = in.readDouble();
        mOberTa = in.readDouble();
        mOberTb = in.readDouble();
        mTurboWordErrorRate0A = in.readDouble();
        mTurboWordErrorRate0B = in.readDouble();
        mSubscriptionStatus = in.readString();
        mReasonCode = in.readInt();
        mSuspendDate = in.readString();
        mModeTypeId = in.readString();
        mModHwRev = in.readString();
        mModSwRev = in.readString();
        mSxiRev = in.readString();
        mBbRev = in.readString();
        mHdecRev = in.readString();
        mRfRev = in.readString();
        mCapability = in.readParcelable(CapabilityInfo.class.getClassLoader());
        mHighBandQualityInfo = in.readParcelable(HighBandQualityInfo.class.getClassLoader());
        mLowBandQualityInfo = in.readParcelable(LowBandQualityInfo.class.getClassLoader());
        mMuteStatus = in.readInt() == 1;
        mTurboWordErrorRate1A = in.readDouble();
        mTurboWordErrorRate2A = in.readDouble();
        mTurboWordErrorRate1B = in.readDouble();
        mTurboWordErrorRate2B = in.readDouble();
        mBars = in.readInt();
        mAntenna = in.readInt();
        mAim1 = in.readInt();
        mAim2 = in.readInt();
        mAudioPresence = in.readByte() != 0;
        mIvsmId = in.readString();
        mModuleId = in.readInt();
        mTunerId = in.readInt();
        mModuleVersion = in.readInt();
        mTunerVersion = in.readInt();
        mCopfwVersionA = in.readInt();
        mCopfwVersionB = in.readInt();
        mCopfwVersionC = in.readInt();
        mCapfwVersion = in.readInt();
        mSxi8VersionA = in.readInt();
        mSxi8VersionB = in.readInt();
        mCapabilities = in.readInt();
        mProductionData = in.readString();
        mTunerFWVersionA = in.readInt();
        mTunerFWVersionB = in.readInt();
        mTunerFWVersionC = in.readInt();
    }

    /**
     * @return int : a bitmask indicating the set of special object types marshaled
     * by this Parcelable object instance.
     * @brief Describe the kinds of special objects contained in this Parcelable
     * instance's marshaled representation. For example, if the object will
     * include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     * the return value of this method must include the
     * @link #CONTENTS_FILE_DESCRIPTOR} bit.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @param parcel : The Parcel in which the object should be written.
     * @param flags  : Additional flags about how the object should be written.
     *               May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     * @brief Flatten this object in to a Parcel.
     */
    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeInt(mSignalStrength);
        parcel.writeInt(mTunerStatus);
        parcel.writeInt(mEnsALockStatus);
        parcel.writeInt(mEnsBLockStatus);
        parcel.writeDouble(mBerS1);
        parcel.writeDouble(mBerS2);
        parcel.writeDouble(mBerT);
        parcel.writeDouble(mCn1A);
        parcel.writeDouble(mCn1B);
        parcel.writeDouble(mCn2A);
        parcel.writeDouble(mCn2B);
        parcel.writeDouble(mRsw);
        parcel.writeDouble(mRss);
        parcel.writeDouble(mRst);
        parcel.writeInt(mTf);
        parcel.writeInt(mRssi);
        parcel.writeInt(mReceiverState);
        parcel.writeDouble(mOberS1A);
        parcel.writeDouble(mOberS2A);
        parcel.writeDouble(mOberS1B);
        parcel.writeDouble(mOberS2B);
        parcel.writeDouble(mOberTa);
        parcel.writeDouble(mOberTb);
        parcel.writeDouble(mTurboWordErrorRate0A);
        parcel.writeDouble(mTurboWordErrorRate0B);
        parcel.writeString(mSubscriptionStatus);
        parcel.writeInt(mReasonCode);
        parcel.writeString(mSuspendDate);
        parcel.writeString(mModeTypeId);
        parcel.writeString(mModHwRev);
        parcel.writeString(mModSwRev);
        parcel.writeString(mSxiRev);
        parcel.writeString(mBbRev);
        parcel.writeString(mHdecRev);
        parcel.writeString(mRfRev);
        parcel.writeParcelable(mCapability, flags);
        parcel.writeParcelable(mHighBandQualityInfo, flags);
        parcel.writeParcelable(mLowBandQualityInfo, flags);
        parcel.writeInt(mMuteStatus ? 1 : 0);
        parcel.writeDouble(mTurboWordErrorRate1A);
        parcel.writeDouble(mTurboWordErrorRate2A);
        parcel.writeDouble(mTurboWordErrorRate1B);
        parcel.writeDouble(mTurboWordErrorRate2B);
        parcel.writeInt(mBars);
        parcel.writeInt(mAntenna);
        parcel.writeInt(mAim1);
        parcel.writeInt(mAim2);
        parcel.writeByte((byte) (mAudioPresence ? 1 : 0));
        parcel.writeString(mIvsmId);
        parcel.writeInt(mModuleId);
        parcel.writeInt(mTunerId);
        parcel.writeInt(mModuleVersion);
        parcel.writeInt(mTunerVersion);
        parcel.writeInt(mCopfwVersionA);
        parcel.writeInt(mCopfwVersionB);
        parcel.writeInt(mCopfwVersionC);
        parcel.writeInt(mCapfwVersion);
        parcel.writeInt(mSxi8VersionA);
        parcel.writeInt(mSxi8VersionB);
        parcel.writeInt(mCapabilities);
        parcel.writeString(mProductionData);
        parcel.writeInt(mTunerFWVersionA);
        parcel.writeInt(mTunerFWVersionB);
        parcel.writeInt(mTunerFWVersionC);
    }

    /**
     * @brief Method to get signal strength.
     * @return int : Returns signal strength.
     */
    public int getSignalStrength() {
        return mSignalStrength;
    }

    /**
     * @brief Method to set signal strength.
     * @param signalStrength : Value for signal strength.
     */
    public void setSignalStrength(int signalStrength) {
        mSignalStrength = signalStrength;
    }

    /**
     * @brief Method to get tuner status.
     * @return int : Returns tuner status.
     */
    public int getTunerStatus() {
        return mTunerStatus;
    }

    /**
     * @brief Method to set tuner status.
     * @param tunerStatus : Value for tuner status.
     */
    public void setTunerStatus(int tunerStatus) {
        mTunerStatus = tunerStatus;
    }

    /**
     * @brief Method to get ensa lock status.
     * @return int : Ensa lock status.
     */
    public int getEnsaLockStatus() {
        return mEnsALockStatus;
    }

    /**
     * @brief Method to set ensa lock status.
     * @param ensALockStatus : Value for EnsALock status.
     */
    public void setEnsaLockStatus(int ensALockStatus) {
        mEnsALockStatus = ensALockStatus;
    }

    /**
     * @brief Method to get ensb lock status.
     * @return int : Return ensb lock status.
     */
    public int getEnsbLockStatus() {
        return mEnsBLockStatus;
    }

    /**
     * @brief Method to set ensb lock status.
     * @param ensBLockStatus : Value for EnsBLock status.
     */
    public void setEnsbLockStatus(int ensBLockStatus) {
        mEnsBLockStatus = ensBLockStatus;
    }

    /**
     * @brief Method to get berS1.
     * @return double : Returns berS1.
     */
    public double getBerS1() {
        return mBerS1;
    }

    /**
     * @brief Method to set berS1.
     * @param berS1 : Value for berS1.
     */
    public void setBerS1(double berS1) {
        mBerS1 = berS1;
    }

    /**
     * @brief Method to get berS2.
     * @return double : Returns berS2.
     */
    public double getBerS2() {
        return mBerS2;
    }

    /**
     * @brief Method to set berS2.
     * @param berS2 : Value for berS2.
     */
    public void setBerS2(double berS2) {
        mBerS2 = berS2;
    }

    /**
     * @brief Method to get berT.
     * @return double : Returns berT.
     */
    public double getBerT() {
        return mBerT;
    }

    /**
     * @brief Method to set berT.
     * @param berT : Value for berT.
     */
    public void setBerT(double berT) {
        mBerT = berT;
    }

    /**
     * @brief Method to get Cn1a.
     * @return double : Cn1a.
     */
    public double getCn1a() {
        return mCn1A;
    }

    /**
     * @brief Method to set Cn1a.
     * @param cn1A : Value for C/N S1A.
     */
    public void setCn1a(double cn1A) {
        mCn1A = cn1A;
    }

    /**
     * @brief Method to get Cn1b.
     * @return double : Returns Cn1b.
     */
    public double getCn1b() {
        return mCn1B;
    }

    /**
     * @brief Method to set Cn1b.
     * @param cn1B : Value for C/N S1B.
     */
    public void setCn1b(double cn1B) {
        mCn1B = cn1B;
    }

    /**
     * @brief Method to get Cn2a.
     * @return double : Returns Cn2a.
     */
    public double getCn2a() {
        return mCn2A;
    }

    /**
     * @brief Method to set Cn2a.
     * @param cn2A : Value for C/N S2A.
     */
    public void setCn2a(double cn2A) {
        mCn2A = cn2A;
    }

    /**
     * @brief Method to get Cn2b.
     * @return double : Returns Cn2b.
     */
    public double getCn2b() {
        return mCn2B;
    }

    /**
     * @brief Method to set Cn2b.
     * @param cn2B : Value for C/N S2B.
     */
    public void setCn2b(double cn2B) {
        mCn2B = cn2B;
    }

    /**
     * @brief Method to get Rsw.
     * @return double : Returns Rsw.
     */
    public double getRsw() {
        return mRsw;
    }

    /**
     * @brief Method to set Rsw.
     * @param rsw : Value for RSErrs Word.
     */
    public void setRsw(double rsw) {
        mRsw = rsw;
    }

    /**
     * @brief Method to get Rss.
     * @return double : Returns Rss.
     */
    public double getRss() {
        return mRss;
    }

    /**
     * @brief Method to set Rss.
     * @param rss : Value for RSErrs Sat Symb.
     */
    public void setRss(double rss) {
        mRss = rss;
    }

    /**
     * @brief Method to get Rst.
     * @return double : Returns rst.
     */
    public double getRst() {
        return mRst;
    }

    /**
     * @brief Method to set Rst.
     * @param rst : Value for RSErrs Terr Symb.
     */
    public void setRst(double rst) {
        mRst = rst;
    }

    /**
     * @brief Method to get Tf.
     * @return int : Returns tf.
     */
    public int getTf() {
        return mTf;
    }

    /**
     * @brief Method to set Tf.
     * @param tf : Value for Tuner Carrier Frequency Offset.
     */
    public void setTf(int tf) {
        mTf = tf;
    }

    /**
     * @brief Method to get Received Signal Strength Indication.
     * @return int : Returns Rssi.
     */
    public int getRssi() {
        return mRssi;
    }

    /**
     * @brief Method to set Received Signal Strength Indication.
     * @param rssi : Value for Received Signal Strength Indication.
     */
    public void setRssi(int rssi) {
        mRssi = rssi;
    }

    /**
     * @brief Method to get receiver state.
     * @return int : Returns receiver state.
     */
    public int getReceiverState() {
        return mReceiverState;
    }

    /**
     * @brief Method to set receiver state.
     * @param receiverState : Value for Receiver state.
     */
    public void setReceiverState(int receiverState) {
        mReceiverState = receiverState;
    }

    /**
     * @brief Method to get OberS1a.
     * @return double : Returns OberS1a.
     */
    public double getOberS1A() {
        return mOberS1A;
    }

    /**
     * @brief Method to set OberS1a.
     * @param oberS1A : Value for OberS1A.
     */
    public void setOberS1A(double oberS1A) {
        mOberS1A = oberS1A;
    }

    /**
     * @brief Method to get OberS2a.
     * @return double : Returns OberS2a.
     */
    public double getOberS2A() {
        return mOberS2A;
    }

    /**
     * @brief Method to set OberS2a.
     * @param oberS2A : Value for OberS2A.
     */
    public void setOberS2A(double oberS2A) {
        mOberS2A = oberS2A;
    }

    /**
     * @brief Method to get OberS1b.
     * @return double : Returns OberS1b.
     */
    public double getOberS1B() {
        return mOberS1B;
    }

    /**
     * @brief Method to set OberS1b.
     * @param oberS1B : Value for OberS1B.
     */
    public void setOberS1B(double oberS1B) {
        mOberS1B = oberS1B;
    }

    /**
     * @brief Method to get OberS2b.
     * @return double : Returns OberS2b.
     */
    public double getOberS2B() {
        return mOberS2B;
    }

    /**
     * @brief Method to set OberS2b.
     * @param oberS2B : Value for OberS2B.
     */
    public void setOberS2B(double oberS2B) {
        mOberS2B = oberS2B;
    }

    /**
     * @brief Method to get OberTa.
     * @return double : Returns OberTa.
     */
    public double getOberTA() {
        return mOberTa;
    }

    /**
     * @brief Method to set OberTa.
     * @param oberTa
     */
    public void setOberTA(double oberTa) {
        mOberTa = oberTa;
    }

    /**
     * @brief Method to get OberTb.
     * @return double : Returns OberTb.
     */
    public double getOberTB() {
        return mOberTb;
    }

    /**
     * @brief Method to set OberTb.
     * @param oberTb
     */
    public void setOberTB(double oberTb) {
        mOberTb = oberTb;
    }

    /**
     * @brief Method to get TurboWordErrorRate0A.
     * @return double : Returns TurboWordErrorRate0A.
     */
    public double getTurboWordErrorRate0A() {
        return mTurboWordErrorRate0A;
    }

    /**
     * @brief Method to set TurboWordErrorRate0A.
     * @param turboWordErrorRate0A
     */
    public void setTurboWordErrorRate0A(double turboWordErrorRate0A) {
        mTurboWordErrorRate0A = turboWordErrorRate0A;
    }

    /**
     * @brief Method to get TurboWordErrorRate0B.
     * @return double : Returns TurboWordErrorRate0B.
     */
    public double getTurboWordErrorRate0B() {
        return mTurboWordErrorRate0B;
    }

    /**
     * @brief Method to set TurboWordErrorRate0B.
     * @param turboWordErrorRate0B
     */
    public void setTurboWordErrorRate0B(double turboWordErrorRate0B) {
        mTurboWordErrorRate0B = turboWordErrorRate0B;
    }

    /**
     * @brief Method to get Subscription status.
     * @return String : Returns subscription status.
     */
    public String getSubscriptionStatus() {
        return mSubscriptionStatus;
    }

    /**
     * @brief Method to set Subscription status.
     * @param subscriptionStatus
     */
    public void setSubscriptionStatus(String subscriptionStatus) {
        mSubscriptionStatus = Utils.getString(subscriptionStatus);
    }

    /**
     * @brief Method to get Reason code.
     * @return int : Returns Reason code.
     */
    public int getReasonCode() {
        return mReasonCode;
    }

    /**
     * @brief Method to set Reason code.
     * @param reasonCode
     */
    public void setReasonCode(int reasonCode) {
        mReasonCode = reasonCode;
    }

    /**
     * @brief Method to get Suspend date.
     * @return String : Returns Suspend date.
     */
    public String getSuspendDate() {
        return mSuspendDate;
    }

    /**
     * @brief Method to set Suspend date.
     * @param suspendDate : String value for date.
     */
    public void setSuspendDate(String suspendDate) {
        mSuspendDate = suspendDate;
    }

    /**
     * @brief Method to get ModuleTypeIDA/B/C.
     * @return String : Returns mode type id.
     */
    public String getModTypeId() {
        return mModeTypeId;
    }

    /**
     * @brief Method to set ModuleTypeIDA/B/C.
     * @param modeTypeId : String for Mode type id.
     */
    public void setModeTypeId(String modeTypeId) {
        mModeTypeId = Utils.getString(modeTypeId);
    }

    /**
     * @brief Method to get ModuleHWRevA/B/C.
     * @return String : Returns modhwrev.
     */
    public String getModHwRev() {
        return mModHwRev;
    }

    /**
     * @brief Method to set ModuleHWRevA/B/C.
     * @param modHwRev : String for ModuleHWRevA/B/C.
     */
    public void setModHwRev(String modHwRev) {
        mModHwRev = Utils.getString(modHwRev);
    }

    /**
     * @brief Method to get ModSWRevMajor/Minor/Inc.
     * @return String : Returns ModSwRev.
     */
    public String getModSwRev() {
        return mModSwRev;
    }

    /**
     * @brief Method to set ModSWRevMajor/Minor/Inc.
     * @param modSwRev : String for ModSWRevMajor/Minor/Inc.
     */
    public void setModSwRev(String modSwRev) {
        mModSwRev = Utils.getString(modSwRev);
    }

    /**
     * @brief Method to get SXIRevMajor/Minor/Inc.
     * @return String : Returns SxiRev.
     */
    public String getSxiRev() {
        return mSxiRev;
    }

    /**
     * @brief Method to set SXIRevMajor/Minor/Inc.
     * @param sxiRev : String for SXIRevMajor/Minor/Inc.
     */
    public void setSxiRev(String sxiRev) {
        mSxiRev = Utils.getString(sxiRev);
    }

    /**
     * @brief Method to get BBRevMajor/Minor/Inc.
     * @return String : Returns bbRev.
     */
    public String getBbRev() {
        return mBbRev;
    }

    /**
     * @brief Method to set BBRevMajor/Minor/Inc.
     * @param bbRev : String for BBRevMajor/Minor/Inc.
     */
    public void setBbRev(String bbRev) {
        mBbRev = Utils.getString(bbRev);
    }

    /**
     * @brief Method to get HDecRevMajor/Minor/Inc.
     * @return String : Returns HdecRev.
     */
    public String getHdecRev() {
        return mHdecRev;
    }

    /**
     * @brief Method to set HDecRevMajor/Minor/Inc.
     * @param hdecRev : String for HDecRevMajor/Minor/Inc.
     */
    public void setHdecRev(String hdecRev) {
        mHdecRev = Utils.getString(hdecRev);
    }

    /**
     * @brief Method to get RFRevMajor/Minor/In.
     * @return String : Returns rfRev.
     */
    public String getRfRev() {
        return mRfRev;
    }

    /**
     * @brief Method to set RFRevMajor/Minor/In.
     * @param rfRev : String for RFRevMajor/Minor/Inc.
     */
    public void setRfRev(String rfRev) {
        mRfRev = Utils.getString(rfRev);
    }

    /**
     * @brief Method to get radio capabilities.
     * @return CapabilityInfo : Return capabilities.
     */
    public CapabilityInfo getCapability() {
        return mCapability;
    }

    /**
     * @brief Method to set radio capabilities.
     * @param capability : Instance of CapabilityInfo.
     */
    public void setCapability(CapabilityInfo capability) {
        mCapability = capability;
    }

    /**
     * @brief Method to get mute status.
     * @return boolean : Return mute status.
     */
    public boolean getMuteStatus() {
        return mMuteStatus;
    }

    /**
     * @brief Method to set mute Status.
     * @param muteStatus : Boolean value.
     */
    public void setMuteStatus(boolean muteStatus) {
        mMuteStatus = muteStatus;
    }

    /**
     * @brief Method to set highband quality info
     * @param highBandQualityInfo : Instance of HighBandQualityInfo.
     */
    public void setHighBandQuality(HighBandQualityInfo highBandQualityInfo) {
        mHighBandQualityInfo = highBandQualityInfo;
    }

    /**
     * @brief  Method to get high band quality info.
     * @return HighBandQualityInfo : Returns object of HighBandQualityInfo.
     */
    public HighBandQualityInfo getHighBandQuality() {
        return mHighBandQualityInfo;
    }

    /**
     * @brief Method to set lowband quality info
     * @param lowBandQualityInfo : Instance of LowBandQualityInfo.
     */
    public void setLowBandQuality(LowBandQualityInfo lowBandQualityInfo) {
        mLowBandQualityInfo = lowBandQualityInfo;
    }

    /**
     * @brief  Method to get low band quality info.
     * @return HighBandQualityInfo : Returns object of LowBandQualityInfo.
     */
    public LowBandQualityInfo getLowBandQuality() {
        return mLowBandQualityInfo;
    }


    /**
     * @brief  Method to get TurboWordErrorRate1A.
     * @return double : Return TurboWordErrorRate1A.
     */
    public double getTurboWordErrorRate1A() {
        return mTurboWordErrorRate1A;
    }

    /**
     * @brief Method to set turboWordErrorRate1A.
     * @param turboWordErrorRate1A : Double value.
     */
    public void setTurboWordErrorRate1A(double turboWordErrorRate1A) {
        mTurboWordErrorRate1A = turboWordErrorRate1A;
    }

    /**
     * @brief  Method to get TurboWordErrorRate2A.
     * @return double : Return TurboWordErrorRate2A.
     */
    public double getTurboWordErrorRate2A() {
        return mTurboWordErrorRate2A;
    }

    /**
     * @brief Method to set turboWordErrorRate2A.
     * @param turboWordErrorRate2A : Double value.
     */
    public void setTurboWordErrorRate2A(double turboWordErrorRate2A) {
        mTurboWordErrorRate2A = turboWordErrorRate2A;
    }

    /**
     * @brief  Method to get TurboWordErrorRate1B.
     * @return double : Return TurboWordErrorRate1B.
     */
    public double getTurboWordErrorRate1B() {
        return mTurboWordErrorRate1B;
    }

    /**
     * @brief Method to set turboWordErrorRate1B.
     * @param turboWordErrorRate1B : Double value.
     */
    public void setTurboWordErrorRate1B(double turboWordErrorRate1B) {
        mTurboWordErrorRate1B = turboWordErrorRate1B;
    }

    /**
     * @brief  Method to get TurboWordErrorRate2B.
     * @return double : Return TurboWordErrorRate2B.
     */
    public double getTurboWordErrorRate2B() {
        return mTurboWordErrorRate2B;
    }

    /**
     * @brief Method to set turboWordErrorRate2B.
     * @param turboWordErrorRate2B : Double value.
     */
    public void setTurboWordErrorRate2B(double turboWordErrorRate2B) {
        mTurboWordErrorRate2B = turboWordErrorRate2B;
    }

    /**
     * @brief  Method to get bars.
     * @return int : Return bars.
     */
    public int getBars() {
        return mBars;
    }

    /**
     * @brief Method to set bars.
     * @param bars : Double value.
     */
    public void setBars(int bars) {
        mBars = bars;
    }

    /**
     * @brief  Method to get antenna.
     * @return int : Return antenna.
     */
    public int getAntenna() {
        return mAntenna;
    }

    /**
     * @brief Method to set antenna.
     * @param antenna : Double value.
     */
    public void setAntenna(int antenna) {
        mAntenna = antenna;
    }

    /**
     * @brief  Method to get aim1.
     * @return int : Return aim1.
     */
    public int getAim1() {
        return mAim1;
    }

    /**
     * @brief Method to set aim1.
     * @param aim1 : Double value.
     */
    public void setAim1(int aim1) {
        mAim1 = aim1;
    }

    /**
     * @brief  Method to get aim2.
     * @return int : Return aim2.
     */
    public int getAim2() {
        return mAim2;
    }

    /**
     * @brief Method to set aim2.
     * @param aim2 : Double value.
     */
    public void setAim2(int aim2) {
        mAim2 = aim2;
    }

    /**
     * @brief  Method to get audio presence.
     * @return int : Return audio presence.
     */
    public boolean getAudioPresence() {
        return mAudioPresence;
    }

    /**
     * @brief Method to set audio presence.
     * @param audioPresence : Double value.
     */
    public void setAudioPresence(boolean audioPresence) {
        mAudioPresence = audioPresence;
    }

    /**
     * @brief Method to get ivsm Id.
     * @return String : Return ivsm id.
     */
    public String getIvsmId() {
        return mIvsmId;
    }

    /**
     * @brief Method to set ivsm id.
     * @param ivsmId : ivsm id.
     */
    public void setIvsmId(String ivsmId) {
        mIvsmId = ivsmId;
    }

    /**
     * @brief Method to get Module Id.
     * @return int : Return Module Id.
     */
    public int getModuleId() {
        return mModuleId;
    }

    /**
     * @brief Method to set Module Id.
     * @param moduleId : Module Id.
     */
    public void setModuleId(int moduleId) {
        mModuleId = moduleId;
    }

    /**
     * @brief Method to get Tuner Id.
     * @return int : Return Tuner Id.
     */
    public int getTunerId() {
        return mTunerId;
    }

    /**
     * @brief Method to set Tuner Id.
     * @param tunerId : Tuner Id.
     */
    public void setTunerId(int tunerId) {
        mTunerId = tunerId;
    }

    /**
     * @brief Method to get ModuleVersion.
     * @return int : Return ModuleVersion.
     */
    public int getModuleVersion() {
        return mModuleVersion;
    }

    /**
     * @brief Method to set ModuleVersion.
     * @param moduleVersion : ModuleVersion.
     */
    public void setModuleVersion(int moduleVersion) {
        mModuleVersion = moduleVersion;
    }

    /**
     * @brief Method to get TunerVersion.
     * @return int : Return TunerVersion.
     */
    public int getTunerVersion() {
        return mTunerVersion;
    }

    /**
     * @brief Method to set TunerVersion.
     * @param tunerVersion : TunerVersion.
     */
    public void setTunerVersion(int tunerVersion) {
        mTunerVersion = tunerVersion;
    }

    /**
     * @brief Method to get CopfwVersionA.
     * @return int : Return CopfwVersionA.
     */
    public int getCopfwVersionA() {
        return mCopfwVersionA;
    }

    /**
     * @brief Method to set CopfwVersionA.
     * @param copfwVersionA : CopfwVersionA.
     */
    public void setCopfwVersionA(int copfwVersionA) {
        mCopfwVersionA = copfwVersionA;
    }

    /**
     * @brief Method to get CopfwVersionB.
     * @return int : Return CopfwVersionB.
     */
    public int getCopfwVersionB() {
        return mCopfwVersionB;
    }

    /**
     * @brief Method to set CopfwVersionB.
     * @param copfwVersionB : CopfwVersionB.
     */
    public void setCopfwVersionB(int copfwVersionB) {
        mCopfwVersionB = copfwVersionB;
    }

    /**
     * @brief Method to get CopfwVersionC.
     * @return int : Return CopfwVersionC.
     */
    public int getCopfwVersionC() {
        return mCopfwVersionC;
    }

    /**
     * @brief Method to set CopfwVersionC.
     * @param copfwVersionC : CopfwVersionC.
     */
    public void setCopfwVersionC(int copfwVersionC) {
        mCopfwVersionC = copfwVersionC;
    }

    /**
     * @brief Method to get CapfwVersion.
     * @return int : Return CapfwVersion.
     */
    public int getCapfwVersion() {
        return mCapfwVersion;
    }

    /**
     * @brief Method to set CapfwVersion.
     * @param capfwVersion : CapfwVersion.
     */
    public void setCapfwVersion(int capfwVersion) {
        mCapfwVersion = capfwVersion;
    }

    /**
     * @brief Method to get Sxi8VersionA.
     * @return int : Return Sxi8VersionA.
     */
    public int getSxi8VersionA() {
        return mSxi8VersionA;
    }

    /**
     * @brief Method to set Sxi8VersionA.
     * @param sxi8VersionA : Sxi8VersionA.
     */
    public void setSxi8VersionA(int sxi8VersionA) {
        mSxi8VersionA = sxi8VersionA;
    }

    /**
     * @brief Method to get Sxi8VersionB.
     * @return int : Return Sxi8VersionB.
     */
    public int getSxi8VersionB() {
        return mSxi8VersionB;
    }

    /**
     * @brief Method to set Sxi8VersionB.
     * @param sxi8VersionB : Sxi8VersionB.
     */
    public void setSxi8VersionB(int sxi8VersionB) {
        mSxi8VersionB = sxi8VersionB;
    }

    /**
     * @brief Method to get Capabilities.
     * @return int : Return Capabilities.
     */
    public int getCapabilities() {
        return mCapabilities;
    }

    /**
     * @brief Method to set Capabilities.
     * @param capabilities : Capabilities.
     */
    public void setCapabilities(int capabilities) {
        mCapabilities = capabilities;
    }

    /**
     * @brief Method to get ProductionData.
     * @return String : Return ProductionData.
     */
    public String getProductionData() {
        return mProductionData;
    }

    /**
     * @brief Method to set ProductionData.
     * @param productionData : ProductionData.
     */
    public void setProductionData(String productionData) {
        mProductionData = productionData;
    }

    /**
     * @brief Method to get TunerFWVersionA.
     * @return int : Return TunerFWVersionA.
     */
    public int getTunerFWVersionA() {
        return mTunerFWVersionA;
    }

    /**
     * @brief Method to set TunerFWVersionA.
     * @param tunerFWVersionA : TunerFWVersionA.
     */
    public void setTunerFWVersionA(int tunerFWVersionA) {
        mTunerFWVersionA = tunerFWVersionA;
    }

    /**
     * @brief Method to get TunerFWVersionB.
     * @return int : Return TunerFWVersionB.
     */
    public int getTunerFWVersionB() {
        return mTunerFWVersionB;
    }

    /**
     * @brief Method to set TunerFWVersionB.
     * @param tunerFWVersionB : TunerFWVersionB.
     */
    public void setTunerFWVersionB(int tunerFWVersionB) {
        mTunerFWVersionB = tunerFWVersionB;
    }

    /**
     * @brief Method to get TunerFWVersionC.
     * @return int : Return TunerFWVersionC.
     */
    public int getTunerFWVersionC() {
        return mTunerFWVersionC;
    }

    /**
     * @brief Method to set TunerFWVersionC.
     * @param tunerFWVersionC : TunerFWVersionC.
     */
    public void setTunerFWVersionC(int tunerFWVersionC) {
        mTunerFWVersionC = tunerFWVersionC;
    }
}
