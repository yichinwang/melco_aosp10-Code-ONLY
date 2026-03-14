/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition;

import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition.storage.IIgnitionCountStorage;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class IgnitionCounterTest {

    private static final int IGNITION_COUNT_INITIAL_VALUE = 0;

    class VehicleConfigAdapterMock implements IIgnitionCountStorage {

        public int mIgnitionCount = IGNITION_COUNT_INITIAL_VALUE;

        @Override
        public int readIgnitionCount() {
            return mIgnitionCount;
        }

        @Override
        public void writeIgnitionCount(int ignitionCount) {
            mIgnitionCount = ignitionCount;
        }
    }

    VehicleConfigAdapterMock mVehicleConfigAdapterMock;
    IIgnitionCounter mIgnitionCounter;

    @Before
    public void setup() {
        mockStatic(MLog.class);

        mVehicleConfigAdapterMock = new VehicleConfigAdapterMock();
        mIgnitionCounter = new IgnitionCounter(mVehicleConfigAdapterMock);
    }

    @Test
    public void getIgnitionNumber() {
        int ignCont = mIgnitionCounter.getIgnitionNumber();
        Assert.assertEquals(ignCont, mVehicleConfigAdapterMock.readIgnitionCount());
    }

    @Test
    public void firstIgnitionDisclaimer() {
        Assert.assertTrue(mIgnitionCounter.isDisclaimerEligible());
    }

    @Test
    public void secondIgnitionDisclaimer() {
        mIgnitionCounter.onIgnition();
        Assert.assertFalse(mIgnitionCounter.isDisclaimerEligible());
    }

    @Test
    public void thirtiethIgnitionDisclaimer() {
        for (int i = 0; i < 29; i++) { // 29 ignition cycles
            mIgnitionCounter.onIgnition();
            Assert.assertFalse(mIgnitionCounter.isDisclaimerEligible());
        }

        mIgnitionCounter.onIgnition(); // thirtieth ignition
        Assert.assertTrue(mIgnitionCounter.isDisclaimerEligible());
    }

    @Test
    public void clearIgnitionCounter() {
        mIgnitionCounter.onIgnition();
        Assert.assertFalse(mIgnitionCounter.isDisclaimerEligible());
        mIgnitionCounter.clearIgnitionCounter();
        Assert.assertTrue(mIgnitionCounter.isDisclaimerEligible());
    }
}
