/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class SignalStrengthProcessorListenerTest {
    private SignalStrengthProcessorListener mListener;

    private ITbmEntityController mController = mock(ITbmEntityController.class);

    public SignalStrengthProcessorListenerTest() {
        mListener = new SignalStrengthProcessorListener(mController);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullArg0() {
        new SignalStrengthProcessorListener(null);
    }

    @Test
    public void testOnSignalStrengthChangedLevel0() {
        mListener.onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_0);
        verify(mController, times(1)).setEntityAvailable(false);
        Assert.assertFalse(mListener.isTbmCellularAvailable());
    }

    @Test
    public void testOnSignalStrengthChangedLevelSna() {
        mListener.onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_SNA);
        verify(mController, times(1)).setEntityAvailable(false);
        Assert.assertFalse(mListener.isTbmCellularAvailable());
    }


    @Test
    public void testOnSignalStrengthChangedLevelLevel1() {
        mListener.onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_1);
        verify(mController, times(1)).setEntityAvailable(true);
        Assert.assertTrue(mListener.isTbmCellularAvailable());
    }

    @Test
    public void testOnSignalStrengthChangedLevelLevel2() {
        mListener.onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_2);
        verify(mController, times(1)).setEntityAvailable(true);
        Assert.assertTrue(mListener.isTbmCellularAvailable());
    }

    @Test
    public void testOnSignalStrengthChangedLevelLevel3() {
        mListener.onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_3);
        verify(mController, times(1)).setEntityAvailable(true);
        Assert.assertTrue(mListener.isTbmCellularAvailable());
    }

    @Test
    public void testOnSignalStrengthChangedLevelLevel4() {
        mListener.onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_4);
        verify(mController, times(1)).setEntityAvailable(true);
        Assert.assertTrue(mListener.isTbmCellularAvailable());
    }

    @Test
    public void testOnSignalStrengthChangedLevelLevel5() {
        mListener.onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_5);
        verify(mController, times(1)).setEntityAvailable(true);
        Assert.assertTrue(mListener.isTbmCellularAvailable());
    }
}
