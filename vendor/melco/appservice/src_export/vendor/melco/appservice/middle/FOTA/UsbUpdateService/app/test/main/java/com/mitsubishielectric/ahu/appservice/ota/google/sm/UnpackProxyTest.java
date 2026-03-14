package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

import static org.junit.Assert.*;

@RunWith(PowerMockRunner.class)
public class UnpackProxyTest {

    @Mock private USBAbstractSM mockUSBAbstractSM;
    @Mock private PackageVersionInfo mockPackageVersionInfo;
    private UnpackProxy unpackProxy;

    @Before
    public void setUp(){
        unpackProxy = new UnpackProxy(mockUSBAbstractSM);
    }

    @Test
    public void getPackageVersionInfo() {
        unpackProxy.getPackageVersionInfo();
    }

    @Test
    public void onUnpackStart() {
        unpackProxy.onUnpackStart();
        verify(mockUSBAbstractSM).sendSMMessage(any());
    }

    @Test
    public void onUnpackSuccess() {
        unpackProxy.onUnpackSuccess(mockPackageVersionInfo);
        verify(mockUSBAbstractSM).sendSMMessage(any());
    }

    @Test
    public void onUnpackError() {
        unpackProxy.onUnpackError("message", 1);
        verify(mockUSBAbstractSM).sendSMMessage(any(), anyInt(), anyInt(), anyString());
    }
}