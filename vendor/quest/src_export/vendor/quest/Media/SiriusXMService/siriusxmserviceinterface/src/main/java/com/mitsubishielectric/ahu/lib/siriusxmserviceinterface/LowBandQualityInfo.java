/*
 * @file      LowBandQualityInfo.java
 * @brief     This is the class for Lowband quality information.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief LowBandQualityInfo class model class for Diag/engineering mode.
 */
public class LowBandQualityInfo implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     * field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<LowBandQualityInfo> CREATOR = new Creator<LowBandQualityInfo>() {
        @Override
        public LowBandQualityInfo createFromParcel(Parcel in) {
            return new LowBandQualityInfo(in);
        }

        @Override
        public LowBandQualityInfo[] newArray(int size) {
            return new LowBandQualityInfo[size];
        }
    };

    /**
     * Variable to store tuner status.
     */
    private BandQualityTunerStatus mTunerStatus;

    /**
     * Variable to store lock status.
     */
    private LockStatus mLockStatus;

    /**
     * Variable to store overlay lock status for lowband.
     */
    private OverlayLockStatusLB mOLockStatus;

    /**
     * Variable to store signal strength.
     */
    private String mSignalStrength;

    /**
     * Variable to store aim1.
     */
    private int mAim1;

    /**
     * Variable to store RfagBackOff.
     */
    private int mRfagBackOff;

    /**
     * Variable to store IfagBackOff.
     */
    private int mIfagBackOff;

    /**
     * Variable to store berSat1.
     */
    private int mBerSat1;

    /**
     * Variable to store berSat2.
     */
    private int mBerSat2;

    /**
     * Variable to store berTerr.
     */
    private int mBerTerr;

    /**
     * Variable to store cnSat1.
     */
    private int mCnSat1;

    /**
     * Variable to store cnSat2.
     */
    private int mCnSat2;

    /**
     * Variable to store cnTerr.
     */
    private int mCnTerr;

    /**
     * Variable to store oberPipe.
     */
    private int mOberPipe;

    /**
     * Variable to store rsWordErrorRate.
     */
    private int mRsWordErrorRate;

    /**
     * Variable to store rsCorrWordRate.
     */
    private int mRsCorrWordRate;

    /**
     * Variable to store TurboWordErrorRatePipe0.
     */
    private int mTurboWordErrorRatePipe0;

    /**
     * Variable to store TurboWordErrorRatePipe1.
     */
    private int mTurboWordErrorRatePipe1;

    /**
     * Variable to store TurboWordErrorRatePipe2.
     */
    private int mTurboWordErrorRatePipe2;

    /**
     * Variable to store TurboWordErrorRatePipe3.
     */
    private int mTurboWordErrorRatePipe3;

    /**
     * Variable to store RefFrequencyOffset.
     */
    private int mRefFreqencyOffset;
    
    /**
     * Variable to store Rssi.
     */
    private int mRssi;

    /**
     * Variable to store DemodFreqSat1.
     */
    private int mDemodFreqSat1;

    /**
     * Variable to store DemodFreqSat2.
     */
    private int mDemodFreqSat2;

    /**
     * Variable to store DemodFreqTerr.
     */
    private int mDemodFreqTerr;

    /**
     * @brief Empty constructor for LowBandQualityInfo
     */
    public LowBandQualityInfo() {}

    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected LowBandQualityInfo(Parcel in) {
        mTunerStatus = in.readParcelable(BandQualityTunerStatus.class.getClassLoader());
        mLockStatus = in.readParcelable(LockStatus.class.getClassLoader());
        mOLockStatus = in.readParcelable(OverlayLockStatusLB.class.getClassLoader());
        mSignalStrength = in.readString();
        mAim1 = in.readInt();
        mRfagBackOff = in.readInt();
        mIfagBackOff = in.readInt();
        mBerSat1 = in.readInt();
        mBerSat2 = in.readInt();
        mBerTerr = in.readInt();
        mCnSat1 = in.readInt();
        mCnSat2 = in.readInt();
        mCnTerr = in.readInt();
        mOberPipe = in.readInt();
        mRsWordErrorRate = in.readInt();
        mRsCorrWordRate = in.readInt();
        mTurboWordErrorRatePipe0 = in.readInt();
        mTurboWordErrorRatePipe1 = in.readInt();
        mTurboWordErrorRatePipe2 = in.readInt();
        mTurboWordErrorRatePipe3 = in.readInt();
        mRefFreqencyOffset = in.readInt();
        mRssi = in.readInt();
        mDemodFreqSat1 = in.readInt();
        mDemodFreqSat2 = in.readInt();
        mDemodFreqTerr = in.readInt();
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     * @return int : a bitmask indicating the set of special object types marshaled
     * by this Parcelable object instance.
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
     * @brief Flatten this object in to a Parcel.
     * @param parcel : The Parcel in which the object should be written.
     * @param flags  : Additional flags about how the object should be written.
     *               May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeParcelable(mTunerStatus, flags);
        parcel.writeParcelable(mLockStatus, flags);
        parcel.writeParcelable(mOLockStatus, flags);
        parcel.writeString(mSignalStrength);
        parcel.writeInt(mAim1);
        parcel.writeInt(mRfagBackOff);
        parcel.writeInt(mIfagBackOff);
        parcel.writeInt(mBerSat1);
        parcel.writeInt(mBerSat2);
        parcel.writeInt(mBerTerr);
        parcel.writeInt(mCnSat1);
        parcel.writeInt(mCnSat2);
        parcel.writeInt(mCnTerr);
        parcel.writeInt(mOberPipe);
        parcel.writeInt(mRsWordErrorRate);
        parcel.writeInt(mRsCorrWordRate);
        parcel.writeInt(mTurboWordErrorRatePipe0);
        parcel.writeInt(mTurboWordErrorRatePipe1);
        parcel.writeInt(mTurboWordErrorRatePipe2);
        parcel.writeInt(mTurboWordErrorRatePipe3);
        parcel.writeInt(mRefFreqencyOffset);
        parcel.writeInt(mRssi);
        parcel.writeInt(mDemodFreqSat1);
        parcel.writeInt(mDemodFreqSat2);
        parcel.writeInt(mDemodFreqTerr);
    }

    /**
     * @brief  Method to get tuner status.
     * @return BandQualityTunerStatus : Returns object of BandQualityTunerStatus.
     */
    public BandQualityTunerStatus getTunerStatus() {
        return mTunerStatus;
    }

    /**
     * @brief Method to set tuner status.
     * @param tunerStatus : Instance of BandQualityTunerStatus.
     */
    public void setTunerStatus(BandQualityTunerStatus tunerStatus) {
        mTunerStatus = tunerStatus;
    }

    /**
     * @brief  Method to get Lock status.
     * @return LockStatus : Returns object of LockStatus.
     */
    public LockStatus getLockStatus() {
        return mLockStatus;
    }

    /**
     * @brief Method to set lock status.
     * @param lockStatus : Instance of LockStatus.
     */
    public void setLockStatus(LockStatus lockStatus) {
        mLockStatus = lockStatus;
    }

    /**
     * @brief   Method to get overlay lock status for lowband.
     * @return  OverlayLockStatusLB : Returns object of OverlayLockStatusLB.
     */
    public OverlayLockStatusLB getOverlayLockStatus() {
        return mOLockStatus;
    }

    /**
     * @brief  Method to set overlay lock status for lowband.
     * @param oLockStatus : Instance of OverlayLockStatusLB.
     */
    public void setOverlayLockStatus(OverlayLockStatusLB oLockStatus) {
        mOLockStatus = oLockStatus;
    }

    /**
     * @brief  Method to get signal strength.
     * @return String: Returns signal strength.
     */
    public String getSignalStrength() {
        return mSignalStrength;
    }

    /**
     * @brief Method to set signal strength.
     * @param signalStrength : Signal strength.
     */
    public void setSignalStrength(String signalStrength) {
        mSignalStrength = signalStrength;
    }

    /**
     * @brief  Method to get Aim1.
     * @return int : Returns Aim1.
     */
    public int getAim1() {
        return mAim1;
    }

    /**
     * @brief Method to set Aim1.
     * @param aim1 : Value of Aim1.
     */
    public void setAim1(int aim1) {
        mAim1 = aim1;
    }

    /**
     * @brief  Method to get RfagBackOff.
     * @return int : Returns RfagBackOff.
     */
    public int getRfagBackOff() {
        return mRfagBackOff;
    }

    /**
     * @brief Method to set RfagBackOff.
     * @param rfagBackOff : Value of RfagBackOff.
     */
    public void setRfagBackOff(int rfagBackOff) {
        mRfagBackOff = rfagBackOff;
    }

    /**
     * @brief  Method to get IfagBackOff.
     * @return int : Returns IfagBackOff.
     */
    public int getIfagBackOff() {
        return mIfagBackOff;
    }

    /**
     * @brief Method to set IfagBackOff.
     * @param ifagBackOff : Value of IfagBackOff.
     */
    public void setIfagBackOff(int ifagBackOff) {
        mIfagBackOff = ifagBackOff;
    }

    /**
     * @brief  Method to get BerSat1.
     * @return int : Returns BerSat1.
     */
    public int getBerSat1() {
        return mBerSat1;
    }

    /**
     * @brief Method to set BerSat1.
     * @param berSat1 : Value of BerSat1.
     */
    public void setBerSat1(int berSat1) {
        mBerSat1 = berSat1;
    }

    /**
     * @brief  Method to get BerSat2.
     * @return int : Returns BerSat2.
     */
    public int getBerSat2() {
        return mBerSat2;
    }

    /**
     * @brief Method to set berSat2.
     * @param berSat2 : Value of berSat2.
     */
    public void setBerSat2(int berSat2) {
        mBerSat2 = berSat2;
    }

    /**
     * @brief  Method to get berTerr.
     * @return int : Returns berTerr.
     */
    public int getBerTerr() {
        return mBerTerr;
    }

    /**
     * @brief Method to set berTerr.
     * @param berTerr : Value of berTerr.
     */
    public void setBerTerr(int berTerr) {
        mBerTerr = berTerr;
    }

    /**
     * @brief  Method to get cnSat1.
     * @return int : Returns cnSat1.
     */
    public int getCnSat1() {
        return mCnSat1;
    }

    /**
     * @brief Method to set cnSat1.
     * @param cnSat1 : Value of cnSat1.
     */
    public void setCnSat1(int cnSat1) {
        mCnSat1 = cnSat1;
    }

    /**
     * @brief  Method to get cnSat2.
     * @return int : Returns cnSat2.
     */
    public int getCnSat2() {
        return mCnSat2;
    }

    /**
     * @brief Method to set cnSat2.
     * @param cnSat2 : Value of cnSat2.
     */
    public void setCnSat2(int cnSat2) {
        mCnSat2 = cnSat2;
    }

    /**
     * @brief  Method to get cnTerr.
     * @return int : Returns cnTerr.
     */
    public int getCnTerr() {
        return mCnTerr;
    }

    /**
     * @brief Method to set cnTerr.
     * @param cnTerr : Value of cnTerr.
     */
    public void setCnTerr(int cnTerr) {
        mCnTerr = cnTerr;
    }

    /**
     * @brief  Method to get oberPipe.
     * @return int : Returns oberPipe.
     */
    public int getOberPipe() {
        return mOberPipe;
    }

    /**
     * @brief Method to set oberPipe
     * @param oberPipe : Value of oberPipe.
     */
    public void setOberPipe(int oberPipe) {
        mOberPipe = oberPipe;
    }

    /**
     * @brief  Method to get rsWordErrorRate.
     * @return int : Returns rsWordErrorRate.
     */
    public int getRsWordErrorRate() {
        return mRsWordErrorRate;
    }

    /**
     * @brief Method to set rswordErrorRate
     * @param rsWordErrorRate :  Value of rsWordErrorRate.
     */
    public void setRsWordErrorRate(int rsWordErrorRate) {
        mRsWordErrorRate = rsWordErrorRate;
    }

    /**
     * @brief  Method to get rsCorrWordRate.
     * @return int : Returns rsCorrWordRate.
     */
    public int getRsCorrWordRate() {
        return mRsCorrWordRate;
    }

    /**
     * @brief Method to set rsCorrWordRate.
     * @param rsCorrWordRate : Value for rsCorrWordRate.
     */
    public void setRsCorrWordRate(int rsCorrWordRate) {
        mRsCorrWordRate = rsCorrWordRate;
    }

    /**
     * @brief  Method to get TurboWordErrorRatePipe0.
     * @return int : Returns TurboWordErrorRatePipe0.
     */
    public int getTurboWordErrorRatePipe0() {
        return mTurboWordErrorRatePipe0;
    }

    /**
     * @brief Method to set TurboWordErrorRatePipe0.
     * @param turboWordErrorRatePipe0 : Value of TurboWordErrorRatePipe0.
     */
    public void setTurboWordErrorRatePipe0(int turboWordErrorRatePipe0) {
        mTurboWordErrorRatePipe0 = turboWordErrorRatePipe0;
    }

    /**
     * @brief  Method to get TurboWordErrorRatePipe1.
     * @return int : Returns TurboWordErrorRatePipe1.
     */
    public int getTurboWordErrorRatePipe1() {
        return mTurboWordErrorRatePipe1;
    }

    /**
     * @brief Method to set TurboWordErrorRatePipe1.
     * @param turboWordErrorRatePipe1 : Value of TurboWordErrorRatePipe1.
     */
    public void setTurboWordErrorRatePipe1(int turboWordErrorRatePipe1) {
        mTurboWordErrorRatePipe1 = turboWordErrorRatePipe1;
    }

    /**
     * @brief  Method to get TurboWordErrorRatePipe2.
     * @return int : Returns TurboWordErrorRatePipe2.
     */
    public int getTurboWordErrorRatePipe2() {
        return mTurboWordErrorRatePipe2;
    }

    /**
     * @brief Method to set TurboWordErrorRatePipe2.
     * @param turboWordErrorRatePipe2 : Value of TurboWordErrorRatePipe2.
     */
    public void setTurboWordErrorRatePipe2(int turboWordErrorRatePipe2) {
        mTurboWordErrorRatePipe2 = turboWordErrorRatePipe2;
    }

    /**
     * @brief  Method to get TurboWordErrorRatePipe3.
     * @return int : Returns TurboWordErrorRatePipe3.
     */
    public int getTurboWordErrorRatePipe3() {
        return mTurboWordErrorRatePipe3;
    }

    /**
     * @brief Method to set TurboWordErrorRatePipe3.
     * @param turboWordErrorRatePipe3 : Value of TurboWordErrorRatePipe3.
     */
    public void setTurboWordErrorRatePipe3(int turboWordErrorRatePipe3) {
        mTurboWordErrorRatePipe3 = turboWordErrorRatePipe3;
    }

    /**
     * @brief  Method to get RefFreqencyOffset.
     * @return int : Returns value of RefFreqencyOffset.
     */
    public int getRefFreqencyOffset() {
        return mRefFreqencyOffset;
    }

    /**
     * @breif Method to set RefFreqencyOffset.
     * @param refFreqencyOffset : Value of RefFreqencyOffset.
     */
    public void setRefFreqencyOffset(int refFreqencyOffset) {
        mRefFreqencyOffset = refFreqencyOffset;
    }

    /**
     * @brief  Method to get Rssi.
     * @return int : Returns value of Rssi.
     */
    public int getRssi() {
        return mRssi;
    }

    /**
     * @breif Method to set rssi.
     * @param rssi : Value of rssi.
     */
    public void setRssi(int rssi) {
        mRssi = rssi;
    }

    /**
     * @breif Method to set DemodFreqSat1.
     * @return int : Returns value of DemodFreqSat1.
     */
    public int getDemodFreqSat1() {
        return mDemodFreqSat1;
    }

    /**
     * @brief Method to set DemodFreqSat1.
     * @param demodFreqSat1 : Value of DemodFreqSat1.
     */
    public void setDemodFreqSat1(int demodFreqSat1) {
        mDemodFreqSat1 = demodFreqSat1;
    }

    /**
     * @breif Method to set DemodFreqSat2.
     * @return int : Returns value of DemodFreqSat2.
     */
    public int getDemodFreqSat2() {
        return mDemodFreqSat2;
    }

    /**
     * @brief Method to set DemodFreqSat2.
     * @param demodFreqSat2 : Value of DemodFreqSat2.
     */
    public void setDemodFreqSat2(int demodFreqSat2) {
        mDemodFreqSat2 = demodFreqSat2;
    }

    /**
     * @breif Method to set DemodFreqTerr.
     * @return int : Returns value of DemodFreqTerr.
     */
    public int getDemodFreqTerr() {
        return mDemodFreqTerr;
    }

    /**
     * @brief Method to set DemodFreqTerr.
     * @param demodFreqTerr : Value of DemodFreqTerr.
     */
    public void setDemodFreqTerr(int demodFreqTerr) {
        mDemodFreqTerr = demodFreqTerr;
    }

    /**
     * @brief This method will print the field in readable format.
     * @return String : LowBandQualityInfo object in human readable format.
     */
    @Override
    public String toString() {
        return "LowBandInfo{" +
                "Aim1: " + mAim1 +
                ", RfAgcBackOff: " + mRfagBackOff +
                ", IfAgcBackOff: " + mIfagBackOff +
                ", BerSat1: " + mBerSat1 +
                ", BerSat2: " + mBerSat2 + "\n" +
                ", BerTerr: " + mBerTerr +
                ", CnSat1: " + mCnSat1 +
                ", cnSat2: " + mCnSat2 +
                ", cnTerr: " + mCnTerr +
                ", oberPipe: " + mOberPipe +
                ", rsWordErrorRate: " + mRsWordErrorRate + "\n" +
                ", rsCorrWordRate: " + mRsCorrWordRate +
                ", TurboWordErrorRatePipe0: " + mTurboWordErrorRatePipe0 +
                ", TurboWordErrorRatePipe1: " + mTurboWordErrorRatePipe1 +
                ", TurboWordErrorRatePipe2: " + mTurboWordErrorRatePipe2 +
                ", TurboWordErrorRatePipe3: " + mTurboWordErrorRatePipe3 +
                ", RefFreqencyOffset: " + mRefFreqencyOffset +
                ", mssi: " + mRssi +
                ", DemodFreqSat1: " + mDemodFreqSat1 +
                ", DemodFreqSat2: " + mDemodFreqSat2 +
                ", DemodFreqTerr: " + mDemodFreqTerr +
                "}";
    }
}
