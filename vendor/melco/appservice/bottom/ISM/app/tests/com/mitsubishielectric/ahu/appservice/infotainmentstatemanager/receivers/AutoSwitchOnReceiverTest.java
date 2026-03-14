/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAutoSwitchOnMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.autoswitchon.IAutoSwitchOnListener;
import java.io.InvalidObjectException;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AutoSwitchOnReceiverTest {
    @Mock private IAutoSwitchOnListener mIAutoSwitchOnListenerMock;

    private AutoSwitchOnReceiver uut;

    @Before
    public void createAutoSwitchOnReceiver() {
        List<IAutoSwitchOnListener> autoSwitchOnListeners = new ArrayList<>();
        autoSwitchOnListeners.add(mIAutoSwitchOnListenerMock);
        uut = new AutoSwitchOnReceiver(autoSwitchOnListeners);
    }

    /**
     * Verifies that the function onAutoSwitchOnNotification() of the interface
     * IAutoSwitchOnListener can be called.
     */
    @Test
    public void onAutoSwitchOnNotificationCall() {
        // Arrangements
        byte[] data0 = new byte[21];
        byte[] data1 = new byte[21];
        byte[] data2 = new byte[21];
        data0[InterCpuMessageIndexes.AUTO_SWITCHON_INDEX] = 0;
        data1[InterCpuMessageIndexes.AUTO_SWITCHON_INDEX] = 1;
        data2[InterCpuMessageIndexes.AUTO_SWITCHON_INDEX] = 2;
        data0[InterCpuMessageIndexes.USER_MODE_INDEX] = 0;
        data1[InterCpuMessageIndexes.USER_MODE_INDEX] = 0;
        data2[InterCpuMessageIndexes.USER_MODE_INDEX] = 1;

        // Action
        try {
            uut.notifyProcessor(data0);
            uut.notifyProcessor(data1);
            uut.notifyProcessor(data2);
        } catch (InvalidObjectException e) {
            verify(mIAutoSwitchOnListenerMock, times(0))
                    .onAutoSwitchOnNotification(EAutoSwitchOnMode.RECALL_LAST, false);
            verify(mIAutoSwitchOnListenerMock, times(0))
                    .onAutoSwitchOnNotification(EAutoSwitchOnMode.NOT_ACTIVE, false);
            verify(mIAutoSwitchOnListenerMock, times(0))
                    .onAutoSwitchOnNotification(EAutoSwitchOnMode.ACTIVE, true);
        }

        // Verification
        verify(mIAutoSwitchOnListenerMock, times(1))
                .onAutoSwitchOnNotification(EAutoSwitchOnMode.RECALL_LAST, false);
        verify(mIAutoSwitchOnListenerMock, times(1))
                .onAutoSwitchOnNotification(EAutoSwitchOnMode.NOT_ACTIVE, false);
        verify(mIAutoSwitchOnListenerMock, times(1))
                .onAutoSwitchOnNotification(EAutoSwitchOnMode.ACTIVE, true);
    }

    /**
     * Verifies that the function onAutoSwitchOnNotification() of the interface
     * IAutoSwitchOnListener cannot be called.
     */
    @Test(expected = InvalidObjectException.class)
    public void onAutoSwitchOnNotificationNoCall() throws InvalidObjectException {
        // Arrangements
        byte[] data = new byte[21];
        data[InterCpuMessageIndexes.AUTO_SWITCHON_INDEX] = 3;
        data[InterCpuMessageIndexes.USER_MODE_INDEX] = 2;

        // Action
        uut.notifyProcessor(data);
    }

    @Test(expected = NullPointerException.class)
    public void AutoSwitchOnReceiver_nullListener() {
        List<IAutoSwitchOnListener> givenListContainsNull = new ArrayList<>();
        givenListContainsNull.add(null);

        new AutoSwitchOnReceiver(givenListContainsNull);
    }

    @Test(expected = InvalidObjectException.class)
    public void notifyProcessor_invalidUserModeIndexData() throws InvalidObjectException {
        byte[] givenInvalidData = new byte[InterCpuMessageIndexes.AUTO_SWITCHON_INDEX + 1];
        givenInvalidData[InterCpuMessageIndexes.USER_MODE_INDEX] = 100; // out of data range

        uut.notifyProcessor(givenInvalidData);
    }
}
