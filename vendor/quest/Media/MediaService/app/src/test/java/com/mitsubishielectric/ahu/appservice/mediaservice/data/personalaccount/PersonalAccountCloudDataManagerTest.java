/**
 * @file        PersonalAccountCloudDataManagerTest.java
 * @brief       This file contains the Junit test cases for PersonalAccountManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi TM
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount;

import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.PERSONAL_ACCOUNT_CLOUD_ACC_DATA_LOADED;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        IPersonalAccountListenerService.Stub.class, LogUtility.class,
        JSONObject.class,
        PersonalAccountCloudDataManager.class, PersonalAccountConnectedProfileListener.class})
public class PersonalAccountCloudDataManagerTest {

    /**
     * Instance of PersonalAccountCloudDataManager
     */
    private PersonalAccountCloudDataManager mPersonalAccountCloudDataManager;

    /**
     * Instance of PersonalAccountManager
     */
    @Mock
    private PersonalAccountManager mPersonalAccountManager;

    /**
     * Instance of IPersonalAccountListenerService.Stub
     */
    @Mock
    IPersonalAccountListenerService.Stub mIPersonalAccountListenerService;
    @Mock
    private JSONObject jsonObject;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
//        PowerMockito.mockStatic(JSONObject.class);
        LogUtility logUtility = Mockito.mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        PowerMockito.mockStatic(PersonalAccountConnectedProfileListener.class);
        PowerMockito.mockStatic(IPersonalAccountListenerService.Stub.class);
        MockitoAnnotations.initMocks(this);
        mPersonalAccountCloudDataManager = PersonalAccountCloudDataManager.getInstance();
        Whitebox.setInternalState(mPersonalAccountCloudDataManager, "mJsonCouldData", jsonObject);
    }

    /**
     * @brief Method to test init
     */
    @Test
    public void test_init() throws NoSuchFieldException {
        IPersonalAccountListenerService personalAccountListenerService = mock(IPersonalAccountListenerService.class);
        mPersonalAccountCloudDataManager.init(personalAccountListenerService);
    }

    /**
     * @brief Method to test unregisterCallbackForCloudData
     */
    @Test
    public void test_unregisterCallbackForCloudData() {
        mPersonalAccountCloudDataManager.unregisterCallbackForCloudData();
    }

    /**
     * @brief Method to test notifyProfilePropertyChangeFromCloud for Valid profile data
     */
    @Test
    public void test_notifyProfilePropertyChangeFromCloud_ValidData() throws Exception {
        PersonalAccountConnectedProfileListener.IPersonalAccountConnectedProfileListener profileListener
                = Whitebox.getInternalState(mPersonalAccountCloudDataManager, "mPersonaAccConnectedProfileListener");
        String profleData = "{\"Profile_Username\":\"makvine\",\"102\":\"1\",\"100\":\"" +
                "1503\",\"160\":\"1\",\"4\":\"5\",\"2\":\"6\",\"3\":\"7\",\"5\":\"6\"" +
                ",\"7\":\"7\",\"8\":\"9\",\"6\":\"5\",\"290\":\"6\",\"" +
                "Balance_Fade\":\"{\\\"settings_balance\\\":\\\"8\\\"," +
                "\\\"settings_fade\\\":\\\"8\\\"}\"," +
                "\"Equalizer_Treble\":\"13\",\"Equalizer_Mid\":\"5\",\"Equalizer_Bass\":\"5\"," +
                "\"Surround_Sound\":\"3\",\"Speed_Adjusted_Volume\":\"1\",\"Auto_Play\":\"2\"}";
        profileListener.notifyProfilePropertyChangeFromCloud(profleData);
    }

    /**
     * @brief Method to test notifyProfilePropertyChangeFromCloud for invalid Profile data
     */
    @Test
    public void test_notifyProfilePropertyChangeFromCloud_InvalidData() throws Exception {
        PersonalAccountConnectedProfileListener.IPersonalAccountConnectedProfileListener profileListener
                = Whitebox.getInternalState(mPersonalAccountCloudDataManager, "mPersonaAccConnectedProfileListener");
        String profleData = "{\"Profile_Username\":\"makvine\",\"102\":\"1\",\"100\":\"" +
                "1503\",\"160\":\"1\",\"4\":\"5\",\"2\":\"6\",\"3\":\"7\",\"5\":\"6\"" +
                ",\"7\":\"7\",\"8\":\"9\",\"6\":\"5\",\"290\":\"6\",\"" +
                "Balance_Fade\":\"{\\\"settings_balance\\\":\\\"8\\\"," +
                "\\\"settings_fade\\\":\\\"10\\\"}\"," +
                "\"Equalizer_Treble\":\"13\",\"Equalizer_Mid\":\"10\",\"Equalizer_Bass\":\"10\"," +
                "\"Surround_Sound\":\"3\",\"Speed_Adjusted_Volume\":\"4\",\"Auto_Play\":\"2\"}";
        profileListener.notifyProfilePropertyChangeFromCloud(profleData);
    }

    /**
     * @brief Method to test notifyProfilePropertyChanges
     */
    @Test
    public void test_notifyProfilePropertyChanges() throws Exception {
        PersonalAccountConnectedProfileListener.IPersonalAccountConnectedProfileListener profileListener
                = Whitebox.getInternalState(mPersonalAccountCloudDataManager, "mPersonaAccConnectedProfileListener");
        profileListener.notifyProfilePropertyChanges(PERSONAL_ACCOUNT_CLOUD_ACC_DATA_LOADED);
    }
}
