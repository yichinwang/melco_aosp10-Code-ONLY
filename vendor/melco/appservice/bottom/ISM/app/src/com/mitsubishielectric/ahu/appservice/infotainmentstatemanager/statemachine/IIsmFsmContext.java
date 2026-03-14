/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

/** IIsmFsmContext - is an interface to a storage of disclaimer presence flag */
public interface IIsmFsmContext {
    /**
     * setDisclaimerShown - set whether disclaimer has been shown in early boot phase
     *
     * @param disclaimerShown - true if disclaimer has been shown, false otherwise
     */
    void setDisclaimerShown(boolean disclaimerShown);

    /**
     * getDisclaimerShown - return whether disclaimer has been shown in early boot phase
     *
     * @return true if disclaimer has been shown, false otherwise
     */
    boolean getDisclaimerShown();

    /**
     * setStartupAnimationShown - set whether animation has been shown in early boot phase
     *
     * @param animationShown - true if startup animation has been shown, false otherwise
     */
    void setStartupAnimationShown(boolean animationShown);

    /**
     * getStartupAnimationShown - return whether animation has been shown in early boot phase
     *
     * @return true if startup animation has been shown, false otherwise
     */
    boolean getStartupAnimationShown();

    /**
     * setSplashScreenDisplayEndNotificationReceived - set whether 'Splash Screen Display End'
     * notification has been received before APP_STOP
     *
     * @param splashScreenDisplayed - true if 'Splash Screen Display End' notification has been
     *     received, false otherwise
     */
    void setSplashScreenDisplayEndNotificationReceived(boolean splashScreenDisplayed);

    /**
     * getSplashScreenDisplayEndNotificationReceived - return whether 'Splash Screen Display End'
     * notification has been received before APP_STOP
     *
     * @return true if 'Splash Screen Display End' notification has been received, false otherwise
     */
    boolean getSplashScreenDisplayEndNotificationReceived();

    /**
     * setSystemStateIdle - set whether last system state notified to ISM is Idle
     *
     * @param systemStateIdle - true if current system state is Idle, false otherwise
     */
    void setSystemStateIdle(boolean systemStateIdle);

    /**
     * getSystemStateIdle - return whether last system state notified to ISM is Idle
     *
     * @return true if current system state is Idle, false otherwise
     */
    boolean getSystemStateIdle();

    /**
     * setUserStatus - set whether last User status notified to ISM is UserOn
     *
     * @param userStatus - true if current User status is UserOn, false otherwise
     */
    void setUserStatus(boolean userStatus);

    /**
     * getUserStatus - return whether last User status notified to ISM is UserOn
     *
     * @return true if current User status is UserOn, false otherwise
     */
    boolean getUserStatus();

    /**
     * setAntitheftStatus - set whether last Antitheft status notified to ISM is On
     *
     * @param antitheftStatus - true if current Antitheft status is On, false otherwise
     */
    void setAntitheftStatus(boolean antitheftStatus);

    /**
     * getAntitheftStatus - return whether last Antitheft status notified to ISM is On
     *
     * @return true if current Antitheft status is On, false otherwise
     */
    boolean getAntitheftStatus();

    /** setLkFinishProcessed - set that 'LkFinished' notification is processed */
    void setLkFinishProcessed();

    /**
     * getLkFinishProcessed - return whether 'LkFinished' notification was processed
     *
     * @return true if 'LkFinished' notification was processed, false otherwise
     */
    boolean getLkFinishProcessed();
}
