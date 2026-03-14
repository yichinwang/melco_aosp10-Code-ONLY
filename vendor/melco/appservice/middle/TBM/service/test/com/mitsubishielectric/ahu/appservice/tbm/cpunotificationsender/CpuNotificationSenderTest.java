/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThat;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestSender;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EACallButtonConfig;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class CpuNotificationSenderTest {

    @Mock
    private ICpuComSender mCpuComSender;

    private CpuNotificationSender mCpuNotificationSender;

    @Test
    public void testGetCallRequestSenderAtlMi() {
        mCpuNotificationSender = new CpuNotificationSender(
                EArchitectureType.ATL_MI, EACallButtonConfig.REMOTE_TBM_DIRECT, mCpuComSender);
        assertThat(mCpuNotificationSender.getCallRequestSender(),
                instanceOf(AtlMiCallRequestSender.class));
    }

    @Test
    public void testGetCallRequestSenderPNet() {
        mCpuNotificationSender = new CpuNotificationSender(
                EArchitectureType.PNET, EACallButtonConfig.REMOTE_TBM_DIRECT, mCpuComSender);
        assertThat(mCpuNotificationSender.getCallRequestSender(),
                instanceOf(PNetCallRequestSender.class));
    }

    @Test
    public void testGetCallRequestSenderWrongArchitecture() {
        mCpuNotificationSender = new CpuNotificationSender(
                EArchitectureType.ATL_LO, EACallButtonConfig.REMOTE_TBM_DIRECT, mCpuComSender);
        assertNull(mCpuNotificationSender.getCallRequestSender());
    }
}
