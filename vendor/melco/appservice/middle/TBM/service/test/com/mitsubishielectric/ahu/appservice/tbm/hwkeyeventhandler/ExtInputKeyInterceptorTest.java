/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.hwkeyeventhandler;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.fssadapter.FssAdapter;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ExtInputKeyInterceptorTest {

    @Mock
    private ExternalInputKeyManager mExternalInputKeyManagerMock;

    @Mock
    private IExternalInputKeyServiceListener mIExternalInputKeyServiceListenerMock;

    @Mock
    private FssAdapter mFssAdapter;

    private final List<KeyPriorityPair> mKeyPriorityList = Arrays.asList(
            new KeyPriorityPair(EKey.SEEK_UP, EKeyPriority.PRIORITY_INTERRUPT),
            new KeyPriorityPair(EKey.SEEK_DOWN, EKeyPriority.PRIORITY_INTERRUPT),
            new KeyPriorityPair(EKey.PHONE_ANSWER, EKeyPriority.PRIORITY_INTERRUPT),
            new KeyPriorityPair(EKey.PHONE_HANGUP, EKeyPriority.PRIORITY_INTERRUPT),
            new KeyPriorityPair(EKey.MODE_ADVANCE, EKeyPriority.PRIORITY_INTERRUPT),
            new KeyPriorityPair(EKey.VOICE_RECOGNITION, EKeyPriority.PRIORITY_INTERRUPT),
            new KeyPriorityPair(EKey.PRESET, EKeyPriority.PRIORITY_INTERRUPT)
    );

    private ExtInputKeyInterceptor uut;

    @Before
    public void setUp() throws Exception {
        uut = new ExtInputKeyInterceptor(
                mExternalInputKeyManagerMock,
                mIExternalInputKeyServiceListenerMock,
                mFssAdapter,
                EVehicleModel.R1L_500BEV);
    }

    @Test (expected = NullPointerException.class)
    public void testInitNullExtInputKeyManager() {
        new ExtInputKeyInterceptor(
                null,
                mIExternalInputKeyServiceListenerMock,
                mFssAdapter,
                EVehicleModel.R1L_WL);
    }

    @Test (expected = NullPointerException.class)
    public void testInitNullExtInputKeyServiceListener() {
        new ExtInputKeyInterceptor(
                mExternalInputKeyManagerMock,
                null,
                mFssAdapter,
                EVehicleModel.R1L_500BEV);
    }

    @Test (expected = NullPointerException.class)
    public void testInitNullFssAdapter() {
        new ExtInputKeyInterceptor(
                mExternalInputKeyManagerMock,
                mIExternalInputKeyServiceListenerMock,
                null,
                EVehicleModel.R1L_DT23);
    }

    @Test
    public void keyInterceptionOn() {
        final List<KeyPriorityPair> actualKeyPairs = new ArrayList<>();
        doAnswer(invocation -> {
            KeyPriorityPair keyPriorityPair = invocation.getArgument(0);
            actualKeyPairs.add(keyPriorityPair);
            return 0;
        }).when(mExternalInputKeyManagerMock).subscribeKeyPress(any(KeyPriorityPair.class),
                eq(mIExternalInputKeyServiceListenerMock));

        uut.keyInterceptionOn();
        assertEquals(mKeyPriorityList.size(), actualKeyPairs.size());

        for (KeyPriorityPair actualKey : actualKeyPairs) {
            KeyPriorityPair expectedKey = mKeyPriorityList.stream()
                    .filter(k -> k.getKeyCode() == actualKey.getKeyCode())
                    .filter(k -> k.getKeyPrio() == actualKey.getKeyPrio())
                    .findFirst()
                    .orElse(null);
            assertNotNull(expectedKey);
        }
    }

    @Test
    public void keyInterceptionOff() {
        final List<Integer> actualKeyCode = new ArrayList<>();
        doAnswer(invocation -> {
            Integer keyPriorityCode = invocation.getArgument(0);
            actualKeyCode.add(keyPriorityCode);
            return 0;
        }).when(mExternalInputKeyManagerMock).unsubscribeKeyPress(
                anyInt(), eq(mIExternalInputKeyServiceListenerMock));

        uut.keyInterceptionOff();
        assertEquals(mKeyPriorityList.size(), actualKeyCode.size());

        for (Integer actualCode : actualKeyCode) {
            KeyPriorityPair expectedKey = mKeyPriorityList.stream()
                    .filter(k -> k.getKeyCode() == actualCode)
                    .findFirst()
                    .orElse(null);
            assertNotNull(expectedKey);
        }
    }
}
