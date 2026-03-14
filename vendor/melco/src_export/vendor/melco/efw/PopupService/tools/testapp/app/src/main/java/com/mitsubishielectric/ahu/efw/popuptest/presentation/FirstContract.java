/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popuptest.presentation;

public interface FirstContract {

    interface View<T extends Presenter> {
        void setPresenter(T presenter);

	boolean isActive();
    }

    interface Presenter {
        void button1Task(String text, boolean consumeOutsideTouches, boolean shade,
                         boolean cancelOnTouchOutside, int displayTime);
    }
}
