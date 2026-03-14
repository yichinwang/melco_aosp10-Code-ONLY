package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.Parcel;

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
@PrepareForTest({TelematicServiceSetupRequestCommand.class, AbstractCommand.class, LogUtility.class})
@PowerMockIgnore("org.mockito.*")
public class TelematicServiceSetupRequestCommandTest {
    /**
     * Varible to store object of TelematicServiceSetupRequestCommand class.
     */
    TelematicServiceSetupRequestCommand mTelematicServiceSetupRequestCommand;

    /**
     * Mock of TelematicServiceSetupRequestStructure class.
     */
    @Mock
    TelematicServiceSetupRequestStructure   mTelematicServiceSetupRequestStructure;

    /**
     * Mock of Parcel class.
     */
    @Mock
    private Parcel mParcel;

    @Mock
    LogUtility mLogUtility;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        mTelematicServiceSetupRequestCommand = new TelematicServiceSetupRequestCommand();
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        TelematicServiceSetupRequestCommand result = new TelematicServiceSetupRequestCommand();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_TelematicServiceSetupRequestCommand() {
        TelematicServiceSetupRequestCommand result = new TelematicServiceSetupRequestCommand(mTelematicServiceSetupRequestStructure);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test getInstance_Parcel method.
     */
    @Test
    public void test_getInstance_Parcel() {
        TelematicServiceSetupRequestCommand result = new TelematicServiceSetupRequestCommand(mParcel);
        Assert.assertNotNull(result);
    }
}