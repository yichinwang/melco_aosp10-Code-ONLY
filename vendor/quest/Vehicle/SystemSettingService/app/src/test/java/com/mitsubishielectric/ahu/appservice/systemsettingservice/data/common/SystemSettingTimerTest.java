package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common;

import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.Handler;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SystemSettingTimer.class, LogUtility.class})
@PowerMockIgnore("org.mockito.*")
public class SystemSettingTimerTest {

    /**
     * Variable to store  object of SystemSettingTimer. */

    SystemSettingTimer mSystemSettingTimer;
    /**
     * Variable to store  object of Timer.*/
    @Mock
    Handler mHandler;

    @Mock
    LogUtility mLogUtility;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        suppress(constructor(LogUtility.class));
        suppress(methodsDeclaredIn(LogUtility.class));
        mSystemSettingTimer = new SystemSettingTimer(SystemSettingServiceConstant.IPC_TIME_TIMEOUT) {
            @Override
            public void onTimerStopped() {

            }
        };
    }
    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        mSystemSettingTimer = new SystemSettingTimer(SystemSettingServiceConstant.IPC_TIME_TIMEOUT) {
            @Override
            public void onTimerStopped() {

            }
        };
        Assert.assertNotNull(mSystemSettingTimer);
    }
    /**
     * @brief Method to test start method.
     */
    @Test
    public void test_start() {
        mSystemSettingTimer.start();
    }

    /**
     * @brief Method to test start method.
     */
    @Test
    public void test_stop() {
        mSystemSettingTimer.stop();
    }

    /**
     * @brief Method to test isRunning method.
     */
    @Test
    public void test_isRunning() {
        boolean result =  mSystemSettingTimer.isRunning();
        Assert.assertNotNull(result);
    }
    /**
     * @brief Method to test setTimeOut method.
     */
    @Test
    public void test_Handler() {
        Mockito.when(mHandler.post(any(Runnable.class))).thenAnswer(new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                ((Runnable) invocation.getArgument(0)).run();
                return null;
            }
        });
    }
}