/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeystabilitytestservice;

import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;

public class LongPressSubscribeTest extends Test {
    private final int mSubscribeCount = 2000;
    private int mKey;

    private final IExternalInputKeyServiceListener mListener =
            new IExternalInputKeyServiceListener.Stub() {
                @Override
                public void onKeyCB(int key, int value, int priority) {}

                @Override
                public void onKeyShortPressCB(int key) {}

                @Override
                public void onKeyLongPressCB(int key) {}
            };

    public LongPressSubscribeTest(int key) {
        mKey = key;
    }

    @Override
    public void run() {
        for (int i = 0; i < mSubscribeCount; ++i) {
            ExternalInputKeyManager.getInstance().subscribeKeyLongPress(mKey, mListener);
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
            }
            ExternalInputKeyManager.getInstance().unsubscribeKeyLongPress(mKey, mListener);
        }
    }
}
