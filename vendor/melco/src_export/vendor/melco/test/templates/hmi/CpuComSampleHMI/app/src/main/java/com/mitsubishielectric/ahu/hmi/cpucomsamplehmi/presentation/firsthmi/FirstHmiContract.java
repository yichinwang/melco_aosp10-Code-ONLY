/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.cpucomsamplehmi.presentation.firsthmi;

public interface FirstHmiContract {

    interface View<T extends Presenter> {
        void setPresenter(T presenter);

        boolean isActive();
        void showTextView1(final String message);
    }

    interface Presenter {
        void button1Task();
        void button2Task();
    }
}
