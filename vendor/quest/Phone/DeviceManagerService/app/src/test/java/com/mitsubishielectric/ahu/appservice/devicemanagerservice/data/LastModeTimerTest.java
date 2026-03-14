package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.os.Handler;
import android.os.Looper;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

public class LastModeTimerTest {

    /**
     * Instance of LastModeTimer
     */
    @InjectMocks
    LastModeTimer mLastModeTimer;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /*
     *@brief Test case for setIsLastModeAlreadyTriggered
     */
    @Test
    public void setIsLastModeAlreadyTriggered() throws Exception {
        mLastModeTimer.setIsLastModeAlreadyTriggered(true);
    }

    /*
     *@brief Test case for setIsLastModeDeviceCapReceived
     */
    @Test
    public void setIsLastModeDeviceCapReceived() throws Exception {
        mLastModeTimer.setIsLastModeDeviceCapReceived(true);
    }

    /*
     *@brief Test case for setLastModeTimerExpired
     */
    @Test
    public void setLastModeTimerExpired() throws Exception {
        mLastModeTimer.setLastModeTimerExpired(true);
    }


    /*
     *@brief Test case for resetLastModeStatusVariables
     */
    @Test
    public void test_resetLastModeStatusVariables() throws Exception {
        mLastModeTimer.resetLastModeStatusVariables();
    }

    /*
     *@brief Test case for isIsLastModeDeviceCapReceived
     */
    @Test
    public void test_isIsLastModeDeviceCapReceived() {
        mLastModeTimer.isIsLastModeDeviceCapReceived();
    }

    @Test
    public void test_getLastModeTimerHandler() {
        mLastModeTimer.getLastModeTimerHandler();
    }

    @Test
    public void test_isIsLastModeAlreadyTriggered() {
        mLastModeTimer.isIsLastModeAlreadyTriggered();
    }

    @Test
    public void test_isLastModeTimerExpired() {
        mLastModeTimer.isLastModeTimerExpired();
    }

    @Test
    public void test_setLastModeTimerHandler() {
        Handler mLastModeTimerHandler = mock(Handler.class);
        setPrivateField("mLastModeTimerHandler",mLastModeTimerHandler);
        mLastModeTimer.setLastModeTimerHandler(mLastModeTimerHandler);
    }

    private void setPrivateField(String mLastModeTimerHandler, Handler mLastModeTimerHandler1) {
    }
}
