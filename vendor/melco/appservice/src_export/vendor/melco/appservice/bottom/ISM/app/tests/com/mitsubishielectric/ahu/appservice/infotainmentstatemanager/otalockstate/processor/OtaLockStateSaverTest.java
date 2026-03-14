package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.storage.IOtaLockConfigProvider;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class OtaLockStateSaverTest {
    @Mock private IOtaLockConfigProvider mMockOtaLockConfigProvider;

    private OtaLockStateSaver mOtaLockStateSaver;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mOtaLockStateSaver = new OtaLockStateSaver(mMockOtaLockConfigProvider);
    }

    @Test(expected = NullPointerException.class)
    public void nullPointerArgument() {
        mOtaLockStateSaver = new OtaLockStateSaver(null);
    }

    @Test
    public void saveState() {
        for (EOtaLockState state : EOtaLockState.values()) {
            mOtaLockStateSaver.onOtaLockStateChanged(state);
            verify(mMockOtaLockConfigProvider, times(1)).saveOtaLockState(state);
        }
    }
}
