/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler;

import static com.mitsubishielectric.ahu.efw.cms.UsbObserver.USB_STATE_MATCH;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ActionType.STOP;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ActionType.START;

import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.content.SharedPreferences;
import android.support.annotation.NonNull;
import android.util.ArrayMap;

import com.mitsubishielectric.ahu.efw.cms.android.CmsUEventObserver;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.FsmResponse;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.GenericFsmController;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.IFsmContext;

import org.junit.Before;
import org.junit.Test;

import java.util.Map;

public class ReadyStateTest {

    private GenericFsmController mFsmController;
    private CmsUEventObserver mCmsUEventObserver;
    private FilesystemObserver mFsObserver;
    private IFsmContext mFsmContext;

    @Before
    public void setUp() throws Exception {
        mFsObserver = mock(FilesystemObserver.class);
        mCmsUEventObserver = mock(CmsUEventObserver.class);
        mFsmController = mock(GenericFsmController.class);
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);

        mFsmContext = mock(IFsmContext.class);
        doReturn(mFsObserver).when(mFsmContext).getResource(eq(FilesystemObserver.class));
        doReturn(sharedPreferences).when(mFsmContext).getResource(eq(SharedPreferences.class));
        doReturn(mCmsUEventObserver).when(mFsmContext).getResource(eq(CmsUEventObserver.class));

        doReturn(true).when(mFsObserver).filesExist();
    }

    @Test
    public void handleCorrectEventAndFileNotExist() {
        doReturn(false).when(mFsObserver).filesExist();

        ReadyState state = new ReadyState();
        FsmResponse response = state.handleEvent(START, mFsmContext, mFsmController);

        assertEquals(WaitingState.class, response.getState().getClass());
        assertTrue(response.getResult());

        Map<String, String> attachEvt = getUeventMap();

        verify(mCmsUEventObserver, never()).handleUEvent(eq(attachEvt));
    }

    @Test
    public void handleCorrectEventAndFileExist() {
        doReturn(true).when(mFsObserver).filesExist();

        ReadyState state = new ReadyState();
        FsmResponse response = state.handleEvent(START, mFsmContext, mFsmController);

        assertEquals(ReadyState.class, response.getState().getClass());
        assertTrue(response.getResult());

        Map<String, String> attachEvt = getUeventMap();

        verify(mCmsUEventObserver).handleUEvent(eq(attachEvt));
    }

    @NonNull
    private Map<String, String> getUeventMap() {
        Map<String, String> attachEvt = new ArrayMap<>();
        attachEvt.put("USB_STATE", "CONFIGURED");
        attachEvt.put("ACTION", "change");
        attachEvt.put("DEVPATH", USB_STATE_MATCH);
        attachEvt.put("SUBSYSTEM", "android_usb");
        return attachEvt;
    }

    @Test
    public void handleInvalidEvent() {
        ReadyState state = new ReadyState();
        FsmResponse response = state.handleEvent(STOP, mFsmContext, mFsmController);

        assertSame(state, response.getState());
    }
}