/**
 * @file PersonalAccountServiceTest.java
 * @brief test case for PersonalAccountServiceCallback.class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Shimly Ramesh.
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.FCAProfile;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudInterface;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Arrays;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static org.mockito.Mockito.*;

/**
 * @brief Junit Test class for PersonalAccountCloudInterface.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountCloudInterfaceTest.class, PersonalAccountManager.class})
public class PersonalAccountCloudInterfaceTest {

    /**
     * Instance of PersonalAccountManager class
     */
    @Mock
    PersonalAccountManager mPersonalAccountManagerInstance;

    /**
     * Instance of PersonalAccountCloudInterface class
     */
    @InjectMocks
    PersonalAccountCloudInterface personalAccountCloudInterface;

    /**
     * @brief Method to set up the instances
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.when(PersonalAccountManager.getAccountManagerInstance()).thenReturn(mPersonalAccountManagerInstance);
        personalAccountCloudInterface = new PersonalAccountCloudInterface();
    }

    /**
     * @throws Exception exception
     * @brief Method to test getDownloadSyncType
     */
    @Test
    public void testGetDownloadSyncType() throws Exception {
        when(mPersonalAccountManagerInstance.getDownloadSyncType()).thenReturn(DATA_VALUE_ZERO);

        int result = personalAccountCloudInterface.getDownloadSyncType();
        Assert.assertEquals(DATA_VALUE_ZERO, result);
    }

    /**
     * @throws Exception exception
     * @brief Method to test setDownloadSyncType
     */
    @Test
    public void testSetDownloadSyncType() throws Exception {
        when(mPersonalAccountManagerInstance.setDownloadSyncType(anyInt())).thenReturn(true);

        boolean result = personalAccountCloudInterface.setDownloadSyncType(DATA_VALUE_ZERO);
        Assert.assertEquals(true, result);
    }

    /**
     * @throws Exception exception
     * @brief Method to test getUploadSyncType
     */
    @Test
    public void testGetUploadSyncType() throws Exception {
        when(mPersonalAccountManagerInstance.getUploadSyncType()).thenReturn(DATA_VALUE_ZERO);

        int result = personalAccountCloudInterface.getUploadSyncType();
        Assert.assertEquals(DATA_VALUE_ZERO, result);
    }

    /**
     * @throws Exception exception
     * @brief Method to test setUploadSyncType
     */
    @Test
    public void testSetUploadSyncType() throws Exception {
        when(mPersonalAccountManagerInstance.setUploadSyncType(anyInt())).thenReturn(true);

        boolean result = personalAccountCloudInterface.setUploadSyncType(0);
        Assert.assertEquals(true, result);
    }

    @Test
    public void setAllProfileData() {
        try {
            personalAccountCloudInterface.setAllProfileData("");
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * @throws Exception exception
     * @brief Method to test getAllProfileData
     */
    @Test
    public void testGetAllProfileData() throws Exception {
        String result = personalAccountCloudInterface.getAllProfileData();
        Assert.assertNull(result);
    }

    /**
     * @throws Exception exception
     * @brief Method to test getCurrentProfile
     */
    @Test
    public void testGetCurrentProfile() throws Exception {
        when(mPersonalAccountManagerInstance.getCurrentFcaProfile()).thenReturn(new FCAProfile());

        FCAProfile result = personalAccountCloudInterface.getCurrentProfile();
    }

    /**
     * @throws Exception exception
     * @brief Method to test getProfileList
     */
    @Test
    public void testGetProfileList() throws Exception {
        when(mPersonalAccountManagerInstance.getFcaProfileList()).thenReturn(Arrays.<FCAProfile>asList(new FCAProfile()));

        List<FCAProfile> result = personalAccountCloudInterface.getProfileList();
    }

    /**
     * @brief Method to test Interfase
     */
    @Test
    public void testAsInterface() {
        IPersonalAccountCloudInterface result = PersonalAccountCloudInterface.asInterface(null);
        Assert.assertEquals(null, result);
    }
}
