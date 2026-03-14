package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountSettingsManager.class,ICpuComServiceListener.Stub.class, LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)
@PowerMockIgnore("org.mockito.*")
public class PersonalAccountSettingsManagerTest {
    PersonalAccountSettingsManager mPersonalAccountSettingsManager;
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mPersonalAccountSettingsManager = PersonalAccountSettingsManager.getInstance();
    }
    /**
     * Method to test getInstance
     */
    @Test
    public void test_getInstance() {
        PersonalAccountSettingsManager result = PersonalAccountSettingsManager.getInstance();
        Assert.assertNotNull(result);
    }
}