/**
 * @file ITouchToneListener.java
 * @brief ITouchToneListener class provides interface for touch tone listener.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Merly D.
 */

package com.mitsubishielectric.ahu.app.climate.common.components;

import android.view.View;

public interface ITouchToneListener {
    boolean onTouched(View view);
}
