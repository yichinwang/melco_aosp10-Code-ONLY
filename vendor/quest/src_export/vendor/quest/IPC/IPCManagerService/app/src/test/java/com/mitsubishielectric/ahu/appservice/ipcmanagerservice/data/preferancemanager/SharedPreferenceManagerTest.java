package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.preferancemanager;

import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.permission.PermissionChecker;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.HashMap;

import static org.junit.Assert.*;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Junit test class for the SharedPreferenceManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SharedPreferenceManager.class})
public class SharedPreferenceManagerTest {

    /**
     * Member variable to hold the instance of SharedPreferenceManager
     */
    @Mock
    SharedPreferenceManager sharedPreferenceManager;

    /**
     * Member variable to hold the instance of Context
     */
    @Mock
    Context context;

    /**
     * Member variable to hold the instance of SharedPreferences
     */
    @Mock
    SharedPreferences sharedPreferences;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        sharedPreferenceManager = SharedPreferenceManager.getInstance(context);
    }

    /**
     * @brief Method to check isStoredValuePresent.
     */
    @Test
    public void test_isStoredValuePresent() {
        Whitebox.setInternalState(sharedPreferenceManager, "mPreferences", sharedPreferences);
        when(context.getSharedPreferences(IpcServiceManagerConstants.SHARED_PREFERENCE_NAME,
                Context.MODE_PRIVATE)).thenReturn(sharedPreferences);
        sharedPreferenceManager.isStoredValuePresent();
    }

    /**
     * @brief Method to check getAllDataFromPreference.
     */
    @Test
    public void test_getAllDataFromPreference() {
        Whitebox.setInternalState(sharedPreferenceManager, "mPreferences", sharedPreferences);
        when(context.getSharedPreferences(IpcServiceManagerConstants.SHARED_PREFERENCE_NAME,
                Context.MODE_PRIVATE)).thenReturn(sharedPreferences);
        sharedPreferenceManager.getAllDataFromPreference();
    }

    /**
     * @brief Method to check storeDataToPreference.
     */
    @Test
    public void test_storeDataToPreference() {
        HashMap<String, Integer> mapToStore = new HashMap<>();
        sharedPreferenceManager.storeDataToPreference(mapToStore);
    }
}