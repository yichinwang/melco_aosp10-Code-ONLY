/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ddcsamplehmi.presentation.secondhmi;


public interface SecondHmiContract {

    interface View<T extends Presenter> {

        /**
         * Function to set Presenter instance to view.
         * @param presenter Presenter instance
         */
        void setPresenter(T presenter);

        /**
         * This function will be called when the DriverDistraction state change
         * @param isEnabled Enabled or Disabled status for Type3 Button
         */
        void setEnabledButtonType3(final boolean isEnabled);

        /**
         * This function will be called when the DriverDistraction state change
         * @param isEnabled Enabled or Disabled status for Type4 Button
         */
        void setEnabledButtonType4(final boolean isEnabled);

        /**
         * This function returns whether Fragment is added to the screen or not
         * @return Whether fragment is added to the Screen
         */
        boolean isActive();
    }

    interface Presenter {

        /**
         * This function will be called when the Type3 Button is clicked by the user
         */
        void buttonType3Task();

        /**
         * This function will be called when the Type4 Button is clicked by the user
         */
        void buttonType4Task();

        /**
         * This function will be called to unsubscribe the callback registered
         */
        void unsubscribeTask();
    }
}
