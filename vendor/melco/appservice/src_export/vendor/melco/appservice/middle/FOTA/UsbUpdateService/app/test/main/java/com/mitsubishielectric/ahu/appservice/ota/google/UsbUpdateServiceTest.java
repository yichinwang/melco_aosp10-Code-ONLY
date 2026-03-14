package com.mitsubishielectric.ahu.appservice.ota.google;

import android.content.Intent;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static android.app.Service.START_STICKY;
import static junit.framework.Assert.assertNotNull;
import static junit.framework.TestCase.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.anyObject;
import static org.powermock.api.mockito.PowerMockito.doNothing;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusListener;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UpdateStatusServiceIF;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UpdateStatusServiceImpl;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        UpdateStatusServiceImpl.class,
        UpdateStatusServiceIF.class,
        UAHelper.class,
        UsbUpdateService.class
})
public class UsbUpdateServiceTest {

    private UsbUpdateService mService;

    @Mock
    private UpdateStatusServiceIF mockUpdateStatusServiceIF;

    @Mock
    private UpdateStatusServiceImpl mockUpdateStatusServiceImpl;

    @Before
    public void init() throws Exception {
        MockitoAnnotations.initMocks(this);

        PowerMockito.whenNew(UpdateStatusServiceImpl.class).withAnyArguments().thenReturn(mockUpdateStatusServiceImpl);
        PowerMockito.whenNew(UpdateStatusServiceIF.class).withAnyArguments().thenReturn(mockUpdateStatusServiceIF);

        mService = PowerMockito.spy(new UsbUpdateService());
        doNothing().when(mService, method(UsbUpdateService.class, "connectToEsm")).withNoArguments();
        doNothing().when(mService, method(UsbUpdateService.class, "initUsbUpdateService")).withArguments(anyObject());
    }

    @Test
    public void onCreateTest() {
        PowerMockito.mockStatic(UAHelper.class);
        mService.onCreate();
        verifyStatic(UAHelper.class);
        UAHelper.setUAType(UAHelper.UAType.USB);
    }

    @Test
    public void onBindIsNotNullTest() {
        Intent intent = new Intent();
        mService.onCreate();
        // expected NOT null when onCreate was called
        assertNotNull("onBindTest()", mService.onBind(intent));
    }

    @Test
    public void onBindIsNullTest() {
        Intent intent = new Intent();
        // expected null when onCreate was not called
        assertNull("onBindTest()", mService.onBind(intent));
    }

    @Test
    public void onStartCommandTest() {
        Intent intent = new Intent();
        int result = mService.onStartCommand(intent, 0, 0);
        assertEquals("onStartCommand()", START_REDELIVER_INTENT, result);
    }
}
