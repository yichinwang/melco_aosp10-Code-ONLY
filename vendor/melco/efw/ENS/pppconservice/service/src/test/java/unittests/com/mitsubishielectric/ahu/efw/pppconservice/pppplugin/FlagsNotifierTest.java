/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class FlagsNotifierTest {

    @Spy
    private final ExtNetworkControllerBinderAdapter mController =
            new ExtNetworkControllerBinderAdapter();

    @Mock private ParcelUuid mUuid;

    private FlagsNotifier mFlagsNotifier;

    @Before
    public void setUp() {
        ExtNetworkControllerManager.setBinder(mController);
    }

    @Test
    public void testSyncModemFlags() {
        mFlagsNotifier = new FlagsNotifier(mUuid, Constants.ExtraDataFlags.SYNC_MODEM_FLAGS, "6");
        mFlagsNotifier.run();
        Mockito.verify(mController)
                .setFlagWithoutRequest(mUuid, Constants.ExtraDataFlags.MODEM_DTR, true);
        Mockito.verify(mController)
                .setFlagWithoutRequest(mUuid, Constants.ExtraDataFlags.MODEM_RTS, true);
        Mockito.verify(mController)
                .setFlagWithoutRequest(mUuid, Constants.ExtraDataFlags.MODEM_CAR, false);
        Mockito.verify(mController)
                .setFlagWithoutRequest(mUuid, Constants.ExtraDataFlags.MODEM_DSR, false);
        Mockito.verifyNoMoreInteractions(mController);
    }

    @Test
    public void testSyncSingleFlag() {
        mFlagsNotifier = new FlagsNotifier(mUuid, Constants.ExtraDataFlags.MODEM_DSR, "6");
        mFlagsNotifier.run();
        Mockito.verify(mController)
                .setFlagWithoutRequest(mUuid, Constants.ExtraDataFlags.MODEM_DSR, false);
        Mockito.verifyNoMoreInteractions(mController);
    }
}
