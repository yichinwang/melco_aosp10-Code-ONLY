/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.popupsamplehmi.presentation.firsthmi;

public interface FirstHmiContract {

    interface View<T extends Presenter> {
        void setPresenter(T presenter);

	boolean isActive();
    }

    interface Presenter {
        void button1Task(String text);
    }
}
