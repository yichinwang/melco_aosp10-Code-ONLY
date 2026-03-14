/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeystabilitytestservice;

import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;

public class PressSubscribeTest extends Test {
    private final int mSubscribeCount = 2000;
    private KeyPriorityPair mKeyPriorityPair;

    private final IExternalInputKeyServiceListener mListener =
            new IExternalInputKeyServiceListener.Stub() {
                @Override
                public void onKeyCB(int key, int value, int priority) {}

                @Override
                public void onKeyShortPressCB(int key) {}

                @Override
                public void onKeyLongPressCB(int key) {}
            };

    public PressSubscribeTest(KeyPriorityPair keyPriorityPair) {
        mKeyPriorityPair = keyPriorityPair;
    }

    @Override
    public void run() {
        for (int i = 0; i < mSubscribeCount; ++i) {
            ExternalInputKeyManager.getInstance().subscribeKeyPress(mKeyPriorityPair, mListener);
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
            }
            ExternalInputKeyManager.getInstance()
                    .unsubscribeKeyPress(mKeyPriorityPair.getKeyCode(), mListener);
        }
    }
}
