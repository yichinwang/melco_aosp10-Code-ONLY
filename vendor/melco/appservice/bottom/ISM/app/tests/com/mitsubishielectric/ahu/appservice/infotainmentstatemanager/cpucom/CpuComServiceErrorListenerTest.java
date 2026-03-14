package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.Binder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({Binder.class, CpuComServiceErrorListener.class, ICpuComServiceErrorListener.class})
public class CpuComServiceErrorListenerTest {
    private CpuComServiceErrorListener uut;

    @Before
    public void setUp() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        mockStatic(MLog.class);

        uut = new CpuComServiceErrorListener();
    }

    @Test
    public void onError() throws RemoteException {
        uut.onError(0, new CpuCommand());
    }
}
