/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Test for {@link TbmNotificationRequestSender} class
 */
@RunWith(MockitoJUnitRunner.class)
public class TbmNotificationRequestSenderTest {

    @Mock
    private ICpuComSender mCpuComSender;

    private TbmNotificationRequestSender mTbmNotificationRequestSender;

    @Before
    public void setUp() {
        mTbmNotificationRequestSender = new TbmNotificationRequestSender(mCpuComSender);
    }

    /**
     * In this test checks creation behaviour
     * when dependent to {@link ICpuNotificationReceiver} is null
     *
     * Expect result: {@link NullPointerException} should be raised
     */
    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullPtrCpuNotificationReceiverDependent() {
        mTbmNotificationRequestSender = new TbmNotificationRequestSender(null);
    }

    /**
     * In this test checks that {@link TbmNotificationRequestSender#sendTbmNotificationRequest()}
     * transmit request to {@link ICpuNotificationReceiver#onCpuCommand(CpuCommand)}
     *
     * Expect result: {@link ICpuNotificationReceiver#onCpuCommand(CpuCommand)} invokes 1 time
     */
    @Test
    public void sendTbmNotificationRequest() {
        /*
         * Actions
         */
        mTbmNotificationRequestSender.sendTbmNotificationRequest();

        /*
         * Checks
         */
        verify(mCpuComSender, times(1)).sendCommand(any());
    }
}