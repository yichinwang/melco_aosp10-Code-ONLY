/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheftControl;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor.IAntitheftProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent.HmiEventListenerStub;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import java.util.Objects;

/** This class sets antitheft state after splash animation is finished */
public final class AntitheftControlProcessor extends HmiEventListenerStub
        implements IVehiclePowerServiceStateListener,
                IAntitheftProcessorListener,
                IHmiIntentListener {
    private final IAntitheftControlListener mListener;
    private boolean mAntitheftState;
    private boolean mIsHmiIntentSent;
    private boolean mProcessAntitheftState;

    public AntitheftControlProcessor(IAntitheftControlListener listener) {
        mListener =
                Objects.requireNonNull(listener, "SplashscreenControlProcessor: listener is null");
    }

    @Override
    public synchronized void splashScreenDisplayEnd() {
        if (mIsHmiIntentSent) {
            mListener.onAntitheftStateChanged(mAntitheftState);
            mProcessAntitheftState = true;
        }
    }

    @Override
    public synchronized void onFullHmiRequest() {
        mListener.onAntitheftStateChanged(mAntitheftState);
        mProcessAntitheftState = true;
    }

    @Override
    public synchronized void onAppStart() {}

    @Override
    public synchronized void onAppRestart() {
        mListener.onAntitheftStateChanged(false);
    }

    @Override
    public synchronized void onAppStop() {
        mListener.onAntitheftStateChanged(false);
    }

    @Override
    public synchronized void onAppResume() {
        mProcessAntitheftState = false;
    }

    @Override
    public synchronized void onAntitheftStateChanged(boolean antitheftState) {
        if (antitheftState != mAntitheftState) {
            mAntitheftState = antitheftState;
            if (mProcessAntitheftState) {
                mListener.onAntitheftStateChanged(mAntitheftState);
            }
        }
    }
}
