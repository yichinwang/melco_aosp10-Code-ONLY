package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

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
@RunWith(PowerMockRunner.class)
@PrepareForTest({TelematicServiceSetupNotificationStructure.class, AbstractCommand.class, LogUtility.class})
@PowerMockIgnore("org.mockito.*")
public class TelematicServiceSetupNotificationStructureTest {

    TelematicServiceSetupNotificationStructure mTelematicServiceSetupNotificationStructure;

    @Mock
    LogUtility mLogUtility;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        mTelematicServiceSetupNotificationStructure = new TelematicServiceSetupNotificationStructure();
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        TelematicServiceSetupRequestStructure result = new TelematicServiceSetupRequestStructure();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test test_get_set_ClearPersonalData method.
     */
    @Test
    public void test_get_set_ClearPersonalData() {
        mTelematicServiceSetupNotificationStructure.setClearPersonalData((byte) 0);
        int result = mTelematicServiceSetupNotificationStructure.getClearPersonalData();
        Assert.assertEquals((byte) 0, result);
    }

    /**
     * @brief Method to test test_get_set_PrivacyMode method.
     */
    @Test
    public void test_get_set_PrivacyMode() {
        mTelematicServiceSetupNotificationStructure.setPrivacyMode((byte) 0);
        int result = mTelematicServiceSetupNotificationStructure.getPrivacyMode();
        Assert.assertEquals((byte) 0, result);
    }

    /**
     * @brief Method to test test_get_set_RestoreApp method.
     */
    @Test
    public void test_get_set_RestoreApp() {
        mTelematicServiceSetupNotificationStructure.setRestoreApp((byte) 0);
        int result = mTelematicServiceSetupNotificationStructure.getRestoreApp();
        Assert.assertEquals((byte) 0, result);
    }

    /**
     * @brief Method to test test_get_set_RestoreDefaultSetting method.
     */
    @Test
    public void test_get_set_RestoreDefaultSetting() {
        mTelematicServiceSetupNotificationStructure.setRestoreDefaultSetting((byte) 0);
        int result = mTelematicServiceSetupNotificationStructure.getRestoreDefaultSetting();
        Assert.assertEquals((byte) 0, result);
    }

    /**
     * @brief Method to test test_get_set_RestoreDefaultSetting method.
     */
    @Test
    public void test_setResponsedata() {
        byte[] data = new byte[5];
        for (byte i = 0 ;i<5;i++)
            data[i] = i;
        mTelematicServiceSetupNotificationStructure.setResponsedata(data);
    }

    /**
     * @brief Method to test test_get_set_TelematicSetupAck method.
     */
    @Test
    public void test_get_set_TelematicSetupAck() {
        mTelematicServiceSetupNotificationStructure.setTelematicSetupAck((byte) 0);
        int result = mTelematicServiceSetupNotificationStructure.getTelematicSetupAck();
        Assert.assertEquals((byte) 0, result);
    }

}