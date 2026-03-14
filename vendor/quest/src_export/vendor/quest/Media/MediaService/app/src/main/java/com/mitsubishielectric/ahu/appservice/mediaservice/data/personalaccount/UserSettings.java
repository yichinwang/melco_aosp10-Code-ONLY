/**
 * @file        UserSettings.java
 * @brief       UserSettings defines entity and columns of DB related to settings
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lincy Babu
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_AUTO_PLAY_KEY;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_AUX_VOL_KEY;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_BALANCE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_BAL_PIXEL_POS;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_BASS;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_FADE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_FADE_PIXEL_POS;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_LOUDNESS;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_MIDDLE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_SPEED_ADJ_VOL_KEY;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_SURR_SOUND_KEY;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_TREBLE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_VOL_ADJUST_MEDIA;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_VOL_ADJUST_NAVI;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_VOL_ADJUST_PHONE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_VOL_ADJUST_RING;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SETTINGS_VOL_ADJUST_VR;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * @brief UserSettings defines columns related to DB
 */
public class UserSettings {

    /**
     * Constant to indicate default value
     */
    private static final int DEFAULT_VALUE = 0;

    /**
     * Member variable for Balance
     */
    protected int mBalance;

    /**
     * Member variable for Fade
     */
    protected int mFade;

    /**
     * Member variable for Bass
     */
    protected int mBass;

    /**
     * Member variable for Middle
     */
    protected int mMiddle;

    /**
     * Member variable for Treble
     */
    protected int mTreble;

    /**
     * Member variable for SurroundSoundStatus
     */
    protected int mSurroundSoundStatus;

    /**
     * Member variable for SpeedAdjustedVolume
     */
    protected int mSpeedAdjVolume;

    /**
     * Member variable for Loudness
     */
    protected int mLoudness;

    /**
     * Member variable for AuxVolumeOffset
     */
    protected int mAuxVolume;

    /**
     * Member variable for AutoOnRadio
     */
    protected int mAutoOnRadio;

    /**
     * Member variable for AutoPlay
     */
    protected int mAutoPlay;

    /**
     * Member variable for RadioOffWithDoor
     */
    protected int mRadioOffWithDoor;

    /**
     * Member variable for BalancePixelPosition
     */
    protected float mBalancePixelPosition;

    /**
     * Member variable for FadePixelPosition
     */
    protected float mFadePixelPosition;

    /**
     * Member variable for Volume Adjustment Media
     */
    protected int mVolumeAdjustmentMedia;

    /**
     * Member variable for Volume Adjustment Phone
     */
    protected int mVolumeAdjustmentPhone;

    /**
     * Member variable for Volume Adjustment Navigation
     */
    protected int mVolumeAdjustmentNavigation;

    /**
     * Member variable for Volume Adjustment Voice Recognition
     */
    protected int mVolumeAdjustmentVoiceRecognition;

    /**
     * Member variable for Volume Adjustment Voice Recognition
     */
    protected int mVolumeAdjustmentRingTone;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief public constructor for UserSettings
     */
    public UserSettings() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        clear();
    }

    /**
     * @brief public constructor for UserSettings
     */
    public UserSettings(String settings) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        clear();
        try {
            JSONObject json = new JSONObject(settings);
            setBalance(convertStringToInt(json.opt(SETTINGS_BALANCE), DEFAULT_VALUE));
            setFade(convertStringToInt(json.opt(SETTINGS_FADE), DEFAULT_VALUE));
            setBalancePixelPosition(convertStringToFloat(json.opt(SETTINGS_BAL_PIXEL_POS), DEFAULT_VALUE));
            setFadePixelPosition(convertStringToFloat(json.opt(SETTINGS_FADE_PIXEL_POS), DEFAULT_VALUE));
            setBass(convertStringToInt(json.opt(SETTINGS_BASS), DEFAULT_VALUE));
            setMiddle(convertStringToInt(json.opt(SETTINGS_MIDDLE), DEFAULT_VALUE));
            setTreble(convertStringToInt(json.opt(SETTINGS_TREBLE), DEFAULT_VALUE));
            setSpeedAdjVol(convertStringToInt(json.opt(SETTINGS_SPEED_ADJ_VOL_KEY),
                    Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE));
            setSurroundSound(convertStringToInt(json.opt(SETTINGS_SURR_SOUND_KEY),
                    Constants.SettingsStatus.SETTINGS_STATUS_ON));
            setAuxVolume(convertStringToInt(json.opt(SETTINGS_AUX_VOL_KEY), DEFAULT_VALUE));
            setAutoPlay(convertStringToInt(json.opt(SETTINGS_AUTO_PLAY_KEY),
                    Constants.SettingsStatus.SETTINGS_STATUS_OFF));
            setLoudness(convertStringToInt(json.opt(SETTINGS_LOUDNESS),
                    Constants.LoudnessStatus.LOUDNESS_SETTING_OFF));
            setVolumeAdjustmentMedia(convertStringToInt(json.opt(SETTINGS_VOL_ADJUST_MEDIA),
                    Constants.VolumeAdjustment.VOLUME_ADJUSTEMENT_DEFAULT_MEDIA));
            setVolumeAdjustmentPhone(convertStringToInt(json.opt(SETTINGS_VOL_ADJUST_PHONE),
                    Constants.VolumeAdjustment.VOLUME_ADJUSTEMENT_DEFAULT_OTHER));
            setVolumeAdjustmentNavigation(convertStringToInt(json.opt(SETTINGS_VOL_ADJUST_NAVI),
                    Constants.VolumeAdjustment.VOLUME_ADJUSTEMENT_DEFAULT_OTHER));
            setVolumeAdjustmentVoiceRecognition(convertStringToInt(json.opt(SETTINGS_VOL_ADJUST_VR),
                    Constants.VolumeAdjustment.VOLUME_ADJUSTEMENT_DEFAULT_OTHER));
            setVolumeAdjustmentRingTone((int) json.get(SETTINGS_VOL_ADJUST_RING));

        } catch (JSONException e) {
            TraceLog.exceptionLog(TAG, e);
        }
    }

    /**
     * @brief Method to convert data to string
     */
    public String toString() {
        JSONObject json = new JSONObject();
        try {
            json.put(SETTINGS_BALANCE, getBalance());
            json.put(SETTINGS_FADE, getFade());
            json.put(SETTINGS_BAL_PIXEL_POS, getBalancePixelPosition());
            json.put(SETTINGS_FADE_PIXEL_POS, getFadePixelPosition());
            json.put(SETTINGS_BASS, getBass());
            json.put(SETTINGS_MIDDLE, getMiddle());
            json.put(SETTINGS_TREBLE, getTreble());
            json.put(SETTINGS_SPEED_ADJ_VOL_KEY, getSpeedAdjVol());
            json.put(SETTINGS_SURR_SOUND_KEY, getSurroundSound());
            json.put(SETTINGS_AUX_VOL_KEY, getAuxVolume());
            json.put(SETTINGS_AUTO_PLAY_KEY, getAutoPlay());
            json.put(SETTINGS_LOUDNESS, getLoudness());
            json.put(SETTINGS_VOL_ADJUST_MEDIA, getVolumeAdjustmentMedia());
            json.put(SETTINGS_VOL_ADJUST_PHONE, getVolumeAdjustmentPhone());
            json.put(SETTINGS_VOL_ADJUST_NAVI, getVolumeAdjustmentNavigation());
            json.put(SETTINGS_VOL_ADJUST_VR, getVolumeAdjustmentVoiceRecognition());
            json.put(SETTINGS_VOL_ADJUST_RING, getVolumeAdjustmentRingTone());

        } catch (JSONException e) {
            TraceLog.exceptionLog(TAG, e);
        }
        return json.toString();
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
    public final void setBalance(int balance) {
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
     * @param fade : fade value to be set
     */
    public final void setFade(int fade) {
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
    public final void setBass(int bass) {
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
    public final void setMiddle(int middle) {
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
    public final void setTreble(int treble) {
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
     * @param surroundSound : Surround status to be set
     */
    public final void setSurroundSound(int surroundSound) {
        mSurroundSoundStatus = surroundSound;
    }

    /**
     * @brief Method to get speed adjusted volume
     * @return int : Speed adjusted volume
     */
    public int getSpeedAdjVol() {
        return mSpeedAdjVolume;
    }

    /**
     * @brief Method to set speed adjusted volume
     * @param speedAdjVol : Speed adjusted volume to be set
     */
    public final void setSpeedAdjVol(int speedAdjVol) {
        mSpeedAdjVolume = speedAdjVol;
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
    public final void setLoudness(int loudness) {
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
    public final void setAuxVolume(int auxVolume) {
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
    public final void setAutoPlay(int autoPlay) {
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
    public final void setBalancePixelPosition(float balancePixelPosition) {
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
    public final void setFadePixelPosition(float fadePixelPosition) {
        mFadePixelPosition = fadePixelPosition;
    }

    /**
     * @brief Method to get Volume Adjustment Media value.
     * @return int : Volume Adjustment Media value
     */
    public int getVolumeAdjustmentMedia() {
        return mVolumeAdjustmentMedia;
    }

    /**
     * @brief Method to set volumeAdjustmentMedia value
     * @param volumeAdjustmentMedia : volumeAdjustmentMedia value to be set
     */
    public final void setVolumeAdjustmentMedia(int volumeAdjustmentMedia) {
        mVolumeAdjustmentMedia = volumeAdjustmentMedia;
    }

    /**
     * @brief Method to get Volume Adjustment Phone value.
     * @return int : Volume Adjustment Phone value
     */
    public int getVolumeAdjustmentPhone() {
        return mVolumeAdjustmentPhone;
    }

    /**
     * @brief Method to set volumeAdjustmentPhone value
     * @param volumeAdjustmentPhone : volumeAdjustmentPhone value to be set
     */
    public final void setVolumeAdjustmentPhone(int volumeAdjustmentPhone) {
        mVolumeAdjustmentPhone = volumeAdjustmentPhone;
    }

    /**
     * @brief Method to get Volume Adjustment Navigation value.
     * @return int : Volume Adjustment Navigation value
     */
    public int getVolumeAdjustmentNavigation() {
        return mVolumeAdjustmentNavigation;
    }

    /**
     * @brief Method to set volumeAdjustmentNavigation value
     * @param volumeAdjustmentNavigation : volumeAdjustmentNavigation value to be set
     */
    public final void setVolumeAdjustmentNavigation(int volumeAdjustmentNavigation) {
        mVolumeAdjustmentNavigation = volumeAdjustmentNavigation;
    }

    /**
     * @brief Method to get Volume Adjustment Voice Recognition value.
     * @return int : Volume Adjustment Voice Recognition value
     */
    public int getVolumeAdjustmentVoiceRecognition() {
        return mVolumeAdjustmentVoiceRecognition;
    }

    /**
     * @brief Method to set volumeAdjustmentVoiceRecognition value
     * @param volumeAdjustmentVoiceRecognition : volumeAdjustmentVoiceRecognition value to be set
     */
    public final void setVolumeAdjustmentVoiceRecognition(int volumeAdjustmentVoiceRecognition) {
        mVolumeAdjustmentVoiceRecognition = volumeAdjustmentVoiceRecognition;
    }

    /**
     * @brief Method to set volumeAdjustmentRingTone value
     * @param volumeAdjustmentRingTone : volumeAdjustmentRingTone value to be set
     */
    public final void setVolumeAdjustmentRingTone(int volumeAdjustmentRingTone) {
        mVolumeAdjustmentRingTone = volumeAdjustmentRingTone;
    }

    /**
     * @brief Method to get Volume Adjustment Ring Tone value.
     * @return int : Volume Adjustment Ring Tone value
     */
    public int getVolumeAdjustmentRingTone() {
        return mVolumeAdjustmentRingTone;
    }

    /**
     * @brief Method to clear the user settings data
     */
    private void clear() {
        TraceLog.entryLog();
        mSurroundSoundStatus = Constants.SettingsStatus.SETTINGS_STATUS_ON;
        mSpeedAdjVolume = Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE;
        mAutoPlay = Constants.SettingsStatus.SETTINGS_STATUS_OFF;
        mAutoOnRadio = Constants.SettingsStatus.SETTINGS_STATUS_ON;
        mLoudness = Constants.LoudnessStatus.LOUDNESS_SETTING_OFF;
        mBalance = DEFAULT_VALUE;
        mFade = DEFAULT_VALUE;
        mBass = DEFAULT_VALUE;
        mMiddle = DEFAULT_VALUE;
        mTreble = DEFAULT_VALUE;
        mAuxVolume = DEFAULT_VALUE;
        mRadioOffWithDoor = DEFAULT_VALUE;
        mBalancePixelPosition = DEFAULT_VALUE;
        mFadePixelPosition = DEFAULT_VALUE;
        mVolumeAdjustmentMedia = Constants.VolumeAdjustment.VOLUME_ADJUSTEMENT_DEFAULT_MEDIA;
        mVolumeAdjustmentPhone = Constants.VolumeAdjustment.VOLUME_ADJUSTEMENT_DEFAULT_OTHER;
        mVolumeAdjustmentNavigation = Constants.VolumeAdjustment.VOLUME_ADJUSTEMENT_DEFAULT_OTHER;
        mVolumeAdjustmentVoiceRecognition = Constants.VolumeAdjustment.VOLUME_ADJUSTEMENT_DEFAULT_OTHER;
        mVolumeAdjustmentRingTone = Constants.VolumeAdjustment.VOLUME_ADJUSTEMENT_DEFAULT_OTHER;
        VehicleConfig vehicleConfig = MediaConfigManager.getInstance().getVehicleConfiguration();
        if (vehicleConfig != null) {
            int marketArea = vehicleConfig.getMarketArea();
            if (marketArea == Constants.MarketArea.NAFTA) {
                mSpeedAdjVolume = Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF;
            }
            TraceLog.log(Log.INFO, TAG, "vehicleConfig MarketArea :" + marketArea);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PA_MGR_VEHICLE_MARKET_AREA, marketArea);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager onConnected mMediaBrowser");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to convert String to integer.
     * @param object : JSON object retrieved.
     * @param defaultValue : default value to be set.
     * @return int : returning converted integer value.
     */
    private int convertStringToInt(Object object, int defaultValue) {
        TraceLog.entryLog();
        int integer = defaultValue;
        if (object != null) {
            String string = object.toString();
            String regex = "[-+]?\\d+";
            if (string != null && string.matches(regex)) {
                integer = Integer.parseInt(string);
            } else {
                TraceLog.log(Log.WARN, TAG, "convertStringToInt String regression not matching");
            }
            TraceLog.log(Log.INFO, TAG, "string : " + string + " integer : "
                    + integer + " defaultValue : " + defaultValue);
        } else {
            TraceLog.log(Log.WARN, TAG, "convertStringToFloat JSON object is null");
        }
        TraceLog.exitLog();
        return integer;
    }

    /**
     * @brief Method to convert String to float.
     * @param object : JSON object retrieved.
     * @param defaultValue : default value to be set.
     * @return float : returning converted float value.
     */
    private float convertStringToFloat(Object object, float defaultValue) {
        TraceLog.entryLog();
        float floatIndex = defaultValue;
        if (object != null) {
            String string = object.toString();
            String regex = "[-+]?\\d+(\\.)?(\\d+)?";
            if (string != null && string.matches(regex)) {
                floatIndex = Float.parseFloat(string);
            } else {
                TraceLog.log(Log.WARN, TAG, "convertStringToFloat String regression not matching");
            }
            TraceLog.log(Log.INFO, TAG, "string : " + string + " floatIndex : "
                    + floatIndex + " defaultValue : " + defaultValue);
        } else {
            TraceLog.log(Log.WARN, TAG, "convertStringToFloat JSON object is null");
        }
        TraceLog.exitLog();
        return floatIndex;
    }
}