/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.statusbarwindows;

import android.view.ViewGroup;

/**
 * Created by artur.menchenko@globallogic.com on 3/4/19.
 */
public interface MeaaStatusBarWindow {

    void onStart(ViewGroup parent, OnCompleteCallback c);

    void onTerminate();

    interface OnCompleteCallback {
        void complete();
    }
}
