package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.timezone;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.InputStream;

@RunWith(PowerMockRunner.class)
@PowerMockListener(AnnotationEnabler.class)
@PrepareForTest({TimeZoneEngine.class, LogUtility.class})
@PowerMockIgnore("org.mockito.*")
public class TimeZoneEngineTest {

    TimeZoneEngine mTimeZoneEngine;

    @Mock
    Context mContext;
    @Mock
    InputStream mInputStream;
    @Mock
    LogUtility mLogUtility;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(TimeZoneEngine.class);
        PowerMockito.mockStatic(LogUtility.class);
        suppress(constructor(LogUtility.class));
        suppress(methodsDeclaredIn(LogUtility.class));

    }

    /**
     * Method to test getInstance
     */
    @Test
    public void test_getInstance() {
        TimeZoneEngine result = TimeZoneEngine.initialize(mContext);
        Assert.assertEquals(null,result);
    }
    /**
     * Method to test getInstanceII
     */
    @Test
    public void test_getInstanceII() {
        TimeZoneEngine result = TimeZoneEngine.initialize(mContext,true);
        Assert.assertEquals(null,result);
    }
}