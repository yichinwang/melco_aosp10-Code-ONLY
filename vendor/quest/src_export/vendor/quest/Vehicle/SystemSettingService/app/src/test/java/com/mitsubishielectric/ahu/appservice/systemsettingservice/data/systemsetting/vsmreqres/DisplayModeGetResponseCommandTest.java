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
@PrepareForTest({DisplayModeGetResponseCommand.class, AbstractCommand.class})
@PowerMockIgnore("org.mockito.*")
public class DisplayModeGetResponseCommandTest {
    /**
     * Variable to store object of DisplayModeGetResponseCommand.
     */
    DisplayModeGetResponseCommand mDisplayModeGetResponseCommand;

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
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.TEST_LOG_FUNCTION_ID)).thenReturn(mLogUtility);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        mDisplayModeGetResponseCommand = new DisplayModeGetResponseCommand();
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        DisplayModeGetResponseCommand result = new DisplayModeGetResponseCommand();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test getInstance_Parcel method.
     */
    @Test
    public void test_getInstance_Parcel() {
        DisplayModeGetResponseCommand result = new DisplayModeGetResponseCommand(mParcel);
        Assert.assertNotNull(result);
    }
}