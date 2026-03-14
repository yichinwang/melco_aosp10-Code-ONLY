/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.vcsamplehmi.presentation.hmi;

import android.os.Bundle;

public interface HmiContract {
    /**
     * View interface methods.
     * @param <T> presenter.
     */
    interface View<T extends Presenter> {
        void setPresenter(T presenter);

        boolean isActive();
        void setConfigValueEditText(final String result);
        void setConfigResultTextView(final int result);
    }

    /**
     * Presenter interface methods.
     */
    interface Presenter {
        void readConfig(String configName, int type, Bundle configValue);
    }
}
