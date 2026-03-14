/**
 * @file        MediaSettingsValues.java
 * @brief       Class for media settings values
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */

package com.mitsubishielectric.ahu.lib.mediaserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class for holding  media settings values.
 */
public class MediaSettingsValues implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<MediaSettingsValues> CREATOR = new Creator<MediaSettingsValues>() {
        @Override
        public MediaSettingsValues createFromParcel(Parcel in) {
            return new MediaSettingsValues(in);
        }

        @Override
        public MediaSettingsValues[] newArray(int size) {
            return new MediaSettingsValues[size];
        }
    };

    /**
     * Variable for balance value of settings
     */
    private int mBalance;
    /**
     * Variable for fade value of settings
     */
    private int mFade;
    /**
     * Variable for bass value of settings
     */
    private int mBass;
    /**
     * Variable for middle value of settings
     */
    private int mMiddle;
    /**
     * Variable for treble value of settings
     */
    private int mTreble;
    /**
     * Variable for surround sound value of settings
     */
    private int mSurroundSoundStatus;
    /**
     * Variable for speed adjusted volume value of settings
     */
    private int mSpeedAdjVol;
    /**
     * Variable for loudness value of settings
     */
    private int mLoudness;
    /**
     * Variable for aux volume value of settings
     */
    private int mAuxVolume;
    /**
     * Variable for autoOnRadio value of settings
     */
    private int mAutoOnRadio;
    /**
     * Variable for auto play value of settings
     */
    private int mAutoPlay;
    /**
     * Variable for radio off with door value of settings
     */
    private int mRadioOffWithDoor;
    /**
     * Variable for balance pixel value of settings
     */
    private float mBalancePixelPosition;
    /**
     * Variable for fade pixel value of settings
     */
    private float mFadePixelPosition;
    /**
     * Variable for volume adjustment entertainment value of settings
     */
    private int mVolumeAdjustmentEntertainment;
    /**
     * Variable for volume adjustment ringtone value of settings
     */
    private int mVolumeAdjustmentRingtone;
    /**
     * Variable for volume adjustment phone value of settings
     */
    private int mVolumeAdjustmentPhone;
    /**
     * Variable for volume adjustment navigation value of settings
     */
    private int mVolumeAdjustmentNavigation;
    /**
     * Variable for volume adjustment voice recognition value of settings
     */
    private int mVolumeAdjustmentVoiceRecognition;

    /**
     * Variable for surround sound available status.
     */
    private boolean mIsSurroundSoundAvailable;

    /**
     * @brief Empty constructor for this class.
     */
    public MediaSettingsValues() {
        //Empty constructor
    }

    /**
     * @brief Constructor for parcel class
     * @param in : parcel object
     */
    public MediaSettingsValues(Parcel in) {
        readFromParcel(in);
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation.
     * @return int : A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method to flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *              May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        if (dest != null) {
            dest.writeInt(mBalance);
            dest.writeInt(mFade);
            dest.writeInt(mBass);
            dest.writeInt(mMiddle);
            dest.writeInt(mTreble);
            dest.writeInt(mSurroundSoundStatus);
            dest.writeInt(mSpeedAdjVol);
            dest.writeInt(mLoudness);
            dest.writeInt(mAuxVolume);
            dest.writeInt(mAutoOnRadio);
            dest.writeInt(mAutoPlay);
            dest.writeInt(mRadioOffWithDoor);
            dest.writeFloat(mBalancePixelPosition);
            dest.writeFloat(mFadePixelPosition);
            dest.writeInt(mVolumeAdjustmentEntertainment);
            dest.writeInt(mVolumeAdjustmentRingtone);
            dest.writeInt(mVolumeAdjustmentPhone);
            dest.writeInt(mVolumeAdjustmentNavigation);
            dest.writeInt(mVolumeAdjustmentVoiceRecognition);
            dest.writeByte((byte) (mIsSurroundSoundAvailable ? 1 : 0));
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object dest is null");
        }
    }

    /**
     * @brief Method for read from parcel class.
     * @param in : parcel object.
     */
    public void readFromParcel(Parcel in) {
        if (in != null) {
            mBalance = in.readInt();
            mFade = in.readInt();
            mBass = in.readInt();
            mMiddle = in.readInt();
            mTreble = in.readInt();
            mSurroundSoundStatus = in.readInt();
            mSpeedAdjVol = in.readInt();
            mLoudness = in.readInt();
            mAuxVolume = in.readInt();
            mAutoOnRadio = in.readInt();
            mAutoPlay = in.readInt();
            mRadioOffWithDoor = in.readInt();
            mBalancePixelPosition = in.readFloat();
            mFadePixelPosition = in.readFloat();
            mVolumeAdjustmentEntertainment = in.readInt();
            mVolumeAdjustmentRingtone = in.readInt();
            mVolumeAdjustmentPhone = in.readInt();
            mVolumeAdjustmentNavigation = in.readInt();
            mVolumeAdjustmentVoiceRecognition = in.readInt();
            mIsSurroundSoundAvailable = in.readByte() != 0;
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object in is null");
        }
    }

    /**
     * @brief Method to get balance
     * @return int : Balance value
     */
    public int getBalance() {
        return mBalance;
    }

    /**
     * @brief Method to set balance value
     * @param balance : Balance value to be set
     */
    public void setBalance(int balance) {
        mBalance = balance;
    }

    /**
     * @brief Method to get fade value.
     * @return int : fade value
     */
    public int getFade() {
        return mFade;
    }

    /**
     * @brief Method to set fade value.
     * @param fade : fade value
     */
    public void setFade(int fade) {
        mFade = fade;
    }

    /**
     * @brief Method to get bass value.
     * @return int : bass value
     */
    public int getBass() {
        return mBass;
    }

    /**
     * @brief Method to set bass value
     * @param bass : bass value to be set
     */
    public void setBass(int bass) {
        mBass = bass;
    }

    /**
     * @brief Method to get middle value.
     * @return int : middle value
     */
    public int getMiddle() {
        return mMiddle;
    }

    /**
     * @brief Method to set middle value
     * @param middle : middle value to be set
     */
    public void setMiddle(int middle) {
        mMiddle = middle;
    }

    /**
     * @brief Method to get treble value.
     * @return int : treble value
     */
    public int getTreble() {
        return mTreble;
    }

    /**
     * @brief Method to set treble value
     * @param treble : treble value to be set
     */
    public void setTreble(int treble) {
        mTreble = treble;
    }

    /**
     * @brief Method to get surround status
     * @return int : Surround status
     */
    public int getSurroundSound() {
        return mSurroundSoundStatus;
    }

    /**
     * @brief Method to set surround status
     * @param surroundSound : Surround status
     */
    public void setSurroundSound(int surroundSound) {
        mSurroundSoundStatus = surroundSound;
    }

    /**
     * @brief Method to get speed adjusted volume
     * @return int : Speed adjusted volume
     */
    public int getSpeedAdjVol() {
        return mSpeedAdjVol;
    }

    /**
     * @brief Method to set speed adjusted volume
     * @param speedAdjVol : Speed adjusted volume
     */
    public void setSpeedAdjVol(int speedAdjVol) {
        mSpeedAdjVol = speedAdjVol;
    }

    /**
     * @brief Method to get loudness value.
     * @return int : loudness value
     */
    public int getLoudness() {
        return mLoudness;
    }

    /**
     * @brief Method to set loudness value
     * @param loudness : loudness value to be set
     */
    public void setLoudness(int loudness) {
        mLoudness = loudness;
    }

    /**
     * @brief Method to get aux volume value.
     * @return int : aux volume value
     */
    public int getAuxVolume() {
        return mAuxVolume;
    }

    /**
     * @brief Method to set aux volume value
     * @param auxVolume : aux volume value to be set
     */
    public void setAuxVolume(int auxVolume) {
        mAuxVolume = auxVolume;
    }

    /**
     * @brief Method to get auto on radio value.
     * @return int : auto on radio value
     */
    public int getAutoOnRadio() {
        return mAutoOnRadio;
    }

    /**
     * @brief Method to set autoOnRadio value
     * @param autoOnRadio : autoOnRadio value to be set
     */
    public void setAutoOnRadio(int autoOnRadio) {
        mAutoOnRadio = autoOnRadio;
    }

    /**
     * @brief Method to get auto play value.
     * @return int : auto play value
     */
    public int getAutoPlay() {
        return mAutoPlay;
    }

    /**
     * @brief Method to set autoPlay value
     * @param autoPlay : autoPlay value to be set
     */
    public void setAutoPlay(int autoPlay) {
        mAutoPlay = autoPlay;
    }

    /**
     * @brief Method to get radio off with door value.
     * @return int : radio off with door value
     */
    public int getRadioOffWithDoor() {
        return mRadioOffWithDoor;
    }

    /**
     * @brief Method to set mRadioOffWithDoor value
     * @param radioOffWithDoor : radioOffWithDoor value to be set
     */
    public void setRadioOffWithDoor(int radioOffWithDoor) {
        mRadioOffWithDoor = radioOffWithDoor;
    }

    /**
     * @brief Method to get balance pixel position value.
     * @return float : balance pixel position value
     */
    public float getBalancePixelPosition() {
        return mBalancePixelPosition;
    }

    /**
     * @brief Method to set balancePixelPosition value
     * @param balancePixelPosition : balancePixelPosition value to be set
     */
    public void setBalancePixelPosition(float balancePixelPosition) {
        mBalancePixelPosition = balancePixelPosition;
    }

    /**
     * @brief Method to get fade pixel position value.
     * @return float : fade pixel position value
     */
    public float getFadePixelPosition() {
        return mFadePixelPosition;
    }

    /**
     * @brief Method to set fadePixelPosition value
     * @param fadePixelPosition : fadePixelPosition value to be set
     */
    public void setFadePixelPosition(float fadePixelPosition) {
        mFadePixelPosition = fadePixelPosition;
    }

    /**
     * @brief Method to get Volume Adjustment Ringtone.
     * @return int : Volume Adjustment Ringtone value
     */
    public int getVolumeAdjustmentRingtone() {
        return mVolumeAdjustmentRingtone;
    }

    /**
     * @brief Method to set Volume Adjustment Ringtone
     * @param volumeValue : volume value to be set
     */
    public void setVolumeAdjustmentRingtone(int volumeValue) {
        mVolumeAdjustmentRingtone = volumeValue;
    }

    /**
     * @brief Method to get Volume Adjustment Entertainment.
     * @return int : Volume Adjustment Entertainment value
     */
    public int getVolumeAdjustmentEntertainment() {
        return mVolumeAdjustmentEntertainment;
    }

    /**
     * @brief Method to set Volume Adjustment Entertainment
     * @param volumeValue : volume value to be set
     */
    public void setVolumeAdjustmentEntertainment(int volumeValue) {
        mVolumeAdjustmentEntertainment = volumeValue;
    }

    /**
     * @brief Method to get Volume Adjustment Phone.
     * @return int : Volume Adjustment Phone value
     */
    public int getVolumeAdjustmentPhone() {
        return mVolumeAdjustmentPhone;
    }

    /**
     * @brief Method to set Volume Adjustment Phone
     * @param volumeValue : volume value to be set
     */
    public void setVolumeAdjustmentPhone(int volumeValue) {
        mVolumeAdjustmentPhone = volumeValue;
    }

    /**
     * @brief Method to get Volume Adjustment Navigation.
     * @return int : Volume Adjustment Navigation value
     */
    public int getVolumeAdjustmentNavigation() {
        return mVolumeAdjustmentNavigation;
    }

    /**
     * @brief Method to set Volume Adjustment Navigation
     * @param volumeValue : volume value to be set
     */
    public void setVolumeAdjustmentNavigation(int volumeValue) {
        mVolumeAdjustmentNavigation = volumeValue;
    }

    /**
     * @brief Method to get Volume Adjustment VoiceRecognition.
     * @return int : Volume Adjustment VoiceRecognition value
     */
    public int getVolumeAdjustmentVoiceRecognition() {
        return mVolumeAdjustmentVoiceRecognition;
    }

    /**
     * @brief Method to set Volume Adjustment VoiceRecognition
     * @param volumeValue : volume value to be set
     */
    public void setVolumeAdjustmentVoiceRecognition(int volumeValue) {
        mVolumeAdjustmentVoiceRecognition = volumeValue;
    }

    /**
     * @brief Method to get surround sound available status value.
     * @return boolean : Surround sound available status value.
     */
    public boolean getSurroundSoundAvailableValue() {
        return mIsSurroundSoundAvailable;
    }

    /**
     * @brief Method to set Volume Adjustment VoiceRecognition
     * @param surroundSoundAvailableValue : Surround sound available status.
     */
    public void setSurroundSoundAvailableValue(boolean surroundSoundAvailableValue) {
        this.mIsSurroundSoundAvailable = surroundSoundAvailableValue;
    }
}