/**
 * @file        ISiriusLiveSportsRecyclerRowView.java
 * @brief       This file contains the sub category presenter interface methods for recycler adapter class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmSubCategoryPresenterImpl;

/**
 * @brief This interface is for
 *        {@link SiriusxmSubCategoryPresenterImpl}.
 */
public interface ISiriusLiveSportsRecyclerRowView {

    /**
     * @brief Display the home team logo.
     * @param homeLogo : Home logo.
     * @param homeAbbreviation : Home  team Abbreviation.
     */
    void displayHomeLogoTrue(String homeLogo, String homeAbbreviation);

    /**
     * @brief For hiding the pdt container.
     */
    void hidePdtContainer();

    /**
     * @brief Display the home team Abbreviation.
     * @param homeAbbreviation : Home  team Abbreviation.
     */
    void displayHomeTeamAbvn(String homeAbbreviation);

    /**
     * @brief Display the away team Abbreviation.
     * @param awayAbbreviation : Away  team Abbreviation.
     */
    void displayAwayTeamAbvn(String awayAbbreviation);

    /**
     * @brief Display the away team logo.
     * @param visitorLogo : Away team logo.
     * @param visitorAbbreviation : Away team Abbreviation.
     */
    void displayAwayLogoTrue(String visitorLogo, String visitorAbbreviation);

    /**
     * @brief To play click tone.
     */
    void playTone();

    /**
     * @brief To play error click tone.
     */
    void playErrorTone();

    /**
     * @brief To set the color of final game state.
     */
    void setFinalColor();

    /**
     * @brief To set the color of in progress game state.
     */
    void setInProgressColor();

    /**
     * @brief To set the color of normal game state.
     */
    void setNormalColor();

    /**
     * @brief To hide the seperator view.
     */
    void hideView();

    /**
     * @brief To display the text for game state.
     * @param gameTime : Game time for the live game.
     */
    void displayPdt(String gameTime);

    /**
     * @brief For setting is contextual banner.
     * @param gameState : Game state of the channel.
     */
    void displayContextualBannerGameState(String gameState);

    /**
     * @brief For setting is contextual banner.
     * @param currentDivision : Game current division.
     */
    void displayContextualBannerCurrentDivision(String currentDivision);

    /**
     * @brief For setting home team score.
     * @param gameHomeScore : Score of the home team.
     */
    void displayHomeTeamScore(String gameHomeScore);

    /**
     * @brief For setting home team name.
     * @param gameHomeName : Name of the home team.
     */
    void displayHomeTeamName(String gameHomeName);

    /**
     * @brief For setting away team name.
     * @param gameAwayName : Name of the Away team.
     */
    void displayAwayTeamName(String gameAwayName);

    /**
     * @briedFor setting away team score.
     * @param gameVisitorScore : Score of the away team
     */
    void displayAwayTeamScore(String gameVisitorScore);

    /**
     * @brief For display Already playing channel Toast.
     */
    void showAlreadyPlayingChannel();

    /**
     * @brief Method for updating the signal state.
     * @param status : Visibility status - ie:Visible or not.
     * @param text : Banner text.
     * @param alpha : View alpha value.
     * @param drawable : Background color.
     */
    void updateSignalStatus(int status, String text, float alpha, int drawable);

    /**
     * @brief : Method to update the contextual banner of the channel list.
     * @param banner : Contextual banner text.
     * @param isSubscribed : Boolean value for is subscribe.
     * @param isFreeToAir : Boolean value for is Free to air.
     * @param isUpSell : Boolean value for is Upgrade to Listen.
     */
    void updateBannerView(String banner,
                          Boolean isSubscribed, Boolean isFreeToAir, Boolean isUpSell);
}
