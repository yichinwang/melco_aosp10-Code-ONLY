/*
 * @file      SignalQualityInfo.java
 * @brief     This is the class for Signal quality
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This class is get signal quality details.
 */
public class SignalQualityInfo implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<SignalQualityInfo> CREATOR = new Creator<SignalQualityInfo>() {
        @Override
        public SignalQualityInfo createFromParcel(Parcel in) {
            return new SignalQualityInfo(in);
        }

        @Override
        public SignalQualityInfo[] newArray(int size) {
            return new SignalQualityInfo[size];
        }
    };

    /**
     * Member variable to store signal strength.
     */
    private int mSignalStrength;

    /**
     * Member variable to store tuner status.
     */
    private int mTunerStatus;

    /**
     * Member variable to store ensa lock status.
     */
    private int mEnsaLockStatus;

    /**
     * Member variable to store ensb lock status.
     */
    private int mEnsbLockStatus;

    /**
     * Member variable to store berS1.
     */
    private double mBerS1;

    /**
     * Member variable to store berS2.
     */
    private double mBerS2;

    /**
     * Member variable to store berT.
     */
    private double mBerT;

    /**
     * Member variable to store Cn1A.
     */
    private double mCn1A;

    /**
     * Member variable to store Cn1B.
     */
    private double mCn1B;

    /**
     * Member variable to store Cn2A.
     */
    private double mCn2A;

    /**
     * Member variable to store Cn2B.
     */
    private double mCn2B;

    /**
     * Member variable to store Rsw.
     */
    private double mRsw;

    /**
     * Member variable to store Rss.
     */
    private double mRss;

    /**
     * Member variable to store Rst.
     */
    private double mRst;

    /**
     * Member variable to store Tf.
     */
    private int mTf;

    /**
     * Member variable to store Rssi.
     */
    private int mRssi;

    /**
     * Member variable to store receiver state.
     */
    private int mReceiverState;

    /**
     * Member variable to store oberS1A.
     */
    private double mOberS1A;
    /**
     * Member variable to store oberS2A.
     */
    private double mOberS2A;

    /**
     * Member variable to store oberS1B.
     */
    private double mOberS1B;

    /**
     * Member variable to store oberS2B.
     */
    private double mOberS2B;

    /**
     * Member variable to store oberTA.
     */
    private double mOberTA;

    /**
     * Member variable to store oberTB.
     */
    private double mOberTB;

    /**
     * Member variable to store TurboWordErrorRate0A.
     */
    private double mTurboWordErrorRate0A;

    /**
     * Member variable to store TurboWordErrorRate1A.
     */
    private double mTurboWordErrorRate1A;

    /**
     * Member variable to store TurboWordErrorRate2A.
     */
    private double mTurboWordErrorRate2A;

    /**
     * Member variable to store TurboWordErrorRate0B.
     */
    private double mTurboWordErrorRate0B;

    /**
     * Member variable to store TurboWordErrorRate1B.
     */
    private double mTurboWordErrorRate1B;

    /**
     * Member variable to store TurboWordErrorRate2B.
     */
    private double mTurboWordErrorRate2B;

    /**
     * @brief  Empty constructor for SignalQualityInfo
     */
    public SignalQualityInfo() {

    }

    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected SignalQualityInfo(Parcel in) {
        mSignalStrength = in.readInt();
        mTunerStatus = in.readInt();
        mEnsaLockStatus = in.readInt();
        mEnsbLockStatus = in.readInt();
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
        mOberTA = in.readDouble();
        mOberTB = in.readDouble();
        mTurboWordErrorRate0A = in.readDouble();
        mTurboWordErrorRate1A = in.readDouble();
        mTurboWordErrorRate2A = in.readDouble();
        mTurboWordErrorRate0B = in.readDouble();
        mTurboWordErrorRate1B = in.readDouble();
        mTurboWordErrorRate2B = in.readDouble();
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mSignalStrength);
        dest.writeInt(mTunerStatus);
        dest.writeInt(mEnsaLockStatus);
        dest.writeInt(mEnsbLockStatus);
        dest.writeDouble(mBerS1);
        dest.writeDouble(mBerS2);
        dest.writeDouble(mBerT);
        dest.writeDouble(mCn1A);
        dest.writeDouble(mCn1B);
        dest.writeDouble(mCn2A);
        dest.writeDouble(mCn2B);
        dest.writeDouble(mRsw);
        dest.writeDouble(mRss);
        dest.writeDouble(mRst);
        dest.writeInt(mTf);
        dest.writeInt(mRssi);
        dest.writeInt(mReceiverState);
        dest.writeDouble(mOberS1A);
        dest.writeDouble(mOberS2A);
        dest.writeDouble(mOberS1B);
        dest.writeDouble(mOberS2B);
        dest.writeDouble(mOberTA);
        dest.writeDouble(mOberTB);
        dest.writeDouble(mTurboWordErrorRate0A);
        dest.writeDouble(mTurboWordErrorRate1A);
        dest.writeDouble(mTurboWordErrorRate2A);
        dest.writeDouble(mTurboWordErrorRate0B);
        dest.writeDouble(mTurboWordErrorRate1B);
        dest.writeDouble(mTurboWordErrorRate2B);
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int : a bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method to set signal strength.
     * @param signalStrength  : signal strength.
     */
    public void setSignalStrength(int signalStrength) {
        mSignalStrength = signalStrength;
    }

    /**
     * @brief Method to set tuner status.
     * @param tunerStatus  : tuner status.
     */
    public void setTunerStatus(int tunerStatus) {
        mTunerStatus = tunerStatus;
    }

    /**
     * @brief Method to set Ensa lock status.
     * @param ensaLockStatus  : ensa lock status.
     */
    public void setEnsaLockStatus(int ensaLockStatus) {
        mEnsaLockStatus = ensaLockStatus;
    }

    /**
     * @brief Method to set ensb lock status.
     * @param ensbLockStatus  : ensb lock status.
     */
    public void setEnsbLockStatus(int ensbLockStatus) {
        mEnsbLockStatus = ensbLockStatus;
    }

    /**
     * @brief Method to set berS1.
     * @param berS1 : Returns berS1.
     */
    public void setBerS1(double berS1) {
        mBerS1 = berS1;
    }

    /**
     * @brief Method to set berS2.
     * @param berS2  : Returns berS2.
     */
    public void setBerS2(double berS2) {
        mBerS2 = berS2;
    }

    /**
     * @brief Method to set berT.
     * @param berT  : Returns berT.
     */
    public void setBerT(double berT) {
        mBerT = berT;
    }

    /**
     * @brief Method to set Cn1A.
     * @param cn1A  : Returns Cn1A.
     */
    public void setCn1A(double cn1A) {
        mCn1A = cn1A;
    }

    /**
     * @brief Method to set cn1B.
     * @param cn1B : Returns cn1B.
     */
    public void setCn1B(double cn1B) {
        mCn1B = cn1B;
    }

    /**
     * @brief Method to set Cn2A.
     * @param cn2A : Returns Cn2A.
     */
    public void setCn2A(double cn2A) {
        mCn2A = cn2A;
    }

    /**
     * @brief Method to set cn2B.
     * @param cn2B : Returns cn2B.
     */
    public void setCn2B(double cn2B) {
        mCn2B = cn2B;
    }

    /**
     * @brief Method to set Rsw.
     * @param rsw : Returns Rsw.
     */
    public void setRsw(double rsw) {
        mRsw = rsw;
    }

    /**
     * @brief Method to set Rss.
     * @param rss : Returns Rss.
     */
    public void setRss(double rss) {
        mRss = rss;
    }

    /**
     * @brief Method to set Rst.
     * @param rst : Returns Rst.
     */
    public void setRst(double rst) {
        mRst = rst;
    }

    /**
     * @brief Method to set Tf.
     * @param tf : Returns Tf.
     */
    public void setTf(int tf) {
        mTf = tf;
    }

    /**
     * @brief Method to set Rssi.
     * @param rssi : Returns Rssi.
     */
    public void setRssi(int rssi) {
        mRssi = rssi;
    }

    /**
     * @brief Method to get signal strength.
     * @return Signal strength.
     */
    public int getSignalStrength() {
        return mSignalStrength;
    }

    /**
     * @brief Method to get tuner status.
     * @return Tuner status.
     */
    public int getTunerStatus() {
        return mTunerStatus;
    }

    /**
     * @brief Method to get Ensa lock status.
     * @return Ensa lock status.
     */
    public int getEnsaLockStatus() {
        return mEnsaLockStatus;
    }

    /**
     * @brief Method to get Ensb lock status.
     * @return Ensb lock status.
     */
    public int getEnsbLockStatus() {
        return mEnsbLockStatus;
    }

    /**
     * @brief Method to get BerS1.
     * @return BerS1.
     */
    public double getBerS1() {
        return mBerS1;
    }

    /**
     * @brief Method to get BerS2.
     * @return berS2.
     */
    public double getBerS2() {
        return mBerS2;
    }

    /**
     * @brief Method to get berT.
     * @return berT.
     */
    public double getBerT() {
        return mBerT;
    }

    /**
     * @brief Method to get Cn1A.
     * @return Cn1A.
     */
    public double getCn1A() {
        return mCn1A;
    }

    /**
     * @brief Method to get Cn1B.
     * @return Cn1B.
     */
    public double getCn1B() {
        return mCn1B;
    }

    /**
     * @brief Method to get Cn2A.
     * @return Cn2A.
     */
    public double getCn2A() {
        return mCn2A;
    }

    /**
     * @brief Method to get Cn2B.
     * @return Cn2B.
     */
    public double getCn2B() {
        return mCn2B;
    }

    /**
     * @brief Method to get Rsw.
     * @return Rsw.
     */
    public double getRsw() {
        return mRsw;
    }

    /**
     * @brief Method to get Rss.
     * @return Rss.
     */
    public double getRss() {
        return mRss;
    }

    /**
     * @brief Method to get Rst.
     * @return Rst.
     */
    public double getRst() {
        return mRst;
    }

    /**
     * @brief Method to get Tf.
     * @return Tf.
     */
    public int getTf() {
        return mTf;
    }

    /**
     * @brief Method to get Rssi.
     * @return Rssi.
     */
    public int getRssi() {
        return mRssi;
    }

    /**
     * @brief Method to get receiver state.
     * @return : Receiver state.
     */
    public int getReceiverState() {
        return mReceiverState;
    }

    /**
     * @brief Method to set receiver state.
     * @param mReceiverState : Receiver state.
     */
    public void setReceiverState(int mReceiverState) {
        this.mReceiverState = mReceiverState;
    }

    /**
     * @brief Method to get oberS1A.
     * @return Return S1A.
     */
    public double getOberS1A() {
        return mOberS1A;
    }

    /**
     * @brief Method to set oberS1A.
     * @param mOberS1A : oberS1A.
     */
    public void setOberS1A(double mOberS1A) {
        this.mOberS1A = mOberS1A;
    }

    /**
     * @brief Method to get oberS2A.
     * @return Returns oberS2A.
     */
    public double getOberS2A() {
        return mOberS2A;
    }

    /**
     * @brief Method to set oberS2A.
     * @param mOberS2A : oberS2A.
     */
    public void setOberS2A(double mOberS2A) {
        this.mOberS2A = mOberS2A;
    }

    /**
     * @brief Method to get oberS1B.
     * @return Returns oberS1B.
     */
    public double getOberS1B() {
        return mOberS1B;
    }

    /**
     * @brief Method to get oberS1B.
     * @param mOberS1B : oberS1B.
     */
    public void setOberS1B(double mOberS1B) {
        this.mOberS1B = mOberS1B;
    }

    /**
     * @brief Method to get oberS2B.
     * @return Returns oberS2B.
     */
    public double getOberS2B() {
        return mOberS2B;
    }

    /**
     * @brief Method to set oberS2B.
     * @param mOberS2B : oberS2B.
     */
    public void setOberS2B(double mOberS2B) {
        this.mOberS2B = mOberS2B;
    }

    /**
     * @brief Method to get oberTA.
     * @return Returns oberTA.
     */
    public double getOberTA() {
        return mOberTA;
    }

    /**
     * @brief Method to set oberTA.
     * @param mOberTA : oberTA.
     */
    public void setOberTA(double mOberTA) {
        this.mOberTA = mOberTA;
    }

    /**
     * @brief Method to get oberTB.
     * @return Returns oberTB.
     */
    public double getOberTB() {
        return mOberTB;
    }

    /**
     * @brief Method to set oberTB.
     * @param mOberTB : oberTB.
     */
    public void setOberTB(double mOberTB) {
        this.mOberTB = mOberTB;
    }

    /**
     * @brief Method to get turbo word error rate 0A.
     * @return Returns turbo word error rate 0A.
     */
    public double getTurboWordErrorRate0A() {
        return mTurboWordErrorRate0A;
    }

    /**
     * @brief Method to set turbo word error rate 0A.
     * @param mTurboWordErrorRate0A : TurboWordErrorRate0A.
     */
    public void setTurboWordErrorRate0A(double mTurboWordErrorRate0A) {
        this.mTurboWordErrorRate0A = mTurboWordErrorRate0A;
    }

    /**
     * @brief Method to get turbo word error rate 1A.
     * @return Returns Turbo Word Error rate 1A.
     */
    public double getTurboWordErrorRate1A() {
        return mTurboWordErrorRate1A;
    }

    /**
     * @brief Method to set turbo word error rate 1A.
     * @param mTurboWordErrorRate1A : Turbo Word Error Rate 1A.
     */
    public void setTurboWordErrorRate1A(double mTurboWordErrorRate1A) {
        this.mTurboWordErrorRate1A = mTurboWordErrorRate1A;
    }

    /**
     * @brief Method to get turbo word error rate 2A.
     * @return Returns TurboWordErrorRate 2A.
     */
    public double getTurboWordErrorRate2A() {
        return mTurboWordErrorRate2A;
    }

    /**
     * @brief Method to set turbo word error rate 2A.
     * @param mTurboWordErrorRate2A : Turbo Word Error Rate 2A.
     */
    public void setTurboWordErrorRate2A(double mTurboWordErrorRate2A) {
        this.mTurboWordErrorRate2A = mTurboWordErrorRate2A;
    }

    /**
     * @brief Method to get turbo word error rate 0B.
     * @return Returns TurboWordErrorRate 0B.
     */
    public double getTurboWordErrorRate0B() {
        return mTurboWordErrorRate0B;
    }

    /**
     * @brief Method to set turbo word error rate 0B.
     * @param mTurboWordErrorRate0B : TurboWordErrorRate 0B.
     */
    public void setTurboWordErrorRate0B(double mTurboWordErrorRate0B) {
        this.mTurboWordErrorRate0B = mTurboWordErrorRate0B;
    }

    /**
     * @brief Method to get turbo word error rate 1B.
     * @return Returns TrboWordErrorRate 1B.
     */
    public double getTurboWordErrorRate1B() {
        return mTurboWordErrorRate1B;
    }

    /**
     * @brief Method to set turbo word error rate 1B.
     * @param mTurboWordErrorRate1B : TurboErrorRate 1B.
     */
    public void setTurboWordErrorRate1B(double mTurboWordErrorRate1B) {
        this.mTurboWordErrorRate1B = mTurboWordErrorRate1B;
    }

    /**
     * @brief Method to get turbo word error rate 2B.
     * @return Returns TurboWordErrorRate 2B.
     */
    public double getTurboWordErrorRate2B() {
        return mTurboWordErrorRate2B;
    }

    /**
     * @brief Method to set turbo word error rate 2B.
     * @param mTurboWordErrorRate2B : TurboWordErrorRate 2B.
     */
    public void setTurboWordErrorRate2B(double mTurboWordErrorRate2B) {
        this.mTurboWordErrorRate2B = mTurboWordErrorRate2B;
    }
}

