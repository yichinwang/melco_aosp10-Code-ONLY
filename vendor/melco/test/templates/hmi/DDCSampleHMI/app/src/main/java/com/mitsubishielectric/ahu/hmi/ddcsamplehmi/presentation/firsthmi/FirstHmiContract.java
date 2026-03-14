/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ddcsamplehmi.presentation.firsthmi;


public interface FirstHmiContract {

    interface View<T extends Presenter> {

        /**
         * Function to set Presenter instance to view.
         * @param presenter Presenter instance
         */
        void setPresenter(T presenter);

        /**
         * This function will be called when the DriverDistraction state change
         * @param isEnabled Enabled or Disabled status for Type1 Button
         */
        void setEnabledButtonType1(final boolean isEnabled);

        /**
         * This function will be called when the DriverDistraction state change
         * @param isEnabled Enabled or Disabled status for Type2 Button
         */
        void setEnabledButtonType2(final boolean isEnabled);

        /**
         * This function returns whether Fragment is added to the screen or not
         * @return Whether fragment is added to the Screen
         */
        boolean isActive();
    }

    interface Presenter {

        /**
         * This function will be called when the Type1 Button is clicked by the user
         */
        void buttonType1Task();

        /**
         * This function will be called when the Type2 Button is clicked by the user
         */
        void buttonType2Task();

        /**
         * This function will be called to unsubscribe the callback registered
         */
        void unsubscribeTask();

    }
}
