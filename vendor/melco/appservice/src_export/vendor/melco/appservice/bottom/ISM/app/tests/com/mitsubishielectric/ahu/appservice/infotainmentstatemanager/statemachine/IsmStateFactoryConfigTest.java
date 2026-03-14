/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

import static junit.framework.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheftControl.IHmiIntentListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.IBlackScreenHideNotificationListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ILkFinishedNotificationListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.IResumeSplashBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ISplashBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition.IIgnitionCounter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.DisplayFullHmi;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.HideSplashRequestedInIdle;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.HideSplashRequestedInUserOn;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.ReadyToDisplayFullHmi;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.ReadyToDisplaySplash;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.ReadyToDisplayStartupAnimation;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.RequestDoorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.RequestFullHmi;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.RequestSplashInIdle;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.RequestSplashInUserOn;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.RequestStartupAnimationInIdle;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.RequestStartupAnimationInUserOff;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.RequestStartupAnimationInUserOn;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.WaitAppResume;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.WaitLkFinish;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IsmStateFactory.class})
public class IsmStateFactoryConfigTest {
    @Mock private IsmStateFactory mIsmStateFactoryMock;

    @Mock private ISystemUiWindowsControlInterface mHmiDisplayModeControllerMock;

    @Mock private IHmiModeCommandSender mHmiModeCommandSenderMock;

    @Mock private IIgnitionCounter mIgnitionCounterMock;

    @Mock private IHmiIntentListener mAntitheftControlProcessorMock;

    @Mock private ISplashBlackScreenDisabler mSplashBlackScreenDisablerMock;

    @Mock private IResumeSplashBlackScreenDisabler mResumeSplashBlackScreenDisablerMock;

    @Mock private ICpuComSender mCpuComSenderMock;

    @Mock private ICpuCommandFactory mCpuCommandFactoryMock;

    @Mock private IBlackScreenHideNotificationListener mHmiBlackScreenControllerMock;

    @Mock private ILkFinishedNotificationListener mLkFinishHandlerMock;

    @Captor private ArgumentCaptor<IStateCreator> argumentCaptor;

    private IsmStateFactoryConfig mIsmStateFactoryConfig;

    @Before
    public void setUp() {
        mIsmStateFactoryConfig = new IsmStateFactoryConfig(mIsmStateFactoryMock);
        mIsmStateFactoryConfig.use(mHmiDisplayModeControllerMock);
        mIsmStateFactoryConfig.use(mHmiModeCommandSenderMock);
        mIsmStateFactoryConfig.use(mIgnitionCounterMock);
        mIsmStateFactoryConfig.use(mAntitheftControlProcessorMock);
        mIsmStateFactoryConfig.use(mSplashBlackScreenDisablerMock);
        mIsmStateFactoryConfig.use(mResumeSplashBlackScreenDisablerMock);
        mIsmStateFactoryConfig.use(mCpuComSenderMock);
        mIsmStateFactoryConfig.use(mCpuCommandFactoryMock);
        mIsmStateFactoryConfig.use(mHmiBlackScreenControllerMock);
        mIsmStateFactoryConfig.use(mLkFinishHandlerMock);
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigIfNullHmiDisplayModeController() {
        mIsmStateFactoryConfig.use((ISystemUiWindowsControlInterface) null);
        mIsmStateFactoryConfig.doConfig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigIfNullHmiModeCommandSender() {
        mIsmStateFactoryConfig.use((IHmiModeCommandSender) null);
        mIsmStateFactoryConfig.doConfig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigIfNullIgnitionCounter() {
        mIsmStateFactoryConfig.use((IIgnitionCounter) null);
        mIsmStateFactoryConfig.doConfig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigIfNullAntitheftControlProcessor() {
        mIsmStateFactoryConfig.use((IHmiIntentListener) null);
        mIsmStateFactoryConfig.doConfig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigIfNullSplashBlackScreenDisabler() {
        mIsmStateFactoryConfig.use((ISplashBlackScreenDisabler) null);
        mIsmStateFactoryConfig.doConfig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigIfNullResumeSplashBlackScreenDisabler() {
        mIsmStateFactoryConfig.use((IResumeSplashBlackScreenDisabler) null);
        mIsmStateFactoryConfig.doConfig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigIfNullCpuComSender() {
        mIsmStateFactoryConfig.use((ICpuComSender) null);
        mIsmStateFactoryConfig.doConfig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigIfNullCpuCommandFactory() {
        mIsmStateFactoryConfig.use((ICpuCommandFactory) null);
        mIsmStateFactoryConfig.doConfig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigIfNullBlackScreenHideNotificationListener() {
        mIsmStateFactoryConfig.use((IBlackScreenHideNotificationListener) null);
        mIsmStateFactoryConfig.doConfig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigIfNullLkFinishHandler() {
        mIsmStateFactoryConfig.use((ILkFinishedNotificationListener) null);
        mIsmStateFactoryConfig.doConfig();
    }

    @Test
    public void doConfigMustAddDisplayFullHmiStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock).addCreator(eq(DisplayFullHmi.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof DisplayFullHmi);
    }

    @Test
    public void doConfigMustAddWaitAppResumeStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock).addCreator(eq(WaitAppResume.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof WaitAppResume);
    }

    @Test
    public void doConfigMustAddWaitLkFinishStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock).addCreator(eq(WaitLkFinish.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof WaitLkFinish);
    }

    @Test
    public void doConfigMustAddReadyToDisplayFullHmiStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock)
                .addCreator(eq(ReadyToDisplayFullHmi.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof ReadyToDisplayFullHmi);
    }

    @Test
    public void doConfigMustAddReadyToDisplayStartupAnimationStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock)
                .addCreator(eq(ReadyToDisplayStartupAnimation.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof ReadyToDisplayStartupAnimation);
    }

    @Test
    public void doConfigMustAddRequestFullHmiStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock).addCreator(eq(RequestFullHmi.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof RequestFullHmi);
    }

    @Test
    public void doConfigMustAddRequestStartupAnimationInUserOnStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock)
                .addCreator(eq(RequestStartupAnimationInUserOn.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof RequestStartupAnimationInUserOn);
    }

    @Test
    public void doConfigMustAddRequestSplashInUserOnStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock)
                .addCreator(eq(RequestSplashInUserOn.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof RequestSplashInUserOn);
    }

    @Test
    public void doConfigMustAddRequestStartupAnimationInIdleStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock)
                .addCreator(eq(RequestStartupAnimationInIdle.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof RequestStartupAnimationInIdle);
    }

    @Test
    public void doConfigMustAddRequestSplashInIdleStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock)
                .addCreator(eq(RequestSplashInIdle.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof RequestSplashInIdle);
    }

    @Test
    public void doConfigMustAddRequestDoorStatusStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock)
                .addCreator(eq(RequestDoorStatus.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof RequestDoorStatus);
    }

    @Test
    public void doConfigMustAddRequestStartupAnimationInUserOffStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock)
                .addCreator(eq(RequestStartupAnimationInUserOff.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof RequestStartupAnimationInUserOff);
    }

    @Test
    public void doConfigMustAddReadyToDisplaySplashStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock)
                .addCreator(eq(ReadyToDisplaySplash.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof ReadyToDisplaySplash);
    }

    @Test
    public void doConfigMustAddHideSplashRequestedInUserOnStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock)
                .addCreator(eq(HideSplashRequestedInUserOn.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof HideSplashRequestedInUserOn);
    }

    @Test
    public void doConfigMustAddHideSplashRequestedInIdleStateIntoIsmStateFactory() {
        mIsmStateFactoryConfig.doConfig();

        verify(mIsmStateFactoryMock)
                .addCreator(eq(HideSplashRequestedInIdle.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IIsmFsmState ismFsmState = stateCreator.create(null);

        assertTrue(ismFsmState instanceof HideSplashRequestedInIdle);
    }
}
