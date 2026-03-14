package com.mitsubishielectric.ahu.appservice.ota.arbiter.sm;

import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.MessageQueue;
import android.util.Log;

import com.android.internal.util.StateMachine;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.IInstallationRequestApprovalListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.ISystemUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.IUSBListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.install.InstallationController;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
        "android.hardware.boot.V1_0.IBootControl",
        "android.os.Binder",
        "android.os.Handler",
        "com.android.internal.util.StateMachine",
        "android.os.HwBinder",
        "android.os.Looper",
        "android.os.HandlerThread"
})
@PrepareForTest({
        ArbiterAbstractSM.class,
        ServiceConnection.class,
        Intent.class,
        Log.class
})
public class ArbiterAbstractSMTest {

    @Mock private Context mockContext;
    @Mock private OuterFacade mockOuterFacade;
    @Mock private OuterFacade.Initializer mockOFInitializer;
    @Mock private USBController mockUsbController;
    @Mock private InstallationController mockInstallationController;

    private ArbiterAbstractSM arbiterAbstractSM;

    private ASMMessage testMessage = ASMMessage.SM_NO_MESSAGE_FOUND;
    private UPDATE_TYPE testType = UPDATE_TYPE.ROV;

    @Before
    public void init(){
        mockStatic(Log.class);
        PowerMockito.suppress(MemberMatcher.method(MessageQueue.class, "nativeInit"));
        PowerMockito.suppress(MemberMatcher.method(StateMachine.class, "initStateMachine"));
        PowerMockito.suppress(MemberMatcher.method(Looper.class, "prepare"));
        PowerMockito.suppress(MemberMatcher.method(HandlerThread.class, "run"));

        arbiterAbstractSM = spy(new ArbiterAbstractSM("test", mockContext) {});
        Whitebox.setInternalState(arbiterAbstractSM, "mFacade", mockOuterFacade);
        when(mockOuterFacade.getInitializer()).thenReturn(mockOFInitializer);
        when(mockOuterFacade.getUSBontroller()).thenReturn(mockUsbController);
        when(mockOuterFacade.getInstallationController()).thenReturn(mockInstallationController);
    }

    @Test
    public void start(){
        when(mockOFInitializer.initUSBListenersControllerIfNeeded()).thenReturn(mockOFInitializer);
        arbiterAbstractSM.start();
        verify(mockOFInitializer).initUSBListenersControllerIfNeeded();
        verify(mockOFInitializer).initIsmControllerIfNeeded();
    }

    @Test
    public void sendSMMessage(){
        Handler mockHandler = mock(Handler.class);
        when(arbiterAbstractSM.getHandler()).thenReturn(mockHandler);
        arbiterAbstractSM.sendSMMessage(testMessage);
        verify(mockHandler).sendMessage(any(Message.class));
        verify(mockHandler).obtainMessage(testMessage.val);
    }

    @Test
    public void getFacade(){
        assertNotNull(arbiterAbstractSM.getFacade());
    }

    @Test
    public void addUSBListener(){
        IUSBListener mockListener = mock(IUSBListener.class);
        arbiterAbstractSM.addUSBListener(testType, mockListener);
        verify(mockUsbController).addUSBListener(testType, mockListener);
    }

    @Test
    public void installationRequest(){
        IInstallationRequestApprovalListener mockListener = mock(IInstallationRequestApprovalListener.class);
        arbiterAbstractSM.installationRequest(testType, mockListener);
        verify(mockInstallationController).installationRequest(testType, mockListener);
    }

    @Test
    public void installationFinished(){
        arbiterAbstractSM.installationFinished(testType);
        verify(mockInstallationController).installationFinished(testType);
    }

    @Test
    public void startSystemUpdate(){
        arbiterAbstractSM.startSystemUpdate(testType);
        verify(mockInstallationController).startSystemUpdate(testType);
    }

    @Test
    public void finishSystemUpdate(){
        arbiterAbstractSM.finishSystemUpdate(testType);
        verify(mockInstallationController).finishSystemUpdate(testType);
    }

    @Test
    public void addSystemUpdateListener(){
        ISystemUpdateListener mockListener = mock(ISystemUpdateListener.class);
        arbiterAbstractSM.addSystemUpdateListener(mockListener);
        verify(mockInstallationController).addSystemUpdateListener(mockListener);
    }

    @Test
    public void onESMConnectionStateChanged(){
        boolean test = true;
        arbiterAbstractSM.onESMConnectionStateChanged(test);
        verify(mockUsbController).notifyESMConnectionStateChangeded(test);
    }
}
