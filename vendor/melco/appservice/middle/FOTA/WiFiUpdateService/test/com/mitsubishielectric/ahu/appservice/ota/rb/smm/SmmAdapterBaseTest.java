/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.smm;

import android.content.Context;
import android.content.Intent;

import com.redbend.app.Event;
import com.redbend.app.SmmClient;
import com.redbend.client.ClientService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import static org.mockito.Matchers.any;

import static org.mockito.Mockito.*;

import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.IOException;

import static org.mockito.Mockito.verify;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SmmAdapterBase.class, SmmClient.class, Event.class, Context.class, Intent.class })
public class SmmAdapterBaseTest {
    @Mock private Context mockContext;
    @Mock private Intent mockIntent;
    @Mock private Event mockEvent;
    SmmAdapterBase mSmmAdapterBase;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mSmmAdapterBase = new SmmAdapterBase(mockContext) {
            @Override
            public void onReceive(Context context, Intent intent) {

            }
        };
    }

   @Test
    public void sendEventToSmmStartUpdateSession() throws Exception {
        PowerMockito.whenNew(Intent.class).withAnyArguments().thenReturn(mockIntent);
        Mockito.when(mockIntent.putExtra(any(String.class), anyInt())).thenReturn(mockIntent);
        Mockito.when(mockIntent.putExtra(any(String.class), anyByte())).thenReturn(mockIntent);
        when(mockContext.startService(any(Intent.class))).thenReturn(null);
        mSmmAdapterBase.sendEventToSmmStartUpdateSession();
        verify(mockContext).startService(mockIntent);
    }

    @Test
    public void sendEventToSmmStartUpdateSessionThrowsIOException() throws Exception {
        PowerMockito.whenNew(Intent.class).withAnyArguments().thenReturn(mockIntent);
        PowerMockito.whenNew(Event.class).withAnyArguments().thenReturn(mockEvent);
        Mockito.when(mockEvent.toByteArray()).thenThrow(IOException.class);
        mSmmAdapterBase.sendEventToSmmStartUpdateSession();
    }

    @Test
    public void sendEventToSmmStringArg() throws Exception {
        String name = "default_name";
        PowerMockito.mockStatic(SmmClient.class);
        PowerMockito.doNothing().when(SmmClient.class, "sendEventToSmmService",  any(Context.class), any(ClientService.class), any(Event.class));
        mSmmAdapterBase.sendEventToSmm(name);
        PowerMockito.verifyStatic(SmmClient.class);
    }

    @Test
    public void sendEventToSmmEventArg() throws Exception {
        PowerMockito.mockStatic(SmmClient.class);
        PowerMockito.doNothing().when(SmmClient.class, "sendEventToSmmService",  any(Context.class), any(ClientService.class), any(Event.class));
        mSmmAdapterBase.sendEventToSmm(mockEvent);
        PowerMockito.verifyStatic(SmmClient.class);
    }
}
