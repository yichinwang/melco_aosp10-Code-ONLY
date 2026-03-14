/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ammsamplehmi.presentation.asphmi;

public interface AspHmiContract {

    interface View<T extends Presenter> {
        void setPresenter(T presenter);

        boolean isActive();
        void setResultTextView(final String result);
        void setSampleRateTextView(final int sampleRate);
    }

    interface Presenter {
        void setSource(int id);
        void toggleAsp(boolean toggle);
        void setMicGain();
        void setMicMute();
        void setConfigData();
        void setMode();
        void enableAsp(boolean enable);
    }
}
