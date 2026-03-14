package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Calendar;

import static org.junit.Assert.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;
@RunWith(PowerMockRunner.class)
@PrepareForTest({CompassIpcDateTimeNotification.class, AbstractCommand.class})
@PowerMockIgnore("org.mockito.*")
public class CompassIpcDateTimeNotificationTest {
    CompassIpcDateTimeNotification mCompassIpcDateTimeNotification;
    /**
     * Member variable to hold the instance Secure time
     */
    private int[] mGpsTime;

    /**
     * Member variable to hold the instance of TimeAndDate details.
     */
    private TimeAndDate mTimeAndDate = null;
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mGpsTime = new int[] {SystemSettingServiceConstant.DEFAULT_YEAR,
                SystemSettingServiceConstant.DEFAULT_MONTH + SystemSettingServiceConstant.INITIAL_VALUE_ONE,
                SystemSettingServiceConstant.DEFAULT_DAY, SystemSettingServiceConstant.DEFAULT_HOUR,
                SystemSettingServiceConstant.DEFAULT_MINUTE, SystemSettingServiceConstant.DEFAULT_INT_VALUE};
        Calendar currentHuTime = Calendar.getInstance();
        mTimeAndDate = new TimeAndDate(
                currentHuTime.get(Calendar.YEAR),
                (currentHuTime.get(Calendar.MONTH) + SystemSettingServiceConstant.INITIAL_VALUE_ONE),
                currentHuTime.get(Calendar.DATE),
                currentHuTime.get(Calendar.HOUR_OF_DAY),
                currentHuTime.get(Calendar.MINUTE));
        mCompassIpcDateTimeNotification = new CompassIpcDateTimeNotification(mGpsTime,mTimeAndDate);
    }
    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        CompassIpcDateTimeNotification result = new CompassIpcDateTimeNotification(mGpsTime,mTimeAndDate);
        Assert.assertNotNull(result);
    }
}