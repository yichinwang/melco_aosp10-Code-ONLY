/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler;

import static com.mitsubishielectric.ahu.efw.cms.UsbObserver.USB_STATE_MATCH;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ActionType.STOP;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ActionType.FILE_CREATED;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.fshandler.ActionType.START;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.content.SharedPreferences;
import android.util.ArrayMap;

import com.mitsubishielectric.ahu.efw.cms.android.CmsUEventObserver;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.FsmResponse;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.GenericFsmController;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.IFsmContext;
import com.mitsubishielectric.ahu.efw.cms.common.statemachine.IState;

import org.junit.Before;
import org.junit.Test;

import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

public class WaitingStateTest {

    private IFsmContext mFsmContext;
    private GenericFsmController mFsmController;
    private Timer mTimer;
    private FilesystemObserver mFsObserver;
    private CmsUEventObserver mCmsUEventObserver;
    private SharedPreferences mSharedPreferences;

    @Before
    public void setUp() throws Exception {
        mFsmContext = mock(IFsmContext.class);
        mFsObserver = mock(FilesystemObserver.class);
        mCmsUEventObserver = mock(CmsUEventObserver.class);
        mSharedPreferences = mock(SharedPreferences.class);
        doReturn(mFsObserver).when(mFsmContext).getResource(eq(FilesystemObserver.class));
        doReturn(mCmsUEventObserver).when(mFsmContext).getResource(eq(CmsUEventObserver.class));
        doReturn(mSharedPreferences).when(mFsmContext).getResource(eq(SharedPreferences.class));
        mFsmController = mock(GenericFsmController.class);
        mTimer = mock(Timer.class);
    }

    @Test
    public void handleIncorrectEvent() {
        IState state = new WaitingState(mFsmContext, mFsmController, mTimer);

        FsmResponse response = state.handleEvent(START, mFsmContext, mFsmController);

        assertSame(state, response.getState());
        assertFalse(response.getResult());
    }

    @Test
    public void handleErrorEvent() {
        IState state = new WaitingState(mFsmContext, mFsmController, mTimer);

        verify(mFsObserver).start();

        FsmResponse response = state.handleEvent(STOP, mFsmContext, mFsmController);

        verify(mFsObserver).stop();
        verify(mTimer, never()).schedule(any(WaitingState.DelayRunnable.class), anyLong());

        assertNotSame(state, response.getState());
        assertEquals(ReadyState.class, response.getState().getClass());
        assertTrue(response.getResult());
    }

    @Test
    public void handleFileCreatedEvent() {
        IState state = new WaitingState(mFsmContext, mFsmController, mTimer);

        verify(mFsObserver).start();

        FsmResponse response = state.handleEvent(FILE_CREATED, mFsmContext, mFsmController);

        verify(mTimer).schedule(any(WaitingState.DelayRunnable.class), anyLong());
        verify(mFsObserver).stop();

        assertNotSame(state, response.getState());
        assertEquals(ReadyState.class, response.getState().getClass());
        assertTrue(response.getResult());
    }

    @Test
    public void delayTimerTask() {
        TimerTask delayTask = new WaitingState.DelayRunnable(mFsmContext);

        delayTask.run();

        Map<String, String> attachEvt = new ArrayMap<>();
        attachEvt.put("USB_STATE", "CONFIGURED");
        attachEvt.put("ACTION", "change");
        attachEvt.put("DEVPATH", USB_STATE_MATCH);
        attachEvt.put("SUBSYSTEM", "android_usb");

        verify(mCmsUEventObserver).handleUEvent(eq(attachEvt));

    }

}