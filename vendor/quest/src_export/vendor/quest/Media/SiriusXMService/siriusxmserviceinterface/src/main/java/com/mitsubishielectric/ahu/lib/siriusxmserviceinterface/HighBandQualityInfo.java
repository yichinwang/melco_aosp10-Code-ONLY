/*
 * @file      HighBandQualityInfo.java
 * @brief     This is the class for highband quality information.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief HighBandQualityInfo class model class for Diag/engineering mode.
 */
public class HighBandQualityInfo implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     * field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<HighBandQualityInfo> CREATOR = new Creator<HighBandQualityInfo>() {
        @Override
        public HighBandQualityInfo createFromParcel(Parcel in) {
            return new HighBandQualityInfo(in);
        }

        @Override
        public HighBandQualityInfo[] newArray(int size) {
            return new HighBandQualityInfo[size];
        }
    };

    /**
     * Variable to store SignalStrength.
     */
    private String mSignalStrength;

    /**
     * Variable to store tunerStatus.
     */
    private BandQualityTunerStatus mTunerStatus;

    /**
     * Variable to store lockStatusA.
     */
    private LockStatus mLockStatusA;

    /**
     * Variable to store lockStatusB.
     */
    private LockStatus mLockStatusB;

    /**
     * Variable to store oLockStatus.
     */
    private OverlayLockStatus mOverlayLockStatus;

    /**
     * Variable to store Aim1.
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
     * Variable to store BerSat1A.
     */
    private int mBerSat1A;

    /**
     * Variable to store BerSat2A.
     */
    private int mBerSat2A;

    /**
     * Variable to store BerTerrA.
     */
    private int mBerTerrA;

    /**
     * Variable to store BerSat1B.
     */
    private int mBerSat1B;

    /**
     * Variable to store BerSat2B.
     */
    private int mBerSat2B;

    /**
     * Variable to store BerTerrB.
     */
    private int mBerTerrB;

    /**
     * Variable to store OberSat1A.
     */
    private int mOberSat1A;

    /**
     * Variable to store OberSat2A.
     */
    private int mOberSat2A;

    /**
     * Variable to store OberTerrA.
     */
    private int mOberTerrA;

    /**
     * Variable to store OberSat1B.
     */
    private int mOberSat1B;

    /**
     * Variable to store OberSat2B.
     */
    private int mOberSat2B;

    /**
     * Variable to store OberTerrB.
     */
    private int mOberTerrB;

    /**
     * Variable to store CnSat1A.
     */
    private int mCnSat1A;

    /**
     * Variable to store CnSat2A.
     */
    private int mCnSat2A;

    /**
     * Variable to store CnTerrA.
     */
    private int mCnTerrA;

    /**
     * Variable to store CnSat1B.
     */
    private int mCnSat1B;

    /**
     * Variable to store CnSat2B.
     */
    private int mCnSat2B;

    /**
     * Variable to store CnTerrB.
     */
    private int mCnTerrB;

    /**
     * Variable to store RsWordErrorRate.
     */
    private int mRsWordErrorRate;

    /**
     * Variable to store RsWordErrorRateA.
     */
    private int mRsWordErrorRateA;

    /**
     * Variable to store RsWordErrorRateSatA.
     */
    private int mRsWordErrorRateSatA;

    /**
     * Variable to store RsWordErrorRateTerrA.
     */
    private int mRsWordErrorRateTerrA;

    /**
     * Variable to store RsCorrWordRateSatA.
     */
    private int mRsCorrWordRateSatA;

    /**
     * Variable to store RsCorrWordRateTerrA.
     */
    private int mRsCorrWordRateTerrA;

    /**
     * Variable to store RsWordErrorRateB.
     */
    private int mRsWordErrorRateB;

    /**
     * Variable to store RsWordErrorRateSatB.
     */
    private int mRsWordErrorRateSatB;

    /**
     * Variable to store RsWordErrorRateTerrB.
     */
    private int mRsWordErrorRateTerrB;

    /**
     * Variable to store RsCorrWordRateSatB.
     */
    private int mRsCorrWordRateSatB;

    /**
     * Variable to store RsCorrWordRateTerrB.
     */
    private int mRsCorrWordRateTerrB;

    /**
     * Variable to store TurboWordErrorRatePipe0A.
     */
    private int mTurboWordErrorRatePipe0A;

    /**
     * Variable to store TurboWordErrorRatePipe1A.
     */
    private int mTurboWordErrorRatePipe1A;

    /**
     * Variable to store TurboWordErrorRatePipe2A.
     */
    private int mTurboWordErrorRatePipe2A;

    /**
     * Variable to store TurboWordErrorRatePipe3A.
     */
    private int mTurboWordErrorRatePipe3A;

    /**
     * Variable to store TurboWordErrorRatePipe0B.
     */
    private int mTurboWordErrorRatePipe0B;

    /**
     * Variable to store TurboWordErrorRatePipe1B.
     */
    private int mTurboWordErrorRatePipe1B;

    /**
     * Variable to store TurboWordErrorRatePipe2B.
     */
    private int mTurboWordErrorRatePipe2B;

    /**
     * Variable to store TurboWordErrorRatePipe3B.
     */
    private int mTurboWordErrorRatePipe3B;

    /**
     * Variable to store RefFrequencyOffset.
     */
    private int mRefFrequencyOffset;

    /**
     * Variable to store Rssi.
     */
    private int mRssi;

    /**
     * Variable to store DemoFreqSat1A.
     */
    private int mDemoFreqSat1A;

    /**
     * Variable to store DemoFreqSat2A.
     */
    private int mDemoFreqSat2A;

    /**
     * Variable to store DemoFreqTerrA.
     */
    private int mDemoFreqTerrA;

    /**
     * Variable to store DemoFreqSat1B.
     */
    private int mDemoFreqSat1B;

    /**
     * Variable to store DemoFreqSat2B.
     */
    private int mDemoFreqSat2B;

    /**
     * Variable to store DemoFreqTerrB.
     */
    private int mDemoFreqTerrB;
    
    /**
     * @brief Empty constructor for HighBandQualityInfo
     */
    public HighBandQualityInfo() {
    }

    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected HighBandQualityInfo(Parcel in) {
        mSignalStrength = in.readString();
        mTunerStatus = in.readParcelable(BandQualityTunerStatus.class.getClassLoader());
        mLockStatusA = in.readParcelable(LockStatus.class.getClassLoader());
        mLockStatusB = in.readParcelable(LockStatus.class.getClassLoader());
        mOverlayLockStatus = in.readParcelable(OverlayLockStatus.class.getClassLoader());
        mAim1 = in.readInt();
        mRfagBackOff = in.readInt();
        mIfagBackOff = in.readInt();
        mBerSat1A = in.readInt();
        mBerSat2A = in.readInt();
        mBerTerrA = in.readInt();
        mBerSat1B = in.readInt();
        mBerSat2B = in.readInt();
        mBerTerrB = in.readInt();
        mOberSat1A = in.readInt();
        mOberSat2A = in.readInt();
        mOberTerrA = in.readInt();
        mOberSat1B = in.readInt();
        mOberSat2B = in.readInt();
        mOberTerrB = in.readInt();
        mCnSat1A = in.readInt();
        mCnSat2A = in.readInt();
        mCnTerrA = in.readInt();
        mCnSat1B = in.readInt();
        mCnSat2B = in.readInt();
        mCnTerrB = in.readInt();
        mRsWordErrorRate = in.readInt();
        mRsWordErrorRateA = in.readInt();
        mRsWordErrorRateSatA = in.readInt();
        mRsWordErrorRateTerrA = in.readInt();
        mRsCorrWordRateSatA = in.readInt();
        mRsCorrWordRateTerrA = in.readInt();
        mRsWordErrorRateB = in.readInt();
        mRsWordErrorRateSatB = in.readInt();
        mRsWordErrorRateTerrB = in.readInt();
        mRsCorrWordRateSatB = in.readInt();
        mRsCorrWordRateTerrB = in.readInt();
        mTurboWordErrorRatePipe0A = in.readInt();
        mTurboWordErrorRatePipe1A = in.readInt();
        mTurboWordErrorRatePipe2A = in.readInt();
        mTurboWordErrorRatePipe3A = in.readInt();
        mTurboWordErrorRatePipe0B = in.readInt();
        mTurboWordErrorRatePipe1B = in.readInt();
        mTurboWordErrorRatePipe2B = in.readInt();
        mTurboWordErrorRatePipe3B = in.readInt();
        mRefFrequencyOffset = in.readInt();
        mRssi = in.readInt();
        mDemoFreqSat1A = in.readInt();
        mDemoFreqSat2A = in.readInt();
        mDemoFreqTerrA = in.readInt();
        mDemoFreqSat1B = in.readInt();
        mDemoFreqSat2B = in.readInt();
        mDemoFreqTerrB = in.readInt();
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
        parcel.writeString(mSignalStrength);
        parcel.writeParcelable(mTunerStatus, flags);
        parcel.writeParcelable(mLockStatusA, flags);
        parcel.writeParcelable(mLockStatusB, flags);
        parcel.writeParcelable(mOverlayLockStatus, flags);
        parcel.writeInt(mAim1);
        parcel.writeInt(mRfagBackOff);
        parcel.writeInt(mIfagBackOff);
        parcel.writeInt(mBerSat1A);
        parcel.writeInt(mBerSat2A);
        parcel.writeInt(mBerTerrA);
        parcel.writeInt(mBerSat1B);
        parcel.writeInt(mBerSat2B);
        parcel.writeInt(mBerTerrB);
        parcel.writeInt(mOberSat1A);
        parcel.writeInt(mOberSat2A);
        parcel.writeInt(mOberTerrA);
        parcel.writeInt(mOberSat1B);
        parcel.writeInt(mOberSat2B);
        parcel.writeInt(mOberTerrB);
        parcel.writeInt(mCnSat1A);
        parcel.writeInt(mCnSat2A);
        parcel.writeInt(mCnTerrA);
        parcel.writeInt(mCnSat1B);
        parcel.writeInt(mCnSat2B);
        parcel.writeInt(mCnTerrB);
        parcel.writeInt(mRsWordErrorRate);
        parcel.writeInt(mRsWordErrorRateA);
        parcel.writeInt(mRsWordErrorRateSatA);
        parcel.writeInt(mRsWordErrorRateTerrA);
        parcel.writeInt(mRsCorrWordRateSatA);
        parcel.writeInt(mRsCorrWordRateTerrA);
        parcel.writeInt(mRsWordErrorRateB);
        parcel.writeInt(mRsWordErrorRateSatB);
        parcel.writeInt(mRsWordErrorRateTerrB);
        parcel.writeInt(mRsCorrWordRateSatB);
        parcel.writeInt(mRsCorrWordRateTerrB);
        parcel.writeInt(mTurboWordErrorRatePipe0A);
        parcel.writeInt(mTurboWordErrorRatePipe1A);
        parcel.writeInt(mTurboWordErrorRatePipe2A);
        parcel.writeInt(mTurboWordErrorRatePipe3A);
        parcel.writeInt(mTurboWordErrorRatePipe0B);
        parcel.writeInt(mTurboWordErrorRatePipe1B);
        parcel.writeInt(mTurboWordErrorRatePipe2B);
        parcel.writeInt(mTurboWordErrorRatePipe3B);
        parcel.writeInt(mRefFrequencyOffset);
        parcel.writeInt(mRssi);
        parcel.writeInt(mDemoFreqSat1A);
        parcel.writeInt(mDemoFreqSat2A);
        parcel.writeInt(mDemoFreqTerrA);
        parcel.writeInt(mDemoFreqSat1B);
        parcel.writeInt(mDemoFreqSat2B);
        parcel.writeInt(mDemoFreqTerrB);
    }

    /**
     * @breif  Method to get signal strength.
     * @return String : Returns signal strength.
     */
    public String getSignalStrength() {
        return mSignalStrength;
    }

    /**
     * @brief Method to set signal strength.
     * @param signalStrength : Value for signal strength.
     */
    public void setSignalStrength(String signalStrength) {
        mSignalStrength = signalStrength;
    }

    /**
     * @brief  Method to get tuner status.
     * @return BandQualityTunerStatus : Returns object of BandQualityTunerStatus.
     */
    public BandQualityTunerStatus getTunerStatus() {
        return mTunerStatus;
    }

    /**
     * @breif Method to set tuner status.
     * @param tunerStatus : Value for tuner status.
     */
    public void setTunerStatus(BandQualityTunerStatus tunerStatus) {
        mTunerStatus = tunerStatus;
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
     * @param aim1 : Value for Aim1.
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
     * @brief Method to set RfagBackOff
     * @param rfagBackOff : Value for RfagBackOff.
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
     * @param ifagBackOff : Value for IfagBackOff.
     */
    public void setIfagBackOff(int ifagBackOff) {
        mIfagBackOff = ifagBackOff;
    }

    /**
     * @brief  Method to get LockStatusA.
     * @return LockStatus : Returns object of LockStatus.
     */
    public LockStatus getLockStatusA() {
        return mLockStatusA;
    }

    /**
     * @brief Method to set LockStatusA.
     * @param lockStatusA : Instance of LockStatus.
     */
    public void setLockStatusA(LockStatus lockStatusA) {
        mLockStatusA = lockStatusA;
    }

    /**
     * @brief  Method to get LockStatusB.
     * @return LockStatus : Returns object of LockStatus.
     */
    public LockStatus getLockStatusB() {
        return mLockStatusB;
    }

    /**
     * @brief Method to set LockStatusB.
     * @param lockStatusB : Instance of LockStatus.
     */
    public void setLockStatuusB(LockStatus lockStatusB) {
        mLockStatusB = lockStatusB;
    }

    /**
     * @brief  Method to get OverlayLockStatus.
     * @return OverlayLockStatus : Returns object of OverlayLockStatus.
     */
    public OverlayLockStatus getoLockStatus() {
        return mOverlayLockStatus;
    }

    /**
     * @brief Method to set OverlayLockStatus.
     * @param oLockStatus : Instance of OverlayLockStatus
     */
    public void setoLockStatus(OverlayLockStatus oLockStatus) {
        mOverlayLockStatus = oLockStatus;
    }

    /**
     * @brief  Method to get BerSat1A.
     * @return int : Returns value for BerSat1A.
     */
    public int getBerSat1A() {
        return mBerSat1A;
    }


    /**
     * @brief Method to set BerSat1A.
     * @param berSat1A : Value for BerSat1A.
     */
    public void setBerSat1A(int berSat1A) {
        mBerSat1A = berSat1A;
    }

    /**
     * @brief  Method to get BerSat2A.
     * @return int : Returns BerSat2A.
     */
    public int getBerSat2A() {
        return mBerSat2A;
    }

    /**
     * @brief Method to set BerSat2A.
     * @param berSat2A : Value for BerSat2A.
     */
    public void setBerSat2A(int berSat2A) {
        mBerSat2A = berSat2A;
    }

    /**
     * @brief  Method to get BerTerrA.
     * @return int : Returns BerTerrA.
     */
    public int getBerTerrA() {
        return mBerTerrA;
    }

    /**
     * @brief Method to set BerTerrA.
     * @param berTerrA : Value for BerTerrA.
     */
    public void setBerTerrA(int berTerrA) {
        mBerTerrA = berTerrA;
    }

    /**
     * @brief  Method to set BerSat1B.
     * @return int : Returns BerSat1B.
     */
    public int getBerSat1B() {
        return mBerSat1B;
    }

    /**
     * @brief Method to set BerSat1B.
     * @param berSat1B : Value for BerSat1B.
     */
    public void setBerSat1B(int berSat1B) {
        mBerSat1B = berSat1B;
    }

    /**
     * @brief  Method to get BerSat2B.
     * @return int : Returns BerSat2B.
     */
    public int getBerSat2B() {
        return mBerSat2B;
    }

    /**
     * @brief Method to set BerSat2B.
     * @param berSat2B : Value for BerSat2B.
     */
    public void setBerSat2B(int berSat2B) {
        mBerSat2B = berSat2B;
    }

    /**
     * @brief  Method to getBerTerrB.
     * @return int : Returns BerTerrB.
     */
    public int getBerTerrB() {
        return mBerTerrB;
    }

    /**
     * @brief Method to set BerTerrB.
     * @param berTerrB ; Value for BerTerrB.
     */
    public void setBerTerrB(int berTerrB) {
        mBerTerrB = berTerrB;
    }

    /**
     * @brief  Method to get OberSat1A.
     * @return int : Returns OberSat1A.
     */
    public int getOberSat1A() {
        return mOberSat1A;
    }

    /**
     * @brief Method to set OberSat1A.
     * @param oberSat1A : Value for OberSat1A.
     */
    public void setOberSat1A(int oberSat1A) {
        mOberSat1A = oberSat1A;
    }

    /**
     * @brief  Method to get OberSat2A.
     * @return int : Returns OberSat2A.
     */
    public int getOberSat2A() {
        return mOberSat2A;
    }

    /**
     * @brief Method to set OberSat2A.
     * @param oberSat2A : Value for OberSat2A.
     */
    public void setOberSat2A(int oberSat2A) {
        mOberSat2A = oberSat2A;
    }

    /**
     * @brief  Method to get OberTerrA.
     * @return int : Return OberTerrA.
     */
    public int getOberTerrA() {
        return mOberTerrA;
    }

    /**
     * @brief Method to set OberTerrA.
     * @param oberTerrA : Value of OberTerrA.
     */
    public void setOberTerrA(int oberTerrA) {
        mOberTerrA = oberTerrA;
    }

    /**
     * @brief  Method to get OberSat1B.
     * @return int : Returns OberSat1B.
     */
    public int getOberSat1B() {
        return mOberSat1B;
    }

    /**
     * @brief Method to set OberSat1B.
     * @param oberSat1B : Value of OberSat1B.
     */
    public void setOberSat1B(int oberSat1B) {
        mOberSat1B = oberSat1B;
    }

    /**
     * @brief  Method to get OberSat2B.
     * @return int : Returns OberSat2B.
     */
    public int getOberSat2B() {
        return mOberSat2B;
    }

    /**
     * @brief Method to set OberSat2B.
     * @param oberSat2B : Value of OberSat2B.
     */
    public void setOberSat2B(int oberSat2B) {
        mOberSat2B = oberSat2B;
    }

    /**
     * @brief  Method to get OberTerrB.
     * @return int : Returns OberTerrB.
     */
    public int getOberTerrB() {
        return mOberTerrB;
    }

    /**
     * @brief Method to set OberTerrB.
     * @param oberTerrB : Value of OberTerrB.
     */
    public void setOberTerrB(int oberTerrB) {
        mOberTerrB = oberTerrB;
    }

    /**
     * @brief  Method to set CnSat1A.
     * @return int : Returns CnSat1A.
     */
    public int getCnSat1A() {
        return mCnSat1A;
    }

    /**
     * @brief Method to set CnSat1A.
     * @param cnSat1A : Value of CnSat1A.
     */
    public void setCnSat1A(int cnSat1A) {
        mCnSat1A = cnSat1A;
    }

    /**
     * @brief  Method to get CnSat2A.
     * @return int : Returns CnSat2A.
     */
    public int getCnSat2A() {
        return mCnSat2A;
    }

    /**
     * @brief Method to set CnSat2A.
     * @param cnSat2A : Value of CnSat2A.
     */
    public void setCnSat2A(int cnSat2A) {
        mCnSat2A = cnSat2A;
    }

    /**
     * @brief  Method to get CnTerrA.
     * @return int : Returns CnTerrA.
     */
    public int getCnTerrA() {
        return mCnTerrA;
    }

    /**
     * @brief Method to set CnTerrA.
     * @param cnTerrA : Value of CnTerrA.
     */
    public void setCnTerrA(int cnTerrA) {
        mCnTerrA = cnTerrA;
    }

    /**
     * @brief  Method to get CnSat1B.
     * @return int : Returns CnSat1B.
     */
    public int getCnSat1B() {
        return mCnSat1B;
    }

    /**
     * @brief Method to set CnSat1B.
     * @param cnSat1B : Value of CnSat1B.
     */
    public void setCnSat1B(int cnSat1B) {
        mCnSat1B = cnSat1B;
    }

    /**
     * @brief  Method to get CnSat2B.
     * @return int : Returns CnSat2B.
     */
    public int getCnSat2B() {
        return mCnSat2B;
    }

    /**
     * @brief Method to set CnSat2B.
     * @param cnSat2B : Value of CnSat2B.
     */
    public void setCnSat2B(int cnSat2B) {
        mCnSat2B = cnSat2B;
    }

    /**
     * @brief  Method to get CnTerrB.
     * @return int : Returns CnTerrB.
     */
    public int getCnTerrB() {
        return mCnTerrB;
    }

    /**
     * @brief Method to set CnTerrB.
     * @param cnTerrB : Value of CnTerrB.
     */
    public void setCnTerrB(int cnTerrB) {
        mCnTerrB = cnTerrB;
    }

    /**
     * @brief  Method to get RsWordErrorRate.
     * @return int : Returns RsWordErrorRate.
     */
    public int getRsWordErrorRate() {
        return mRsWordErrorRate;
    }

    /**
     * @brief Method to set RsWordErrorRate.
     * @param rsWordErrorRate : Value of RsWordErrorRate.
     */
    public void setRsWordErrorRate(int rsWordErrorRate) {
        mRsWordErrorRate = rsWordErrorRate;
    }

    /**
     * @brief  Method to get RsWordErrorRateA.
     * @return int : Returns RsWordErrorRateA.
     */
    public int getRsWordErrorRateA() {
        return mRsWordErrorRateA;
    }

    /**
     * @brief Method to set RsWordErrorRateA.
     * @param rsWordErrorRateA : Value of RsWordErrorRateA.
     */
    public void setRsWordErrorRateA(int rsWordErrorRateA) {
        mRsWordErrorRateA = rsWordErrorRateA;
    }

    /**
     * @brief  Method to get RsWordErrorRateSatA.
     * @return int : Returns RsWordErrorRateSatA.
     */
    public int getRsWordErrorRateSatA() {
        return mRsWordErrorRateSatA;
    }

    /**
     * @brief Method to set RsWordErrorRateSatA.
     * @param rsWordErrorRateSatA : Value of RsWordErrorRateSatA.
     */
    public void setRsWordErrorRateSatA(int rsWordErrorRateSatA) {
        mRsWordErrorRateSatA = rsWordErrorRateSatA;
    }

    /**
     * @brief  Method to get RsWordErrorRateTerrA.
     * @return int : Returns RsWordErrorRateTerrA.
     */
    public int getRsWordErrorRateTerrA() {
        return mRsWordErrorRateTerrA;
    }

    /**
     * @brief Method to set RsWordErrorRateTerrA.
     * @param rsWordErrorRateTerrA : Value of RsWordErrorRateTerrA.
     */
    public void setRsWordErrorRateTerrA(int rsWordErrorRateTerrA) {
        mRsWordErrorRateTerrA = rsWordErrorRateTerrA;
    }

    /**
     * @brief  Method to get RsCorrWordRateSatA.
     * @return int : Returns RsCorrWordRateSatA.
     */
    public int getRsCorrWordRateSatA() {
        return mRsCorrWordRateSatA;
    }

    /**
     * @brief Method to set RsCorrWordRateSatA.
     * @param rsCorrWordRateSatA : Value of RsCorrWordRateSatA.
     */
    public void setRsCorrWordRateSatA(int rsCorrWordRateSatA) {
        mRsCorrWordRateSatA = rsCorrWordRateSatA;
    }

    /**
     * @brief  Method to get RsCorrWordRateTerrA.
     * @return int : Returns RsCorrWordRateTerrA.
     */
    public int getRsCorrWordRateTerrA() {
        return mRsCorrWordRateTerrA;
    }

    /**
     * @brief Method to set RsCorrWordRateTerrA.
     * @param rsCorrWordRateTerrA : Value of RsCorrWordRateTerrA.
     */
    public void setRsCorrWordRateTerrA(int rsCorrWordRateTerrA) {
        mRsCorrWordRateTerrA = rsCorrWordRateTerrA;
    }

    /**
     * @brief  Method to get RsWordErrorRateB.
     * @return int : Returns RsWordErrorRateB.
     */
    public int getRsWordErrorRateB() {
        return mRsWordErrorRateB;
    }

    /**
     * @brief Method to set RsWordErrorRateB.
     * @param rsWordErrorRateB : Value of RsWordErrorRateB.
     */
    public void setRsWordErrorRateB(int rsWordErrorRateB) {
        mRsWordErrorRateB = rsWordErrorRateB;
    }

    /**
     * @brief  Method to get RsWordErrorRateSatB.
     * @return int : Returns RsWordErrorRateSatB.
     */
    public int getRsWordErrorRateSatB() {
        return mRsWordErrorRateSatB;
    }

    /**
     * @brief Method to set RsWordErrorRateSatB.
     * @param rsWordErrorRateSatB : Value of RsWordErrorRateSatB.
     */
    public void setRsWordErrorRateSatB(int rsWordErrorRateSatB) {
        mRsWordErrorRateSatB = rsWordErrorRateSatB;
    }

    /**
     * @brief  Method to get RsWordErrorRateTerrB.
     * @return int : Returns RsWordErrorRateTerrB.
     */
    public int getRsWordErrorRateTerrB() {
        return mRsWordErrorRateTerrB;
    }

    /**
     * @brief Method to set RsWordErrorRateTerrB.
     * @param rsWordErrorRateTerrB : Value of RsWordErrorRateTerrB.
     */
    public void setRsWordErrorRateTerrB(int rsWordErrorRateTerrB) {
        mRsWordErrorRateTerrB = rsWordErrorRateTerrB;
    }

    /**
     * @brief  Nethod to get RsCorrWordRateSatB.
     * @return int : Returns RsCorrWordRateSatB.
     */
    public int getRsCorrWordRateSatB() {
        return mRsCorrWordRateSatB;
    }

    /**
     * @brief Method to set RsCorrWordRateSatB.
     * @param rsCorrWordRateSatB : Value of RsCorrWordRateSatB.
     */
    public void setRsCorrWordRateSatB(int rsCorrWordRateSatB) {
        mRsCorrWordRateSatB = rsCorrWordRateSatB;
    }

    /**
     * @brief  Method to get RsCorrWordRateTerrB.
     * @return int : Returns RsCorrWordRateTerrB.
     */
    public int getRsCorrWordRateTerrB() {
        return mRsCorrWordRateTerrB;
    }

    /**
     * @brief Method to set RsCorrWordRateTerrB.
     * @param rsCorrWordRateTerrB : Value of RsCorrWordRateTerrB.
     */
    public void setRsCorrWordRateTerrB(int rsCorrWordRateTerrB) {
        mRsCorrWordRateTerrB = rsCorrWordRateTerrB;
    }

    /**
     * @brief  Method to get TurboWordErrorRatePipe0A.
     * @return int : Returns TurboWordErrorRatePipe0A.
     */
    public int getTurboWordErrorRatePipe0A() {
        return mTurboWordErrorRatePipe0A;
    }

    /**
     * @brief Method to set TurboWordErrorRatePipe0A.
     * @param turboWordErrorRatePipe0A : Value of TurboWordErrorRatePipe0A.
     */
    public void setTurboWordErrorRatePipe0A(int turboWordErrorRatePipe0A) {
        mTurboWordErrorRatePipe0A = turboWordErrorRatePipe0A;
    }

    /**
     * @brief  Method to get TurboWordErrorRatePipe1A.
     * @return int : Returns TurboWordErrorRatePipe1A.
     */
    public int getTurboWordErrorRatePipe1A() {
        return mTurboWordErrorRatePipe1A;
    }

    /**
     * @brief Method to set TurboWordErrorRatePipe1A.
     * @param turboWordErrorRatePipe1A : Value of TurboWordErrorRatePipe1A.
     */
    public void setTurboWordErrorRatePipe1A(int turboWordErrorRatePipe1A) {
        mTurboWordErrorRatePipe1A = turboWordErrorRatePipe1A;
    }

    /**
     * @brief  Method to get TurboWordErrorRatePipe2A.
     * @return int : Returns TurboWordErrorRatePipe2A.
     */
    public int getTurboWordErrorRatePipe2A() {
        return mTurboWordErrorRatePipe2A;
    }

    /**
     * @brief Method to set TurboWordErrorRatePipe2A.
     * @param turboWordErrorRatePipe2A : Value of TurboWordErrorRatePipe2A.
     */
    public void setTurboWordErrorRatePipe2A(int turboWordErrorRatePipe2A) {
        mTurboWordErrorRatePipe2A = turboWordErrorRatePipe2A;
    }

    /**
     * @brief  Method to get TurboWordErrorRatePipe3A.
     * @return int : Returns TurboWordErrorRatePipe3A.
     */
    public int getTurboWordErrorRatePipe3A() {
        return mTurboWordErrorRatePipe3A;
    }

    /**
     * @brief Method to set TurboWordErrorRatePipe3A.
     * @param turboWordErrorRatePipe3A : Value of TurboWordErrorRatePipe3A.
     */
    public void setTurboWordErrorRatePipe3A(int turboWordErrorRatePipe3A) {
        mTurboWordErrorRatePipe3A = turboWordErrorRatePipe3A;
    }

    /**
     * @brief  Method to get TurboWordErrorRatePipe0B.
     * @return int : Returns TurboWordErrorRatePipe0B.
     */
    public int getTurboWordErrorRatePipe0B() {
        return mTurboWordErrorRatePipe0B;
    }

    /**
     * @brief Method to set TurboWordErrorRatePipe0B.
     * @param turboWordErrorRatePipe0B : Value of TurboWordErrorRatePipe0B.
     */
    public void setTurboWordErrorRatePipe0B(int turboWordErrorRatePipe0B) {
        mTurboWordErrorRatePipe0B = turboWordErrorRatePipe0B;
    }

    /**
     * @brief  Method to get TurboWordErrorRatePipe1B.
     * @return int : Returns TurboWordErrorRatePipe1B.
     */
    public int getTurboWordErrorRatePipe1B() {
        return mTurboWordErrorRatePipe1B;
    }

    /**
     * @brief Method to set TurboWordErrorRatePipe1B.
     * @param turboWordErrorRatePipe1B : Value of TurboWordErrorRatePipe1B.
     */
    public void setTurboWordErrorRatePipe1B(int turboWordErrorRatePipe1B) {
        mTurboWordErrorRatePipe1B = turboWordErrorRatePipe1B;
    }

    /**
     * @brief  Method to get TurboWordErrorRatePipe2BA.
     * @return int : Returns TurboWordErrorRatePipe2B.
     */
    public int getTurboWordErrorRatePipe2B() {
        return mTurboWordErrorRatePipe2B;
    }

    /**
     * @brief Method to set TurboWordErrorRatePipe2B.
     * @param turboWordErrorRatePipe2B : Value of TurboWordErrorRatePipe2B.
     */
    public void setTurboWordErrorRatePipe2B(int turboWordErrorRatePipe2B) {
        mTurboWordErrorRatePipe2B = turboWordErrorRatePipe2B;
    }

    /**
     * @brief  Method to get TurboWordErrorRatePipe3B.
     * @return int : Returns TurboWordErrorRatePipe3B.
     */
    public int getTurboWordErrorRatePipe3B() {
        return mTurboWordErrorRatePipe3B;
    }

    /**
     * @brief Method to set TurboWordErrorRatePipe3B.
     * @param turboWordErrorRatePipe3B : Value of TurboWordErrorRatePipe3B.
     */
    public void setTurboWordErrorRatePipe3B(int turboWordErrorRatePipe3B) {
        mTurboWordErrorRatePipe3B = turboWordErrorRatePipe3B;
    }

    /**
     * @brief  Method to get reference frequency offset..
     * @return int : Returns refFrequencyOffset.
     */
    public int getRefFrequencyOffset() {
        return mRefFrequencyOffset;
    }

    /**
     * @brief Method to set reference frequency offset.
     * @param refFrequencyOffset : Value of refFrequencyOffset.
     */
    public void setRefFrequencyOffset(int refFrequencyOffset) {
        mRefFrequencyOffset = refFrequencyOffset;
    }

    /**
     * @brief  Method to get Rssi.
     * @return int : Return rssi.
     */
    public int getRssi() {
        return mRssi;
    }

    /**
     * @brief Method to set rssi.
     * @param rssi : Value of rssi.
     */
    public void setRssi(int rssi) {
        mRssi = rssi;
    }

    /**
     * @brief  Method to get DemoFreqSat1A.
     * @return int : Returns DemoFreqSat1A.
     */
    public int getDemoFreqSat1A() {
        return mDemoFreqSat1A;
    }

    /**
     * @brief Method to set DemoFreqSat1A.
     * @param demoFreqSat1A : Value of DemoFreqSat1A.
     */
    public void setDemoFreqSat1A(int demoFreqSat1A) {
        mDemoFreqSat1A = demoFreqSat1A;
    }

    /**
     * @brief  Method to get DemoFreqSat2A.
     * @return int : Returns DemoFreqSat2A.
     */
    public int getDemoFreqSat2A() {
        return mDemoFreqSat2A;
    }

    /**
     * @brief Method to set DemoFreqSat2A.
     * @param demoFreqSat2A : Value of DemoFreqSat2A.
     */
    public void setDemoFreqSat2A(int demoFreqSat2A) {
        mDemoFreqSat2A = demoFreqSat2A;
    }

    /**
     * @brief  Method to get DemoFreqTerrA.
     * @return int : Returns DemoFreqTerrA.
     */
    public int getDemoFreqTerrA() {
        return mDemoFreqTerrA;
    }

    /**
     * @brief Method to set DemoFreqTerrA.
     * @param demoFreqTerrA : Value of DemoFreqTerrA.
     */
    public void setDemoFreqTerrA(int demoFreqTerrA) {
        mDemoFreqTerrA = demoFreqTerrA;
    }

    /**
     * @brief  Method to get DemoFreqSat1B.
     * @return int : Returns DemoFreqSat1B.
     */
    public int getDemoFreqSat1B() {
        return mDemoFreqSat1B;
    }

    /**
     * @brief Method to set DemoFreqSat1B.
     * @param demoFreqSat1B : Value of DemoFreqSat1B.
     */
    public void setDemoFreqSat1B(int demoFreqSat1B) {
        mDemoFreqSat1B = demoFreqSat1B;
    }

    /**
     * @brief  Method to get DemoFreqSat2B.
     * @return int : Returns DemoFreqSat2B.
     */
    public int getDemoFreqSat2B() {
        return mDemoFreqSat2B;
    }

    /**
     * @brief Method to set DemoFreqSat2B.
     * @param demoFreqSat2B : Value of DemoFreqSat2B.
     */
    public void setDemoFreqSat2B(int demoFreqSat2B) {
        mDemoFreqSat2B = demoFreqSat2B;
    }

    /**
     * @brief  Method to get DemoFreqTerrB.
     * @return int : Returns DemoFreqTerrB.
     */
    public int getDemoFreqTerrB() {
        return mDemoFreqTerrB;
    }

    /**
     * @brief Method to set DemoFreqTerrB.
     * @param demoFreqTerrB : Value of DemoFreqTerrB.
     */
    public void setDemoFreqTerrB(int demoFreqTerrB) {
        mDemoFreqTerrB = demoFreqTerrB;
    }

    /**
     * @brief This method will print the field in readable format.
     * @return String : HighBandQualityInfo object in human readable format.
     */
    @Override
    public String toString() {
        return "HighBandInfo{" +
                "signalStrength: " + mSignalStrength +
                ", aim1: " + mAim1 +
                ", rfagBackOff: " + mRfagBackOff +
                ", ifagBackOff: " + mIfagBackOff + "\n" +
                ", berSat1A: " + mBerSat1A +
                ", berSat2A: " + mBerSat2A +
                ", berTerrA: " + mBerTerrA +
                ", berSat1B: " + mBerSat1B +
                ", berSat2B: " + mBerSat2B +
                ", berTerrB: " + mBerTerrB + "\n" +
                ", oberSat1A: " + mOberSat1A +
                ", oberSat2A: " + mOberSat2A +
                ", oberTerrA: " + mOberTerrA +
                ", oberSat1B: " + mOberSat1B +
                ", oberSat2B: " + mOberSat2B +
                ", oberTerrB: " + mOberTerrB + "\n" +
                ", cnSat1A: " + mCnSat1A +
                ", cnSat2A: " + mCnSat2A +
                ", cnTerrA: " + mCnTerrA +
                ", cnSat1B: " + mCnSat1B +
                ", cnSat2B: " + mCnSat2B +
                ", cnTerrB: " + mCnTerrB + "\n" +
                ", rsWordErrorRate: " + mRsWordErrorRate +
                ", rsWordErrorRateA: " + mRsWordErrorRateA +
                ", rsWordErrorRateSatA: " + mRsWordErrorRateSatA +
                ", rsWordErrorRateTerrA: " + mRsWordErrorRateTerrA +
                ", rsCorrWordRateSatA: " + mRsCorrWordRateSatA +
                ", rsCorrWordRateTerrA: " + mRsCorrWordRateTerrA + "\n" +
                ", rsWordErrorRateB: " + mRsWordErrorRateB +
                ", rsWordErrorRateSatB: " + mRsWordErrorRateSatB +
                ", rsWordErrorRateTerrB: " + mRsWordErrorRateTerrB +
                ", rsCorrWordRateSatB: " + mRsCorrWordRateSatB +
                ", rsCorrWordRateTerrB: " + mRsCorrWordRateTerrB + "\n" +
                ", turboWordErrorRatePipe0A: " + mTurboWordErrorRatePipe0A +
                ", turboWordErrorRatePipe1A: " + mTurboWordErrorRatePipe1A +
                ", turboWordErrorRatePipe2A: " + mTurboWordErrorRatePipe2A +
                ", turboWordErrorRatePipe3A: " + mTurboWordErrorRatePipe3A +
                ", turboWordErrorRatePipe0B: " + mTurboWordErrorRatePipe0B +
                ", turboWordErrorRatePipe1B: " + mTurboWordErrorRatePipe1B +
                ", turboWordErrorRatePipe2B: " + mTurboWordErrorRatePipe2B +
                ", turboWordErrorRatePipe3B: " + mTurboWordErrorRatePipe3B + "\n" +
                ", refFrequencyOffset: " + mRefFrequencyOffset +
                ", rssi: " + mRssi +
                ", demoFreqSat1A: " + mDemoFreqSat1A +
                ", demoFreqSat2A: " + mDemoFreqSat2A +
                ", demoFreqTerrA: " + mDemoFreqTerrA +
                ", demoFreqSat1B: " + mDemoFreqSat1B +
                ", demoFreqSat2B: " + mDemoFreqSat2B +
                ", demoFreqTerrB: " + mDemoFreqTerrB +
                "}";
    }
}
