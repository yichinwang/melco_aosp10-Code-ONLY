/**
 * @file IRadioPlaybackControlModel.java
 * @brief Interface for radio playback control model
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link RadioPlaybackControlModelImpl}.
 */
public interface IRadioPlaybackControlModel extends IMediaBaseModel {
    /**
     * @brief Method to get current station info for radio.
     * @return StationInfo : object of StationInfo class.
     */
    @Override
    StationInfo getRadioStationInfo();

    /**
     * @brief Method to get current station info for radio.
     * @return StationInfo : object of StationInfo class.
     */
    StationInfo getCurrentStationInfo();

    /**
     * @brief Method to get next valid frequency on step.
     * @param direction : step next/previous station.
     * @param mode : seek mode either through frequency  or PI.
     * @param startFrequencyKhz : starting frequency from which step need to be start.
     * @param stepSize : value of rotary for next/previous directions
     */
    void step(int direction, int mode, int startFrequencyKhz, int stepSize);

    /**
     * @brief Method to tune to new frequency.
     * @param band : radio band.
     * @param frequency : frequency.
     */
    void tuneFrequency(int band, int frequency);

    /**
     * @brief Default method to request radio seek.
     * @param direction : seek next/previous station.
     * @param mode : seek mode.
     * @param isDirectTune : Identify whether tune scan from direct tune or not.
     */
    void tuneScan(int direction, int mode, boolean isDirectTune);

    /**
     * @brief Method to cancel fast seek.
     */
    void cancelTuneScan();

    /**
     * @brief  Default method to request radio seek
     * @param  direction : seek next/previous station
     * @param  mode : seek mode pi or frequency
     * @return int : status of seek api.
     */
    int seek(int direction, int mode);

    /**
     * @brief Method to stop fast seek.
     */
    void stopTuneScan();

    /**
     * @brief Method to set fast seek scroll status.
     * @param scrollStatus : fast seek scroll status.
     */
    void setFastSeekScrollStatus(boolean scrollStatus);

    /**
     * @brief Method to set the lowest preset index status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    void setLowestIndexPreset(boolean presetButtonPressStatus);

    /**
     * @brief Method to get the lowest preset index status.
     * @return boolean : Variable to set preset browse list press status.
     */
    boolean getLowestIndexPreset();

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    void playConfirmationTone(int toneType);

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : Variable to set preset button press status.
     */
    void setPresetButtonPressStatus(boolean presetButtonPressStatus);


    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *          seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int : returns the cancelSeek status.
     */
    int cancelSeek();

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *          seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    int stopSeek();

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    boolean getSeekProgress();

    /**
     * @brief  Method to set the seek progress.
     * @param  seekProgress : status of the seek progress.
     */
    void setSeekProgress(boolean seekProgress);

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the fast seek.
     */
    boolean getFastSeekProgress();

    /**
     * @brief  Method to set the seek progress.
     * @param  fastSeekProgress : status of the fast seek progress.
     */
    void setFastSeekProgress(boolean fastSeekProgress);

    /**
     * @brief  Method to set the preset bank as enabled or disabled.
     * @param  presetStatus : Status of the preset bank.
     */
    void setEnablePresetBank(boolean presetStatus);

    /**
     * @brief Method to set cancel fast seek.
     * @param cancelSeek : status of the fast seek (complete or not).
     */
    void setCancelSeek(boolean cancelSeek);

    /**
     * @brief  Method to get status of cancel fast seek.
     * @return boolean : status of the cancel fast seek.
     */
    boolean getCancelSeek();

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    void setTouchedPresetItemPosition(int position);

    /**
     * @brief Get the preset items from service.
     * @return List : Preset info list.
     */
    List<PresetInfo> getPresetList();

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    void setHighlightedIndex(int index);

    /**
     * @brief Method to get fast seek scroll status.
     * @return boolean : Status of fast seek scroll.
     */
    boolean getFastSeekScrollStatus();

    /**
     * @brief  Method used for getting the seek progress status.
     * @return boolean: Status of seek progress.
     */
    boolean getSeekProgressStatus();

    /**
     * @brief  Method used for getting the fast seek progress status.
     * @return boolean: Status of fast seek progress.
     */
    boolean getFastSeekProgressStatus();

    /**
     * @brief  Method used for skip next/previous station.
     * @param  direction     : Direction to which the seek wil be performed either next or previous
     * @param  startPosition : Position of current playings station
     * @param  skipSize      : Value of rotary for next/previous directions
     * @return int           : Skip station status.
     */
    int skipStation(int direction, int startPosition, int skipSize);

    /**
     * @brief  Method used to get current station index
     * @return int : Current station index
     */
    int getCurrentStationIndex();

    /**
     * @brief Method to filter station list.
     * @param band  : Radio band.
     * @return int  : Response value.
     */
    int clearFilteredStationList(int band);

    /**
     * @brief  Method used for getting the region configuration.
     * @return int: Returns the current region configured.
     */
    int getRegion();

    /**
     * @brief Method used to get Alternative Frequency from service.
     * @return int : Returns an integer value related to AF setting(ON/OFF).
     */
    int getAfStatus();

    /**
     * @brief This method is to set alternative frequency type
     * @param afStatus : Integer value representing alternative frequency type (ON/OFF)
     * @return int: Returns an integer value related to AF setting(ON/OFF)
     */
    int setAfType(int afStatus);

    /**
     * @brief  Method used to get current dab station index
     * @return int: Returns the current postion of station in DAB all station list
     */
    int getDabCurrentStationPosition();

    /**
     * @brief  Method to get alternative stations for the current broadcasting station
     * @return MetaInfo: Returns the alternative metaInfo for the current broadcasting station.
     */
    MetaInfo getLinkMetadataInfo();

    /**
     * @brief  Method to get the active button action.
     * @return int : Returns the active button action value.
     */
    int getActiveButtonAction();

    /**
     * Method to show KeySense Entertainment Mute Popup.
     */
    void showKeySenseEntertainmentMutePopup();
}
