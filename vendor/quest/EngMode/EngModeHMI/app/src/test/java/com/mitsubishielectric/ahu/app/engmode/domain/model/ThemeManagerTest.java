package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;

import com.mitsubishielectric.ahu.thememanager.MeaaTheme;
import com.mitsubishielectric.ahu.thememanager.MeaaThemeManagerService;
import com.mitsubishielectric.ahu.thememanager.ThemeManagerServiceConnector;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ThemeManager.class, ThemeManagerServiceConnector.class, MeaaThemeManagerService.class})
public class ThemeManagerTest {

    /**
     * variable to store object of ThemeManager
     */
    ThemeManager mThemeManager;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of Connector.
     */
    Object mConnectorObject;

    /**
     * Instance of ThemeManagerServiceConnector.
     */
    @Mock
    ThemeManagerServiceConnector mThemeManagerServiceConnector;

    /**
     * Instance of MeaaThemeManagerService.
     */
    @Mock
    MeaaThemeManagerService mMeaaThemeManagerService;

    /**
     * Instance of MeaaTheme.
     */
    List<MeaaTheme> mThemeList = new ArrayList<MeaaTheme>() {};


    /**
     * @brief Test case to check setField
     */
    private Object setField(String fieldName) throws Exception {
        Field privateField = mThemeManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        return privateField.get(mThemeManager);
    }

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ThemeManagerServiceConnector.class);
        when(ThemeManagerServiceConnector.getInstance(mContext)).thenReturn(mThemeManagerServiceConnector);
        mThemeManager = ThemeManager.getInstance(mContext);
        mConnectorObject = setField("mConnector");
    }

    /**
     * Method to test installTheme method
     */
    @Test
    public void test_installTheme() {
        mThemeList.add(0, null);
        Whitebox.setInternalState(mThemeManager, "mThemeList", mThemeList);
        mThemeManager.installTheme(0);
    }

    /**
     * Method to test getActiveTheme method
     */
    @Test
    public void test_getActiveTheme() throws Exception {
        Whitebox.setInternalState(mThemeManager, "mMeaaThemeManagerService", mMeaaThemeManagerService);
        mThemeManager.getActiveTheme();
    }

    /**
     * Method to test getAllInstallThemes method
     */
    @Test
    public void test_getAllInstallThemes() {
        mThemeManager.getAllInstallThemes();
    }

    /**
     * Method to test getAllInstallThemes method
     */
    @Test
    public void test_getAllInstallThemes_else() throws Exception {
        mThemeManager.getAllInstallThemes();
        Field privateF = mThemeManager.getClass().getDeclaredField("mMeaaThemeManagerService");
        privateF.setAccessible(true);
        privateF.set(mThemeManager, null);
        when(mMeaaThemeManagerService.getAllThemesInTheSystem()).thenReturn(null);
        mThemeManager.getAllInstallThemes();
    }

    /**
     * Method to test onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        MeaaThemeManagerService meaaThemeManagerService = mock(MeaaThemeManagerService.class);
        Whitebox.invokeMethod(mConnectorObject, "onServiceConnected", meaaThemeManagerService);
    }

    /**
     * Method to test onServiceDisconnected method
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        Whitebox.invokeMethod(mConnectorObject, "onServiceDisconnected");
    }


}