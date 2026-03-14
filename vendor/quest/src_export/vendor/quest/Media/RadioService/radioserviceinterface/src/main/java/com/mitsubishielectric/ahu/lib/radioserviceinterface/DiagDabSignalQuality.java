/**
 * @file      DiagDabSignalQuality.java
 * @brief     This is the class for radio DAB signal quality information
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Eldhose Kurien
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief DAB signal quality class.
 */
public class DiagDabSignalQuality implements Parcelable {

    /**
     * Member variable for keeping TypeTuner.
     */
    private int mTypeTuner;

    /**
     * Member variable for keeping frequency
     */
    private int mFrequency;

    /**
     * Member variable for keeping Level(dBµv)
     */
    private int mLevel;

    /**
     * Member variable for keeping Signal Noise.
     */
    private int mSn;

    /**
     * Member variable for keeping Bit Error Rate Significant.
     */
    private int mBerSignificant;

    /**
     * Member variable for keeping Bit Error Rate Exponent .
     */
    private int mBerExponent;

    /**
     * Member variable for keeping Level(dBM).
     */
    private int mLeveldbm;

    /**
     * Member variable for keeping EnsembleId.
     */
    private int mEnsembleId;

    /**
     * Member variable for keeping ECC value.
     */
    private int mEcc;

    /**
     * Member variable for keeping SID value.
     */
    private int mSid;

    /**
     * Member variable for keeping Audio Decode Status .
     */
    private int mDecodingStatus;

    /**
     * Member variable for keeping Audio Tuner Availability.
     */
    private int mAudioTuner;


    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mTypeTuner : " + mTypeTuner);
        strBuffer.append(", mFrequency : " + mFrequency);
        strBuffer.append(", mLevel : " + mLevel);
        strBuffer.append(", mSn : " + mSn);
        strBuffer.append(", mBerSignificant : " + mBerSignificant);
        strBuffer.append(", mBerExponent : " + mBerExponent);
        strBuffer.append(", mLeveldbm : " + mLeveldbm);
        strBuffer.append(", mEnsembleId : " + mEnsembleId);
        strBuffer.append(", mEcc : " + mEcc);
        strBuffer.append(", mSid : " + mSid);
        strBuffer.append(", mDecodingStatus : " + mDecodingStatus);
        strBuffer.append(", mAudioTuner : " + mAudioTuner);
        return strBuffer.toString();
    }

    /**
     * @brief Constructor for parcel class.
     * @param in: parcel object.
     */
    protected DiagDabSignalQuality(Parcel in) {
        mTypeTuner = in.readInt();
        mFrequency = in.readInt();
        mLevel = in.readInt();
        mSn = in.readInt();
        mBerSignificant = in.readInt();
        mBerExponent = in.readInt();
        mLeveldbm = in.readInt();
        mEnsembleId = in.readInt();
        mEcc = in.readInt();
        mSid = in.readInt();
        mDecodingStatus = in.readInt();
        mAudioTuner = in.readInt();
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<DiagDabSignalQuality> CREATOR = new Creator<DiagDabSignalQuality>() {
        // Return the instances of  StationInfo Parcelable class.
        public DiagDabSignalQuality createFromParcel(Parcel in) {
            return new DiagDabSignalQuality(in);
        }

        //Return the the size of StationInfo.
        public DiagDabSignalQuality[] newArray(int size) {
            return new DiagDabSignalQuality[size];
        }
    };

    /**
     * @brief This is the default constructor for DiagFmSignalQuality.
     */
    public DiagDabSignalQuality() {
    }

    /**
     * @brief  This method is called for getting typeTuner.
     * @return int: Returns typeTuner.
     */
    public int getTypeTuner() {
        return mTypeTuner;
    }

    /**
     * @brief  This method is called for getting Frequency.
     * @return int: Returns Frequency.
     */
    public int getFrequency() {
        return mFrequency;
    }

    /**
     * @brief  This method is called for getting evel.
     * @return int: Returns level.
     */
    public int getLevel() {
        return mLevel;
    }

    /**
     * @brief  This method is called for getting Signal Noise.
     * @return int: Returns Signal Noise.
     */
    public int getSn() {
        return mSn;
    }

    /**
     * @brief  This method is called for getting Bit Error Rate Significant.
     * @return int: Returns Bit Error Rate Significant.
     */
    public int getBerSignificant() {
        return mBerSignificant;
    }

    /**
     * @brief  This method is called for getting Bit Error Rate Exponent.
     * @return int: Returns Bit Error Rate Exponent.
     */
    public int getBerExponent() {
        return mBerExponent;
    }

    /**
     * @brief This method is called for setting typeTuner.
     * @param typeTuner: Type tuner.
     */
    public void setTypeTuner(int typeTuner) {
        mTypeTuner = typeTuner;
    }

    /**
     * @brief This method is called for setting Frequency.
     * @param frequency: Frequency.
     */
    public void setFrequency(int frequency) {
        mFrequency = frequency;
    }

    /**
     * @brief This method is called for setting level.
     * @param level: Level.
     */
    public void setLevel(int level) {
        mLevel = level;
    }

    /**
     * @brief This method is called for setting Signal Noise.
     * @param sn: Signal Noise.
     */
    public void setSn(int sn) {
        mSn = sn;
    }

    /**
     * @brief This method is called for setting Bit Error Rate Significant.
     * @param berSignificant: Bit Error Rate Significant.
     */
    public void setBerSignificant(int berSignificant) {
        mBerSignificant = berSignificant;
    }

    /**
     * @brief This method is called for setting Bit Error Rate Exponent.
     * @param berExponent: Bit Error Rate Exponent.
     */
    public void setBerExponent(int berExponent) {
        mBerExponent = berExponent;
    }

    /**
     * @brief  This method is called for getting level dbm.
     * @return the leveldbm
     */
    public int getLeveldbm() {
        return mLeveldbm;
    }

    /**
     * @brief  This method is called for setting level dbm.
     * @param leveldbm the m leveldbm
     */
    public void setLeveldbm(int leveldbm) {
        mLeveldbm = leveldbm;
    }

    /**
     * @brief  This method is called for getting ensemble id.
     * @return the ensemble id
     */
    public int getEnsembleId() {
        return mEnsembleId;
    }

    /**
     * @brief  This method is called for setting ensemble id.
     * @param ensembleId: Ensemble Id
     */
    public void setEnsembleId(int ensembleId) {
        mEnsembleId = ensembleId;
    }

    /**
     * @brief  This method is called for getting ecc value.
     * @return the ecc
     */
    public int getEcc() {
        return mEcc;
    }

    /**
     * @brief  This method is called for setting ecc value.
     * @param ecc: Ecc Value
     */
    public void setEcc(int ecc) {
        mEcc = ecc;
    }

    /**
     * @brief  This method is called for getting sid.
     * @return the sid
     */
    public int getSid() {
        return mSid;
    }

    /**
     * @brief  This method is called for setting sid.
     * @param sid: Sid value
     */
    public void setSid(int sid) {
        mSid = sid;
    }

    /**
     * @brief  This method is called for getting the decoding status.
     * @return the decoding status
     */
    public int getDecodingStatus() {
        return mDecodingStatus;
    }

    /**
     * @brief  This method is called for setting the decoding status.
     * @param decodingStatus: Decoding status
     */
    public void setDecodingStatus(int decodingStatus) {
        mDecodingStatus = decodingStatus;
    }

    /**
     * @brief  This method is called for getting the audio tuner.
     * @return the audio tuner
     */
    public int getAudioTuner() {
        return mAudioTuner;
    }

    /**
     * @brief  This method is called for setting the audio tuner.
     * @param audioTuner: Audio Tuner status
     */
    public void setAudioTuner(int audioTuner) {
        mAudioTuner = audioTuner;
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int: a bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest: The Parcel in which the object should be written.
     * @param flags: Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mTypeTuner);
        dest.writeInt(mFrequency);
        dest.writeInt(mLevel);
        dest.writeInt(mSn);
        dest.writeInt(mBerSignificant);
        dest.writeInt(mBerExponent);
        dest.writeInt(mLeveldbm);
        dest.writeInt(mEnsembleId);
        dest.writeInt(mEcc);
        dest.writeInt(mSid);
        dest.writeInt(mDecodingStatus);
        dest.writeInt(mAudioTuner);
    }
}
