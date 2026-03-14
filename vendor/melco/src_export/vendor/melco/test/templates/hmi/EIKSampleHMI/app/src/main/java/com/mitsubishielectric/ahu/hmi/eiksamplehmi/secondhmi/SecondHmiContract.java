/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.eiksamplehmi.secondhmi;



public interface SecondHmiContract {

    interface View<T extends Presenter> {

        /**
         * Function to set Presenter instance to view.
         * @param presenter Presenter instance
         */
        void setPresenter(T presenter);

        /**
         * This function will be called when the TUNE_SCROLL pressed
         * @param value The value received
         */
        void setTuneScrollValue(final int value);


        /**
         * This function returns whether Fragment is added to the screen or not
         * @return Whether fragment is added to the Screen
         */
        boolean isActive();
    }

    interface Presenter {

        /**
         * This function will be called to register the TUNE_SCROLL event
         */
        void registerTuneScrollTask();

    }
}
