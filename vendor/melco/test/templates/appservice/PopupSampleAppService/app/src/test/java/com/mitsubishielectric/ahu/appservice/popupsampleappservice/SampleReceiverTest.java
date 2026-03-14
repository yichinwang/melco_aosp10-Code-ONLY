/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.popupsampleappservice;

import android.content.Context;
import android.content.Intent;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import static com.mitsubishielectric.ahu.appservice.popupsampleappservice.SampleReceiver.BUTTON_ACTION;
import static com.mitsubishielectric.ahu.appservice.popupsampleappservice.SampleReceiver.BUTTON_UPDATE;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        PopupManager.class,
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class SampleReceiverTest {

    @Mock
    private Context mockContext;

    @Mock
    private Intent mockIntent;

    @Mock
    private PopupManager mockPopupManager;

    private SampleReceiver testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(mockPopupManager);

        testClass = PowerMockito.spy(new SampleReceiver());
    }

    @Test
    public void onReceive1() {
        when(mockIntent.getAction()).thenReturn(Intent.ACTION_SEND);
        when(mockIntent.getStringExtra(BUTTON_ACTION)).thenReturn(BUTTON_UPDATE);
        when(mockPopupManager.getReceiptNumber(mockIntent)).thenReturn(100);
        // call tested API
        testClass.onReceive(mockContext,mockIntent);
        // verify test result
        testClass.updatePopup(mockContext,100);
    }

    @Test
    public void onReceive2() {
        when(mockIntent.getAction()).thenReturn(Intent.ACTION_SEND);
        when(mockIntent.getStringExtra(BUTTON_ACTION)).thenReturn("Cancel");
        when(mockPopupManager.getReceiptNumber(mockIntent)).thenReturn(100);
        // call tested API
        testClass.onReceive(mockContext,mockIntent);
        // verify test result
        testClass.cancelPopup(100);
    }
}
