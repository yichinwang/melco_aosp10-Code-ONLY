/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.condition;

import android.os.Handler;

import java.util.Arrays;
import java.util.Collection;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeDatabase;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@PowerMockRunnerDelegate(Parameterized.class)
@PrepareForTest({
    Handler.class,
    TBMFreeUpdateTrigger.class,
    IgnOnCounter.class,
    TBMFreeDaysCounter.class
})
public class TBMFreeUpdateTriggerTest {
    private static final String UPDATE_AVAILABLE_KEY = "update_available_key";
    private static final String UPDATE_PRIORITY_KEY = "update_priority_key";

    @Mock private Handler mockHandler;
    @Mock private PersistentStore mockPersistentStore;
    @Mock private IgnOnCounter mockIgnOnCounter;
    @Mock private TBMFreeDaysCounter mockTbmFreeDaysCounter;
    @Mock private EngModeDatabase mockEngModeDatabase;
    @Mock private FOTAStateMachine mockFOTAStateMachine;

    private boolean mCondition;
    private String mPriorityInput;
    private boolean mIsIgnCountReachInput;
    private boolean mIsTimePassedInput;


    private TBMFreeUpdateTrigger mTbmFreeUpdateTrigger;

    public TBMFreeUpdateTriggerTest(
            boolean inputCondition,
            String inputPriority,
            boolean inputIsIgnCountReach,
            boolean inputIsTimePassed) {
        mCondition = inputCondition;
        mPriorityInput = inputPriority;
        mIsIgnCountReachInput = inputIsIgnCountReach;
        mIsTimePassedInput = inputIsTimePassed;

    }

    @Parameterized.Parameters(
            name = "{index} | Condition: {0} | Priority: {1} | Ign: {2} | Time: {3}")
    public static Collection inputParameters() {
        return Arrays.asList(
                new Object[][] {
                        {false, UpdatePriority.REGULAR.name(), false, false},
                        {true, UpdatePriority.CRITICAL.name(), false, false},
                        {true, UpdatePriority.REGULAR.name(), true, false},
                        {true, UpdatePriority.REGULAR.name(), false, true},
                        {true, UpdatePriority.UNKNOWN.name(), false, false}
                });
    }

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        whenNew(TBMFreeDaysCounter.class).withAnyArguments().thenReturn(mockTbmFreeDaysCounter);
        whenNew(IgnOnCounter.class).withAnyArguments().thenReturn(mockIgnOnCounter);
        mTbmFreeUpdateTrigger = new TBMFreeUpdateTrigger(mockFOTAStateMachine, mockPersistentStore, mockEngModeDatabase);
    }

    @Test
    public void triggerUpdateIfNeeded() throws Exception {
        when(mockEngModeDatabase.getConditionCheck()).thenReturn(mCondition);
        when(mockPersistentStore.readString(anyString(), anyString())).thenReturn(mPriorityInput);
        when(mockIgnOnCounter.isMaxIgnOnEventsReached(anyBoolean())).thenReturn(mIsIgnCountReachInput);
        when(mockTbmFreeDaysCounter.isTimePassed(anyBoolean())).thenReturn(mIsTimePassedInput);

        mTbmFreeUpdateTrigger.triggerUpdateIfNeeded();
        if(mPriorityInput != UpdatePriority.UNKNOWN.name()) {
            verify(mockFOTAStateMachine).sendSMMessage(any(SMMessage.class));
        }
    }

    @Test
    public void resetUpdateTrigger() {
        mTbmFreeUpdateTrigger.resetUpdateTrigger();
        verify(mockIgnOnCounter).resetCount();
        verify(mockPersistentStore).writeString(UPDATE_PRIORITY_KEY, UpdatePriority.UNKNOWN.name());
        verify(mockPersistentStore).writeBoolean(UPDATE_AVAILABLE_KEY, false);
    }

    @Test
    public void setUpdateAvailableOnServer() {
        mTbmFreeUpdateTrigger.setUpdateAvailableOnServer(true);
        verify(mockPersistentStore).writeBoolean(UPDATE_AVAILABLE_KEY, true);
    }

    @Test
    public void isUpdateAvailableOnServer() {
        boolean value = mTbmFreeUpdateTrigger.isUpdateAvailableOnServer();
        verify(mockPersistentStore).readBoolean(UPDATE_AVAILABLE_KEY, false);
        assertFalse(value);
    }

    @Test
    public void getUpdatePriority() {
        when(mockPersistentStore.readString(anyString(), anyString())).thenReturn(mPriorityInput);
        UpdatePriority value = mTbmFreeUpdateTrigger.getUpdatePriority();
        verify(mockPersistentStore).readString(UPDATE_PRIORITY_KEY, UpdatePriority.UNKNOWN.name());
        assertEquals(UpdatePriority.valueOf(mPriorityInput), value);
    }

    @Test
    public void setUpdatePriority() {
        mTbmFreeUpdateTrigger.setUpdatePriority(UpdatePriority.valueOf(mPriorityInput));
        verify(mockPersistentStore).writeString(UPDATE_PRIORITY_KEY, mPriorityInput);
    }
}