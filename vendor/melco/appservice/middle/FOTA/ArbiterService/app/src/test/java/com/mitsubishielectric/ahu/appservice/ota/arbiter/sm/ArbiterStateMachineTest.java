package com.mitsubishielectric.ahu.appservice.ota.arbiter.sm;

import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.MessageQueue;

import com.android.internal.util.StateMachine;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.install.InstallationController;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.powermock.api.mockito.PowerMockito.whenNew;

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
        ArbiterStateMachine.class,
        ArbiterStateMachine.IdleState.class,
        ServiceConnection.class,
        Intent.class,
})
public class ArbiterStateMachineTest {

    private ArbiterStateMachine.IdleState mockIdleState;
    @Mock private InstallationController mockInstallationController;
    @Mock private OuterFacade outerFacade;
    private ArbiterStateMachine arbiterStateMachine;

    @Test
    public void constructor() throws Exception {
        PowerMockito.suppress(MemberMatcher.method(MessageQueue.class, "nativeInit"));
        PowerMockito.suppress(MemberMatcher.method(StateMachine.class, "initStateMachine"));
        PowerMockito.suppress(MemberMatcher.method(Looper.class, "prepare"));
        PowerMockito.suppress(MemberMatcher.method(HandlerThread.class, "run"));
        PowerMockito.suppress(MemberMatcher.method(StateMachine.class, "addState", com.android.internal.util.State.class));
        PowerMockito.suppress(MemberMatcher.method(StateMachine.class, "setInitialState", com.android.internal.util.State.class));
        whenNew(ArbiterStateMachine.IdleState.class).withAnyArguments().thenReturn(mockIdleState);

        arbiterStateMachine = spy(new ArbiterStateMachine("test", mock(Context.class)));
        mockIdleState = arbiterStateMachine. new IdleState("test");

    }

}
