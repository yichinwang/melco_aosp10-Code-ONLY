/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.receiver;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;

import com.fca.uconnectservice.availabilitycheck.CheckAvailabilityAsyncTask;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
        CheckAvailabilityAsyncTask.class,
        CheckAvailabilityReceiver.class})
@RunWith(PowerMockRunner.class)
public class CheckAvailabilityReceiverTest {
    private Context mContextMock = null;
    private Intent mIntentMock = null;

    @Before
    public void createInstance() throws Exception {
        mContextMock = mock(Context.class);
        mIntentMock = mock(Intent.class);

        whenNew(CheckAvailabilityAsyncTask.class)
                .withNoArguments().thenReturn(mock(CheckAvailabilityAsyncTask.class));
    }

    @Test
    public void REF_30811_UT_001_initDebugReceivers() {
        CheckAvailabilityReceiver checkAvailabilityReceiver = new CheckAvailabilityReceiver();
        checkAvailabilityReceiver.initDebugReceivers(mContextMock);
    }

    @Test
    public void REF_30811_UT_002_initReceivers() {
        CheckAvailabilityReceiver checkAvailabilityReceiver = new CheckAvailabilityReceiver();
        checkAvailabilityReceiver.initReceivers(mContextMock);
    }

    @Test
    public void REF_30811_UT_003_termReceivers() {
        CheckAvailabilityReceiver checkAvailabilityReceiver = new CheckAvailabilityReceiver();
        checkAvailabilityReceiver.termReceivers(mContextMock);
    }

    @Test
    public void REF_30811_UT_004_onReceive() {
        CheckAvailabilityReceiver checkAvailabilityReceiver = new CheckAvailabilityReceiver();
        checkAvailabilityReceiver.onReceive(mContextMock, mIntentMock);
    }
}
