package com.mitsubishielectric.ahu.appservice.ota.arbiter;

import android.content.Context;
import android.os.Binder;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.sm.ArbiterStateMachine;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"android.os.Bundle",
        "android.os.Binder"})
@PrepareForTest({ArbiterServiceImpl.class,
        Bundle.class
})
public class ArbiterServiceImplTest {
    @Mock private ArbiterStateMachine mockArbiterStateMachine;
    @Mock private Context mockContext;

    private ArbiterServiceImpl service;
    private UPDATE_TYPE testType = UPDATE_TYPE.ROV;

    @Before
    public void init() {
        PowerMockito.suppress(PowerMockito.method(Binder.class, "init"));
        service = spy(new ArbiterServiceImpl());
        Whitebox.setInternalState(service, "mArbiterStateMachine", mockArbiterStateMachine);
    }

    @Test
    public void initialize() throws Exception {
        whenNew(ArbiterStateMachine.class).withAnyArguments().thenReturn(mockArbiterStateMachine);
        service.initialize(mockContext);
        verify(mockArbiterStateMachine).start();
    }

    @Test
    public void deinitialize() {
        assertNotNull(service);
        service.deinitialize();
    }

    @Test
    public void setUSBListener() {
        IUSBListener mockIusbListener = mock(IUSBListener.class);
        service.setUSBListener(testType, mockIusbListener);
        verify(mockArbiterStateMachine).addUSBListener(testType, mockIusbListener);
    }

    @Test
    public void installationRequest() {
        IInstallationRequestApprovalListener mockListener = mock(IInstallationRequestApprovalListener.class);
        service.installationRequest(testType, mockListener);
        verify(mockArbiterStateMachine).installationRequest(testType, mockListener);
    }

    @Test
    public void installationFinished() {
        service.installationFinished(testType);
        verify(mockArbiterStateMachine).installationFinished(testType);
    }

    @Test
    public void startSystemUpdate() {
        service.startSystemUpdate(testType);
        verify(mockArbiterStateMachine).startSystemUpdate(testType);
    }

    @Test
    public void finishSystemUpdate() {
        service.finishSystemUpdate(testType);
        verify(mockArbiterStateMachine).finishSystemUpdate(testType);
    }

    @Test
    public void addSystemUpdateListener() {
        ISystemUpdateListener mockListener = mock(ISystemUpdateListener.class);
        service.addSystemUpdateListener(mockListener);
        verify(mockArbiterStateMachine).addSystemUpdateListener(mockListener);
    }

    @Test
    public void onESMConnectionStateChanged() {
        boolean bConnected = true;
        service.onESMConnectionStateChanged(bConnected);
        verify(mockArbiterStateMachine).onESMConnectionStateChanged(bConnected);
    }
}
