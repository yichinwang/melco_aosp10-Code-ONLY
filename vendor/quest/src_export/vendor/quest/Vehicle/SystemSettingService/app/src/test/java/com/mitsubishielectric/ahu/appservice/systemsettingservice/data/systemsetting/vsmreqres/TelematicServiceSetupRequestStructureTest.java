package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static org.powermock.api.mockito.PowerMockito.when;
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
import org.mockito.stubbing.Answer;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
@RunWith(PowerMockRunner.class)
@PrepareForTest({TelematicServiceSetupRequestStructure.class, AbstractCommand.class, LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)
@PowerMockIgnore("org.mockito.*")
public class TelematicServiceSetupRequestStructureTest {
    /**
     * Variable to store object of TelematicServiceSetupRequestStructure.
     */
    TelematicServiceSetupRequestStructure mTelematicServiceSetupRequestStructure;

    @Mock
    LogUtility mLogUtility;

    @Before
    public void setUp() throws Exception { MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID)).thenAnswer((Answer<LogUtility>) invocation -> mLogUtility);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        mTelematicServiceSetupRequestStructure = new TelematicServiceSetupRequestStructure();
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
        mTelematicServiceSetupRequestStructure.setClearPersonalData((byte) 0);
        int result = mTelematicServiceSetupRequestStructure.getClearPersonalData();
        Assert.assertEquals((byte)0,result);
    }
    /**
     * @brief Method to test test_get_set_PrivacyMode method.
     */
    @Test
    public void test_get_set_PrivacyMode() {
        mTelematicServiceSetupRequestStructure.setPrivacyMode((byte) 0);
        int result = mTelematicServiceSetupRequestStructure.getPrivacyMode();
        Assert.assertEquals((byte)0,result);
    }
    /**
     * @brief Method to test test_get_set_RestoreApp method.
     */
    @Test
    public void test_get_set_RestoreApp() {
        mTelematicServiceSetupRequestStructure.setRestoreApp((byte) 0);
        int result = mTelematicServiceSetupRequestStructure.getRestoreApp();
        Assert.assertEquals((byte)0,result);
    }

    /**
     * @brief Method to test test_get_set_RestoreDefaultSetting method.
     */
    @Test
    public void test_get_set_RestoreDefaultSetting() {
        mTelematicServiceSetupRequestStructure.setRestoreDefaultSetting((byte) 0);
        int result = mTelematicServiceSetupRequestStructure.getRestoreDefaultSetting();
        Assert.assertEquals((byte)0,result);
    }
}