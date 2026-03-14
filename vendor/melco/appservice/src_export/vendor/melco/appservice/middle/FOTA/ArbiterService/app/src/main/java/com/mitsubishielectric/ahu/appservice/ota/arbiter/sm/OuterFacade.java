/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.arbiter.sm;

import android.content.Context;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.install.InstallationController;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.ism.ISMController;

public class OuterFacade {
    private Initializer mInitializer;

    private ISMController mIsmController;
    private USBController mUSBController;
    private InstallationController mInstallationController;

    public OuterFacade(Context context, ArbiterAbstractSM stateMachine) {
        mInitializer = new Initializer(context, stateMachine);
    }

    public Initializer getInitializer() {
        return mInitializer;
    }


    public ISMController getIsmController() {
        getInitializer().initIsmControllerIfNeeded();
        return mIsmController;
    }

    public USBController getUSBontroller() {
        getInitializer().initUSBListenersControllerIfNeeded();
        return mUSBController;
    }

    public InstallationController getInstallationController() {
        getInitializer().initInstallationControllerIfNeeded();
        return mInstallationController;
    }


    public class Initializer {
        private Context mContext;
        private ArbiterAbstractSM mArbiterStateMachine;

        Initializer(Context context, ArbiterAbstractSM stateMachine) {
            mContext = context;
            mArbiterStateMachine = stateMachine;
        }

        public Initializer initUSBListenersControllerIfNeeded() {
            if (mUSBController == null) {
                mUSBController = new USBController(mContext, mArbiterStateMachine);
            }
            return this;
        }

        public Initializer initInstallationControllerIfNeeded() {
            if (mInstallationController == null) {
                mInstallationController = new InstallationController(mArbiterStateMachine);
            }
            return this;
        }

        public Initializer initIsmControllerIfNeeded() {
            if (mIsmController == null) {
                mIsmController = new ISMController(mArbiterStateMachine);
                mIsmController.connectToISM(mContext);
            }
            return this;
        }
    }
}
