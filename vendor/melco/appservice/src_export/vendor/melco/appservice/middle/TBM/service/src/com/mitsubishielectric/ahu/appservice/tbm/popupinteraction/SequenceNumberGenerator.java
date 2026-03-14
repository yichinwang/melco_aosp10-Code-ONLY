/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

/**
 * This class is responsible for generate unique sequence number for intents.
 * Should be in range [1 .. Integer.MAX_VALUE]
 */
public final class SequenceNumberGenerator implements ISequenceNumberGenerator {
     private int mCounter;
     private int mStartValue;

     public SequenceNumberGenerator(int startValue) {
         mCounter = startValue;
         mStartValue = startValue;
     }

    @Override
    public synchronized int getNextValue() {
        if ((mCounter >= Integer.MAX_VALUE) || (mCounter <= 0)) {
            mCounter = 0;
        }

        return ++mCounter;
    }

    public synchronized void reset() {
         mCounter = mStartValue;
    }
}
