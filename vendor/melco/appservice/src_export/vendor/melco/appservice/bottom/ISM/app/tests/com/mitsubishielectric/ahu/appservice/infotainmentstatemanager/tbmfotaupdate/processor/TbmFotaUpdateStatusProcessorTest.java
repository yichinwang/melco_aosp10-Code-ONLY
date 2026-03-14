/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.processor;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class TbmFotaUpdateStatusProcessorTest {
    @Mock private ITbmFotaUpdateStatusProcessorListener mMockListener1;

    @Mock private ITbmFotaUpdateStatusProcessorListener mMockListener2;

    private List<ITbmFotaUpdateStatusProcessorListener> mListeners;
    private TbmFotaUpdateStatusProcessor mTbmFotaUpdateStatusProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mListeners = new ArrayList<>();
        mListeners.add(mMockListener1);
        mListeners.add(mMockListener2);

        mTbmFotaUpdateStatusProcessor = new TbmFotaUpdateStatusProcessor(mListeners);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listenersContainNull() {
        mListeners.add(null);
        mTbmFotaUpdateStatusProcessor = new TbmFotaUpdateStatusProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void listenersListIsNull() {
        mTbmFotaUpdateStatusProcessor = new TbmFotaUpdateStatusProcessor(null);
    }

    @Test
    public void onTbmFotaUpdateStatusAvailableNotification() {
        ETbmFotaUpdateStatus state = ETbmFotaUpdateStatus.AVAILABLE;
        doThrow(new RuntimeException("Error!"))
                .when(mMockListener1)
                .onTbmFotaUpdateStatusNotification(state);
        mTbmFotaUpdateStatusProcessor.onTbmFotaUpdateStatusNotification(state);
        verify(mMockListener1, times(1)).onTbmFotaUpdateStatusNotification(state);
        verify(mMockListener2, times(1)).onTbmFotaUpdateStatusNotification(state);
    }

    @Test
    public void onTbmFotaUpdateStatusNotAvailableNotification() {
        ETbmFotaUpdateStatus state = ETbmFotaUpdateStatus.NOT_AVAILABLE;
        mTbmFotaUpdateStatusProcessor.onTbmFotaUpdateStatusNotification(state);
        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }

    @Test
    public void onAppStop() {
        final ETbmFotaUpdateStatus stateAvailable = ETbmFotaUpdateStatus.AVAILABLE;
        final ETbmFotaUpdateStatus stateNotAvailable = ETbmFotaUpdateStatus.NOT_AVAILABLE;

        mTbmFotaUpdateStatusProcessor.onTbmFotaUpdateStatusNotification(stateAvailable);
        mTbmFotaUpdateStatusProcessor.onAppStop();

        verify(mMockListener1).onTbmFotaUpdateStatusNotification(stateAvailable);
        verify(mMockListener2).onTbmFotaUpdateStatusNotification(stateAvailable);
        verify(mMockListener1).onTbmFotaUpdateStatusNotification(stateNotAvailable);
        verify(mMockListener2).onTbmFotaUpdateStatusNotification(stateNotAvailable);
    }

    @Test
    public void onAppStart() {
        mTbmFotaUpdateStatusProcessor.onAppStart();

        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }

    @Test
    public void onAppRestart() {
        mTbmFotaUpdateStatusProcessor.onAppRestart();

        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }

    @Test
    public void onAppResume() {
        mTbmFotaUpdateStatusProcessor.onAppResume();

        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }
}
