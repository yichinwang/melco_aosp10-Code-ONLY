/**
 * @file        IPersonalAccountBaseModel.java
 * @brief       This Class provides Interface details of Profile Base Model Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;

/**
 * @brief This Class provides Interface details of Profile Base Model Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        ProfileBase Model Class.
 */
public interface IPersonalAccountBaseModel extends IPersonalAccountModelInterface<IPersonalAccountBaseModelNotify> {

    /**
     * @brief Interface to start initialize service.
     * @param appContext : Current app context.
     */
    void initializeService(Context appContext);

    /**
     * @brief Interface to return profile data while switching profile.
     * @param id : current switching id.
     * @return PersonalAccountData : return Personal account data instance
     */
    PersonalAccountData activeAccountSwitching(int id);

    /**
     * @brief Method used to get last active account.
     * @return PersonalAccountData : Instance of PersonalAccountData.
     */
    PersonalAccountData getLastActiveAccount();

    /**
     * @brief  Method used to un initialize the model.
     * @param context Application context
     */
    void unInitializeService(Context context);

    /**
     * @brief Method to get running status
     * @return int : Timer running status
     */
    int getTimerRunningStatus();

    /**
     * @brief Method to get restriction state
     * @param status : restriction state
     */
    void setRestrictionStatus(boolean status);

    /**
     * @brief Method to get last active profile screen
     * @return int : last active profile screen
     */
    int getLastActiveProfileScreen();

    /**
     * @brief Interface to set lastActiveProfileScreen id
     * @param lastActiveProfileScreen : Id of lastActiveProfileScreen
     */
    void setLastActiveProfileScreen(int lastActiveProfileScreen);

    /**
     * @brief Method to get top activity
     * @return String : Top activity name
     */
    String getTopActivity();

    /**
     * @brief Method to play bonk tone.
     */
    void playBonkTone();

    boolean isServiceConnected();

    /**
     * @brief Method to clear context.
     */
    void nullifyActivityContext();
}
