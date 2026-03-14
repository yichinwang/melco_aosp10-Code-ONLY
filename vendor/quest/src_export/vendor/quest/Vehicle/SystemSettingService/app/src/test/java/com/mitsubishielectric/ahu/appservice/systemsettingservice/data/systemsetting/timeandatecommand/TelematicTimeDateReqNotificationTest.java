package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Calendar;

@RunWith(PowerMockRunner.class)
@PrepareForTest({TelematicTimeDateReqNotification.class, AbstractCommand.class})
@PowerMockIgnore("org.mockito.*")
public class TelematicTimeDateReqNotificationTest {
    /**
     * Variable to store object of TelematicTimeDateReqNotification.
     */
    TelematicTimeDateReqNotification mTelematicTimeDateReqNotification;
    /**
     * Member variable to hold the instance of TimeAndDate details.
     */
    private TimeAndDate mTimeAndDate = null;

    @Mock
    LogUtility mLogUtility;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        mTelematicTimeDateReqNotification = new TelematicTimeDateReqNotification();
    }
    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        TelematicTimeDateReqNotification result = new TelematicTimeDateReqNotification();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test Parameterized constructor method.
     */
    @Test
    public void test_OutSideRtcSetRequest_TimeAndDate() {
        Calendar currentHuTime = Calendar.getInstance();
        mTimeAndDate = new TimeAndDate(
                currentHuTime.get(Calendar.YEAR),
                (currentHuTime.get(Calendar.MONTH) + SystemSettingServiceConstant.INITIAL_VALUE_ONE),
                currentHuTime.get(Calendar.DATE),
                currentHuTime.get(Calendar.HOUR_OF_DAY),
                currentHuTime.get(Calendar.MINUTE));
        mTelematicTimeDateReqNotification = new TelematicTimeDateReqNotification(mTimeAndDate);
    }
}