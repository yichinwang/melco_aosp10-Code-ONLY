/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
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
public class TbmFotaPopupStatusProcessorTest {
    @Mock private ITbmFotaPopupStatusProcessorListener mMockListener1;

    @Mock private ITbmFotaPopupStatusProcessorListener mMockListener2;

    private List<ITbmFotaPopupStatusProcessorListener> mListeners;
    private TbmFotaPopupStatusProcessor mTbmFotaPopupStatusProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mListeners = new ArrayList<>();
        mListeners.add(mMockListener1);
        mListeners.add(mMockListener2);

        mTbmFotaPopupStatusProcessor = new TbmFotaPopupStatusProcessor(mListeners);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listenersContainNull() {
        mListeners.add(null);
        mTbmFotaPopupStatusProcessor = new TbmFotaPopupStatusProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void listenersListIsNull() {
        mTbmFotaPopupStatusProcessor = new TbmFotaPopupStatusProcessor(null);
    }

    @Test
    public void onTbmFotaPopupStatusAvailableNotification() {
        ETbmFotaPopupStatus state = ETbmFotaPopupStatus.SHOW;
        doThrow(new RuntimeException("Error!"))
                .when(mMockListener1)
                .onTbmFotaPopupStatusNotification(state);
        mTbmFotaPopupStatusProcessor.onTbmFotaPopupStatusNotification(state);
        verify(mMockListener1, times(1)).onTbmFotaPopupStatusNotification(state);
        verify(mMockListener2, times(1)).onTbmFotaPopupStatusNotification(state);
    }

    @Test
    public void onTbmFotaPopupStatusNotAvailableNotification() {
        ETbmFotaPopupStatus state = ETbmFotaPopupStatus.HIDE;
        mTbmFotaPopupStatusProcessor.onTbmFotaPopupStatusNotification(state);
        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }
}
