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
@PrepareForTest({TimeAndDateForWl.class, AbstractCommand.class})
@PowerMockIgnore("org.mockito.*")
public class TimeAndDateForWlTest {
    /**
     * Member variable to hold the instance of TimeAndDateForWl details.
     */
    TimeAndDateForWl mTimeAndDate = null;

    /**
     * Member variable to hold the value of state.
     */
    byte mState;

    /**
     * Member variable to hold the value of data.
     */
    int[] data;

    @Mock
    LogUtility mLogUtility;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        Calendar currentHuTime = Calendar.getInstance();
        mTimeAndDate = new TimeAndDateForWl(
                currentHuTime.get(Calendar.YEAR),
                (currentHuTime.get(Calendar.MONTH) + SystemSettingServiceConstant.INITIAL_VALUE_ONE),
                currentHuTime.get(Calendar.DATE),
                currentHuTime.get(Calendar.HOUR_OF_DAY),
                currentHuTime.get(Calendar.MINUTE));
        data = new int[5];
        data[0] = currentHuTime.get(Calendar.YEAR);
        data[1] = currentHuTime.get(Calendar.MONTH);
        data[2] = currentHuTime.get(Calendar.DATE);
        data[3] = currentHuTime.get(Calendar.HOUR_OF_DAY);
        data[4] = currentHuTime.get(Calendar.MINUTE);
        mState = 0;
        mTimeAndDate = new TimeAndDateForWl( data[0],data[1],data[2],data[3],data[4]);

    }

    /**
     * @brief Method to test getInstance_I method.
     */
    @Test
    public void test_getInstance_I() {
        TimeAndDateForWl result =  new TimeAndDateForWl( data[0],data[1],data[2],data[3],data[4]);
        Assert.assertNotNull(result);
    }
    /**
     * @brief Method to test getInstance_II method.
     */
    @Test
    public void test_getInstance_II() {
        TimeAndDateForWl result = new TimeAndDateForWl(data,mState);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test test_get_Set_Year method.
     */
    @Test
    public void test_get_set_Year() {
        mTimeAndDate.setYear(data[0]);
        int result = mTimeAndDate.getYear();
        Assert.assertEquals(data[0],result);
    }

    /**
     * @brief Method to test test_get_set_Year_1 method.
     */
    @Test
    public void test_get_set_Year_1() {
        mTimeAndDate.setYear1((byte) data[0]);
        int result = mTimeAndDate.getYear1();
        Assert.assertEquals((byte)data[0],result);
    }
    /**
     * @brief Method to test test_get_set_Year_2 method.
     */
    @Test
    public void test_get_set_Year_2() {
        mTimeAndDate.setYear2((byte) data[0]);
        int result = mTimeAndDate.getYear2();
        Assert.assertEquals((byte)data[0],result);
    }
    /**
     * @brief Method to test test_get_set_Year_3 method.
     */
    @Test
    public void test_get_set_Year_3() {
        mTimeAndDate.setYear3((byte) data[0]);
        int result = mTimeAndDate.getYear3();
        Assert.assertEquals((byte)data[0],result);
    }
    /**
     * @brief Method to test test_get_set_Year_4 method.
     */
    @Test
    public void test_get_set_Year_4() {
        mTimeAndDate.setYear4((byte) data[0]);
        int result = mTimeAndDate.getYear4();
        Assert.assertEquals((byte)data[0],result);
    }

    /**
     * @brief Method to test get_set_Month method.
     */
    @Test
    public void test_get_set_Month() {
        mTimeAndDate.setMonth((byte) data[1]);
        int result = mTimeAndDate.getMonth();
        Assert.assertEquals(data[1],result);
    }

    /**
     * @brief Method to test test_get_set_Month1 method.
     */
    @Test
    public void test_get_set_Month1() {
        mTimeAndDate.setMonth1((byte) data[1]);
        int result = mTimeAndDate.getMonth1();
        Assert.assertEquals(data[1],result);
    }
    /**
     * @brief Method to test test_get_set_Month2 method.
     */
    @Test
    public void test_get_set_Month2() {
        mTimeAndDate.setMonth2((byte) data[1]);
        int result = mTimeAndDate.getMonth2();
        Assert.assertEquals(data[1],result);
    }


    /**
     * @brief Method to test get_set_Day method.
     */
    @Test
    public void test_get_set_Day() {
        mTimeAndDate.setDay((byte) data[2]);
        int result = mTimeAndDate.getDay();
        Assert.assertEquals(data[2],result);
    }
    /**
     * @brief Method to test test_get_set_Day1 method.
     */
    @Test
    public void test_get_set_Day1() {
        mTimeAndDate.setDay1((byte) data[2]);
        int result = mTimeAndDate.getDay1();
        Assert.assertEquals(data[2],result);
    }
    /**
     * @brief Method to test test_get_set_Day2 method.
     */
    @Test
    public void test_get_set_Day2() {
        mTimeAndDate.setDay2((byte) data[2]);
        int result = mTimeAndDate.getDay2();
        Assert.assertEquals(data[2],result);
    }

    /**
     * @brief Method to test get_set_Hour method.
     */
    @Test
    public void test_get_set_Hour() {
        mTimeAndDate.setHour((byte)data[3]);
        int result = mTimeAndDate.getHour();
        Assert.assertEquals(data[3],result);
    }

    /**
     * @brief Method to test get_set_Hour1 method.
     */
    @Test
    public void test_get_set_Hour1() {
        mTimeAndDate.setHour1((byte)data[3]);
        int result = mTimeAndDate.getHour1();
        Assert.assertEquals(data[3],result);
    }
    /**
     * @brief Method to test get_set_Hour method.
     */
    @Test
    public void test_get_set_Hour2() {
        mTimeAndDate.setHour2((byte)data[3]);
        int result = mTimeAndDate.getHour2();
        Assert.assertEquals(data[3],result);
    }
    /**
     * @brief Method to test test_get_set_Minute method.
     */
    @Test
    public void test_get_set_Minute() {
        mTimeAndDate.setMinute((byte)data[4]);
        int result = mTimeAndDate.getMinute();
        Assert.assertEquals(data[4],result);
    }
    /**
     * @brief Method to test test_get_set_Minute1 method.
     */
    @Test
    public void test_get_set_Minute1() {
        mTimeAndDate.setMinute1((byte)data[4]);
        int result = mTimeAndDate.getMinute1();
        Assert.assertEquals(data[4],result);
    }
    /**
     * @brief Method to test test_get_set_Minute2 method.
     */
    @Test
    public void test_get_set_Minute2() {
        mTimeAndDate.setMinute2((byte)data[4]);
        int result = mTimeAndDate.getMinute2();
        Assert.assertEquals(data[4],result);
    }

    /**
     * @brief Method to test get_set_State method.
     */
    @Test
    public void test_get_set_State() {
        mTimeAndDate.setState((byte)0);
        int result = mTimeAndDate.getState();
        Assert.assertEquals(0,result);
    }

    /**
     * @brief Method to test getGpsYearHigh method.
     */
    @Test
    public void test_get_set_GpsYearHigh() {
        mTimeAndDate.setGpsYearHigh((byte) data[0]);
        int result = mTimeAndDate.getGpsYearHigh();
        Assert.assertEquals((byte)data[0],result);
    }

    /**
     * @brief Method to test GpsSecondHigh method.
     */
    @Test
    public void test_get_set_GpsSecondHigh() {
        mTimeAndDate.setGpsSecondHigh((byte) data[0]);
        int result = mTimeAndDate.getGpsSecondHigh();
        Assert.assertEquals((byte)data[0],result);
    }

    /**
     * @brief Method to test test_get_set_GpsYearLow method.
     */
    @Test
    public void test_get_set_GpsYearLow() {
        mTimeAndDate.setGpsYearLow((byte) data[0]);
        int result = mTimeAndDate.getGpsYearLow();
        Assert.assertEquals((byte)data[0],result);
    }

    /**
     * @brief Method to test test_get_set_GpsSecondLow method.
     */
    @Test
    public void test_get_set_GpsSecondLow() {
        mTimeAndDate.setGpsSecondLow((byte) data[0]);
        int result = mTimeAndDate.getGpsSecondLow();
        Assert.assertEquals((byte)data[0],result);
    }

    /**
     * @brief Method to test test_get_set_GpsMonth method.
     */
    @Test
    public void test_get_set_GpsMonth() {
        mTimeAndDate.setGpsMonth((byte) data[1]);
        int result = mTimeAndDate.getGpsMonth();
        Assert.assertEquals(data[1],result);
    }
    /**
     * @brief Method to test test_get_set_GpsDay method.
     */
    @Test
    public void test_get_set_GpsDay() {
        mTimeAndDate.setGpsday((byte) data[2]);
        int result = mTimeAndDate.getGpsDay();
        Assert.assertEquals(data[2],result);
    }

    /**
     * @brief Method to test test_get_set_GpsHour method.
     */
    @Test
    public void test_get_set_GpsHour() {
        mTimeAndDate.setGpsHour((byte)data[3]);
        int result = mTimeAndDate.getGpsHour();
        Assert.assertEquals(data[3],result);
    }

    /**
     * @brief Method to test test_get_set_Minute1 method.
     */
    @Test
    public void test_get_set_Gps_Minute() {
        mTimeAndDate.setGpsMinute((byte)data[4]);
        int result = mTimeAndDate.getGpsMinute();
        Assert.assertEquals(data[4],result);
    }

}