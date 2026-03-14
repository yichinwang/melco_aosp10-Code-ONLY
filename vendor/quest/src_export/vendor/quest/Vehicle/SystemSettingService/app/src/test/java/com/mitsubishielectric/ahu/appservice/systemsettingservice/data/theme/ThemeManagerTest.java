package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.theme;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.IMeaaThemeManagerService;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.thememanager.MeaaTheme;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Timer;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ThemeManager.class,LogUtility.class, Timer.class})
//@PowerMockIgnore("org.mockito.*")
public class ThemeManagerTest {

    /**
     * Variable to store object of ThemeManager
     */
    @Mock
    ThemeManager mThemeManager;

//    @Mock
//    SystemSettingManager mSysManager;

    /**
     * Variable to store object of Context
     */
    @Mock
    Context mContext;

    @Mock
    LogUtility mLogUtility;

    @Mock
    IMeaaThemeManagerService iMeaaThemeManagerService;

    /**
     * @brief Private Method used to initialize the data members in TripBWidgetModel class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mThemeManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mThemeManager, value);

    }
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(Timer.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.TEST_LOG_FUNCTION_ID)).thenAnswer((Answer<LogUtility>) invocation -> mLogUtility);
        when(ThemeManager.getInstance()).thenReturn(mThemeManager);
       // mSysManager = mock(SystemSettingManager.class);
       // when(SystemSettingManager.getInstance()).thenReturn(mSysManager);
        mThemeManager = ThemeManager.getInstance();
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        ThemeManager result = ThemeManager.getInstance();
        Assert.assertNotNull(result);
    }
    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_init() throws Exception{
        setPrivateField("mContext",mContext);
        mThemeManager.init(mContext);
    }

    /**
     * @brief Method to test enableTheme method.
     */
    @Test
    public void test_enableTheme() throws Exception{
        mThemeManager.enableTheme(0,null,0,0,true);

    }

    /**
     * @brief Method to test setThemeMode method.
     */
    @Test
    public void test_setThemeMode() throws Exception{
        mThemeManager.setThemeMode(0);
    }


    /**
     * @brief Method to test setAutoThemeMode method.
     */
    @Test
    public void test_setAutoThemeMode() throws Exception{
        mThemeManager.setAutoThemeMode(0);
    }


/**
     * @brief Method to test getActiveTheme method.
     */
    @Test
    public void test_getVcSpecialPackageValue1() throws Exception{
        mThemeManager.getVcSpecialPackageValue(null);
    }


    /**
     * @brief Method to test getActiveTheme method.
     */
    @Test
    public void test_getActiveTheme() throws Exception{
        MeaaTheme meaaTheme = mThemeManager.getActiveTheme();
        Assert.assertEquals(meaaTheme,0);
    }


    /**
     * @brief Method to test getAllThemesInTheSystem method.
     */
    @Test
    public void test_getAllThemesInTheSystem() throws Exception{
        List<MeaaTheme> meaaTheme = mThemeManager.getAllThemesInTheSystem();
        Assert.assertEquals(meaaTheme,0);
    }



    /**
     * @brief Method to test getAllThemesForVehicleModel method.
     */
    @Test
    public void test_getAllThemesForVehicleModel() throws Exception{
        List<MeaaTheme> meaaTheme = mThemeManager.getAllThemesForVehicleModel("Toro",0);
        Assert.assertEquals(meaaTheme,0);
    }




}