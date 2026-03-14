/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.eiksamplehmi.firsthmi;


public interface FirstHmiContract {

    interface View<T extends Presenter> {

        /**
         * Function to set Presenter instance to view.
         * @param presenter Presenter instance
         */
        void setPresenter(T presenter);

        /**
         * This function will be called when the BROWSE_ENTER pressed
         * @param action The action occurred
         */
        void setBrowseEnterAction(final String action);


        /**
         * This function returns whether Fragment is added to the screen or not
         * @return Whether fragment is added to the Screen
         */
        boolean isActive();
    }

    interface Presenter {

        /**
         * This function will be called to register the BROWSE_ENTER key events
         */
        void registerBrowseEnterTask();

    }
}
