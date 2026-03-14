/**
 * @file        PersonalAccountAudioModeManager.java
 * @brief       This class interacts with audio mode manager.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ddcontrols;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This class interacts with audio mode manager
 */
public class PersonalAccountAudioModeManager {

    /**
     * Member variable to store static instance of DriverDistractionManager.
     */
    private static PersonalAccountAudioModeManager sPersonalAccountAudioModeManager = null;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * @breif Default constructor
     */
    private PersonalAccountAudioModeManager() {
    }

    /**
     * @brief Method to get instance of PersonalAccountAudioModeManager class.
     *
     * @return PersonalAccountAudioModeManager : Instance of PersonalAccountAudioModeManager class.
     */
    public static PersonalAccountAudioModeManager getInstance() {
        if (sPersonalAccountAudioModeManager == null) {
            sPersonalAccountAudioModeManager = new PersonalAccountAudioModeManager();
        }
        return sPersonalAccountAudioModeManager;
    }

    /**
     * @brief Method is called for playing bonk tone for driver distraction.
     */
    public void playBonkTone() {
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_AUDIO_MNGR_PLAY_BONK_ENTRY);
        AudioModeManager audioModeManager = AudioModeManager.getInstance();
        audioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_AUDIO_MNGR_PLAY_BONK_EXIT);
    }

    /**
     * @brief This method request to play confirm tone after a key press.
     */
    public void playKeyPressTone() {
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_AUDIO_MNGR_PLAY_BONK_ENTRY);
        AudioModeManager audioModeManager = AudioModeManager.getInstance();
        audioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_1);
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_AUDIO_MNGR_PLAY_BONK_EXIT);
    }
}
