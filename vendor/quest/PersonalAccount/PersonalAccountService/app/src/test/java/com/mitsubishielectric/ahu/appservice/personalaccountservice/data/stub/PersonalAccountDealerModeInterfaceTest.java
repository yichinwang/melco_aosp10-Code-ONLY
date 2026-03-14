package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountDealerModeInterface;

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

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.when;

/**
 * @brief Junit Test class for PersonalAccountDealerModeInterface.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountDealerModeInterface.class, PersonalAccountManager.class})
public class PersonalAccountDealerModeInterfaceTest {

    /**
     * Instance of PersonalAccountManager class
     */
    @Mock
    PersonalAccountManager mPersonalAccountManagerInstance;

    /**
     * Instance of PersonalAccountDealerModeInterface class
     */
    @InjectMocks
    PersonalAccountDealerModeInterface personalAccountDealerModeInterface;

    /**
     * @brief Method to set up the instances
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.mockStatic(PersonalAccountEnggModeInterface.class);

        PowerMockito.when(PersonalAccountManager.getAccountManagerInstance()).thenReturn(mPersonalAccountManagerInstance);
        personalAccountDealerModeInterface = new PersonalAccountDealerModeInterface();
    }

    /**
     * @brief Method to test importDataFromDealerMode
     */
    @Test
    public void testImportDataFromDealerMode() throws Exception {
        when(mPersonalAccountManagerInstance.processImportedDataFromDealerMode(anyString())).thenReturn("processImportedDataFromDealerModeResponse");

        personalAccountDealerModeInterface.importDataFromDealerMode("value");
    }

    /**
     * @brief Method to test importDataFromDealerMode with no value case
     */
    @Test
    public void testImportDataFromDealerMode_Empty() throws Exception {
        when(mPersonalAccountManagerInstance.processImportedDataFromDealerMode(anyString())).thenReturn("processImportedDataFromDealerModeResponse");

        personalAccountDealerModeInterface.importDataFromDealerMode("");
    }

    /**
     * @brief Method to test fetchOtherModuleDataToDealerModule
     */
    @Test
    public void testFetchOtherModuleDataToDealerModule() throws Exception {
        when(mPersonalAccountManagerInstance.exportDataToDealerMode()).thenReturn("exportDataToDealerModeResponse");

        personalAccountDealerModeInterface.fetchOtherModuleDataToDealerModule("value");
    }

    /**
     * @brief Method to test fetchOtherModuleDataToDealerModule with empty value case
     */
    @Test
    public void testFetchOtherModuleDataToDealerModule_Empty() throws Exception {
        when(mPersonalAccountManagerInstance.exportDataToDealerMode()).thenReturn("exportDataToDealerModeResponse");

        personalAccountDealerModeInterface.fetchOtherModuleDataToDealerModule("");
    }

    /**
     * @brief Method to test IPersonalAccountDealerModeInterface
     */
    @Test
    public void testAsInterface() throws Exception {
        IPersonalAccountDealerModeInterface result = PersonalAccountDealerModeInterface.asInterface(null);
        Assert.assertEquals(null, result);
    }
}
