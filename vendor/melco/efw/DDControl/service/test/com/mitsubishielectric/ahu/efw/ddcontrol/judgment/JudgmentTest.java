/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static junit.framework.TestCase.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.logger.IJudgmentDecisionLogger;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class JudgmentTest {
    @Mock private IJudgmentDecisionLogger iJudgmentDecisionLoggerMock;

    @Mock private JudgmentStateChangeListener listener;

    private final EJudgmentType judgmentType = EJudgmentType.Type1;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    private Judgment uut;

    @Before
    public void setup() {
        uut = new Judgment(listener, judgmentType, iJudgmentDecisionLoggerMock);
    }

    // Initital state should be ERestrictionState.NOT_RESTRICTED by default
    @Test
    public void testInitialState() {
        final ERestrictionState stateBefore = uut.getState();
        assertEquals(ERestrictionState.NOT_RESTRICTED, stateBefore);
    }

    @Test
    public void testGetStateWhenStateChanged() {
        // Act
        uut.updateState(ERestrictionState.RESTRICTED);

        // Assert
        verify(listener, times(1))
                .onStateChanged(EJudgmentType.Type1, ERestrictionState.RESTRICTED);
    }

    @Test
    public void testJudgmentStateNotChanged() {
        // Act
        uut.updateState(ERestrictionState.NOT_RESTRICTED);

        // Assert
        verifyZeroInteractions(listener);
    }

    @Test
    public void testGetRestrictionStateDuringDisable() {
        // state -> INITIAL
        uut.updateState(ERestrictionState.RESTRICTED);
        // state -> RESTRICTED
        uut.setDisabled(true);
        // state -> RESTRICTED, notification -> NOT_RESTRICTED
        assertEquals(ERestrictionState.NOT_RESTRICTED, uut.getState());
    }

    @Test
    public void testRestrictionIsRestrictedDuringDisabled() {
        // state -> INITIAL
        uut.updateState(ERestrictionState.RESTRICTED);
        // state -> RESTRICTED
        uut.setDisabled(true);
        // state -> RESTRICTED, notification -> NOT_RESTRICTED
        uut.updateState(ERestrictionState.NOT_RESTRICTED);
        // state -> NOT_RESTRICTED, NO_NOTIFICATION
        uut.updateState(ERestrictionState.RESTRICTED);
        // state -> RESTRICTED, NO_NOTIFICATION
        uut.setDisabled(false);
        // state -> RESTRICTED

        verify(listener, times(2))
                .onStateChanged(EJudgmentType.Type1, ERestrictionState.RESTRICTED);

        verify(listener, times(1))
                .onStateChanged(EJudgmentType.Type1, ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void testRestrictionIsNotRestrictedDuringDisabled() {
        // state -> INITIAL
        uut.updateState(ERestrictionState.NOT_RESTRICTED);
        // state -> NOT_RESTRICTED, NO_NOTIFICATION
        uut.setDisabled(true);
        // state -> NOT_RESTRICTED, NO_NOTIFICATION
        uut.updateState(ERestrictionState.RESTRICTED);
        // state -> RESTRICTED, NO_NOTIFICATION
        uut.updateState(ERestrictionState.NOT_RESTRICTED);
        // state -> NOT_RESTRICTED, NO_NOTIFICATION
        uut.setDisabled(false);
        // state -> NOT_RESTRICTED, NO_NOTIFICATION

        verifyZeroInteractions(listener);
    }

    @Test
    public void testRestrictionChangedToNotRestrictedDuringDisabled() {
        // state -> INITIAL
        uut.updateState(ERestrictionState.RESTRICTED);
        // state -> RESTRICTED
        uut.setDisabled(true);
        // state -> RESTRICTED, notification -> NOT_RESTRICTED
        uut.updateState(ERestrictionState.NOT_RESTRICTED);
        // state -> RESTRICTED, NO_NOTIFICATION
        uut.setDisabled(false);
        // state -> NOT_RESTRICTED -> NO_NOTIFICATION

        verify(listener, times(1))
                .onStateChanged(EJudgmentType.Type1, ERestrictionState.RESTRICTED);

        verify(listener, times(1))
                .onStateChanged(EJudgmentType.Type1, ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void setDisabledTwiceCheckOnStateChangedNotCalledTest() {
        final boolean disabled = true;
        uut.setDisabled(disabled);
        uut.setDisabled(disabled);
        Assert.assertEquals(Whitebox.getInternalState(uut, "mIsDisabled"), disabled);

        final EJudgmentType judgmentType = Whitebox.getInternalState(uut, "mJudgmentType");
        verify(listener, times(0)).onStateChanged(judgmentType, ERestrictionState.NOT_RESTRICTED);
    }
}
