/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice;

import static com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.net.Network;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Common.class, NetworkReceiver.class})
public class NetworkReceiverUnitTest {
    private NetworkReceiver networkReceiver;
    @Mock IInstallationStatusManager mIInstallationStatusManager;
    @Mock Context mContext;

    @Before
    public void init() {
        mockStatic(Common.class);
        networkReceiver = new NetworkReceiver(mIInstallationStatusManager, mContext);
    }

    @Test
    public void onReceive() {
        Network network = mock(Network.class);
        when(mIInstallationStatusManager.getInstallationStatus(false))
                .thenReturn(CERT_0_NEVER_DOWNLOADED);
        when(Common.isOnline(mContext)).thenReturn(Boolean.TRUE);
        networkReceiver.onAvailable(network);
    }
}
