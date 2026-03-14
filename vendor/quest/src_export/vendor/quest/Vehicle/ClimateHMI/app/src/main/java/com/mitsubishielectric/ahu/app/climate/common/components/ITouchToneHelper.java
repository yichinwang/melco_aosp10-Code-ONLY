/**
 * @file ITouchToneHelper.java
 * @brief ITouchToneHelper class provides interface for touch tone.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Merly D.
 */

package com.mitsubishielectric.ahu.app.climate.common.components;

import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public interface ITouchToneHelper {
    default void disableDefaultSoundEffects(View view) {
        view.setSoundEffectsEnabled(false);
    }

    /**
     * @brief Method gets handleTouchTone.
     * @param view : View.
     * @param event  MotionEvent.
     * @param listener  ITouchToneListener.
     */
    default void handleTouchTone(View view, MotionEvent event, ITouchToneListener listener) {
        TraceLog.log(Log.INFO, "handleTouchTone", " called with: "
                + "[" + MotionEvent.actionToString(event.getAction()) + "]"
        );
        boolean handled = false;
        // Bypass here for touch-tone and call super.onTouchEvent for not changes previous flow.
        if (listener != null && MotionEvent.ACTION_DOWN == event.getAction()) {
            handled = listener.onTouched(view);
        }
        TraceLog.log(Log.INFO, "handleTouchTone", view.getClass().getSimpleName() + " handled = " + handled);
    }
}