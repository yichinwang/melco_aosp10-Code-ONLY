/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdownanimation;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ShutdownAnimationControllerTest {

    private ISystemUiWindowsControlInterface mMockSystemUIControl =
            mock(ISystemUiWindowsControlInterface.class);

    private ShutdownAnimationController mShutdownAnimationController =
            new ShutdownAnimationController(mMockSystemUIControl);

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test(expected = NullPointerException.class)
    public void homeAppControlIsNull() {
        new ShutdownAnimationController(null);
    }

    @Test
    public void onShutdownAnimationRequestLkNotFinished() {
        mShutdownAnimationController.onShutdownAnimationRequest();

        verify(mMockSystemUIControl, times(0)).showShutdownAnimation();
    }

    @Test
    public void onShutdownAnimationRequestBootDaemonFinished() {
        mShutdownAnimationController.bootDaemonFinished(EScreenProgress.BLACK_SCREEN);
        mShutdownAnimationController.onShutdownAnimationRequest();

        verify(mMockSystemUIControl, times(1)).showShutdownAnimation();
    }

    @Test
    public void onShutdownAnimationCancelLkNotFinished() {
        mShutdownAnimationController.onShutdownAnimationCancel();

        verify(mMockSystemUIControl, times(0)).cancelShutdownAnimation();
    }

    @Test
    public void onShutdownAnimationCancelBootDaemonFinished() {
        mShutdownAnimationController.bootDaemonFinished(EScreenProgress.BLACK_SCREEN);
        mShutdownAnimationController.onShutdownAnimationCancel();

        verify(mMockSystemUIControl, times(1)).cancelShutdownAnimation();
    }
}
