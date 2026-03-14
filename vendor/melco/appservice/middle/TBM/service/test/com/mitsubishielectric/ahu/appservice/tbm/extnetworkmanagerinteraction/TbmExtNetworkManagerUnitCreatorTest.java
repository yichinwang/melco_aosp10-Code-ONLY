/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.ATL_HI;
import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.ATL_MI;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.IInternalVcpuSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IVpsNotification;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"MLog", })
@PrepareForTest({ExtNetworkManager.class})
public class TbmExtNetworkManagerUnitCreatorTest {

    private ExtNetworkManager mManagerMock = mock(ExtNetworkManager.class);
    private IVpsNotification mVpsNotificationMock = mock(IVpsNotification.class);
    private IInternalVcpuSubscription mSubscriptionMock = mock(IInternalVcpuSubscription.class);
    private INetworkBindingProcessor mNetworkBindingProcessor =
            mock(INetworkBindingProcessor.class);

    private TbmExtNetworkManagerUnitCreator mTbmExtNetworkManagerUnitCreator;

    public TbmExtNetworkManagerUnitCreatorTest() {
        mTbmExtNetworkManagerUnitCreator = new TbmExtNetworkManagerUnitCreator(
                mManagerMock, mVpsNotificationMock, mSubscriptionMock, ATL_MI,
                mNetworkBindingProcessor);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullArg0() {
        new TbmExtNetworkManagerUnitCreator(null, mVpsNotificationMock, mSubscriptionMock,
                ATL_MI, mNetworkBindingProcessor);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullArg1() {
        new TbmExtNetworkManagerUnitCreator(mManagerMock, null, mSubscriptionMock,
                ATL_MI, mNetworkBindingProcessor);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullArg2() {
        new TbmExtNetworkManagerUnitCreator(mManagerMock, mVpsNotificationMock, null,
                ATL_MI, mNetworkBindingProcessor);
    }

    @Test
    public void getFwServiceRestartReceiverAtlMi() {
        assertThat(mTbmExtNetworkManagerUnitCreator.getFwServiceRestartReceiver(),
                instanceOf(ExtNetworkManagerNotificator.class));
    }

    @Test
    public void getFwServiceRestartReceiverAtlHi() {
        TbmExtNetworkManagerUnitCreator creator = new TbmExtNetworkManagerUnitCreator(
                mManagerMock, mVpsNotificationMock, mSubscriptionMock, ATL_HI,
                mNetworkBindingProcessor);
        assertThat(creator.getFwServiceRestartReceiver(),
                instanceOf(ExtNetworkManagerNotificator.class));
    }
}
