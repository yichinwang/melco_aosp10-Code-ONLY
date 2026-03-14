/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.overscroll;

import android.view.MotionEvent;

/**
 * Interface of decorator-state delegation classes. Defines states as handles of two fundamental
 * touch events: actual movement, up/cancel.
 */
/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 22.05.20
 */
interface DecoratorState {

    boolean handleMoveTouchEvent(MotionEvent event);

    boolean handleUpOrCancelTouchEvent(MotionEvent event);

    void handleEntryTransition(DecoratorState fromState);
}

