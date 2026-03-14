package com.mitsubishielectric.ahu.appservice.vehicleservice.data.applicationsupport;

import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

public class ApplicationSupportManagerTest {

    ApplicationSupportManager sApplicationSupportManager;
    //Field mApplicationSupport of type ApplicationSupport - was not mocked since Mockito doesn't mock a Final class when 'mock-maker-inline' option is not set
    @Mock
    LogUtility mLoggerInstance;



    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        sApplicationSupportManager=ApplicationSupportManager.getInstance();

    }

    @Test
    public void testGetInstance() throws Exception {
        //when(mLoggerInstance.getLogUtilityInstance(anyInt())).thenReturn(null);
        ApplicationSupportManager result = ApplicationSupportManager.getInstance();
        Assert.assertNotEquals(null, result);
    }

    @Test(expected = Exception.class)
    public void testSetContext() throws Exception {
        sApplicationSupportManager.setContext(null);
    }

    @Test
    public void testEnableApplicationsByName() throws Exception {
        sApplicationSupportManager.enableApplicationsByName("appName");
    }

    @Test
    public void testDisableApplicationByName() throws Exception {
        sApplicationSupportManager.disableApplicationByName("appName");
    }

    @Test
    public void testOnReady() throws Exception {
        sApplicationSupportManager.onReady(null);
    }
    @Test
    public void testsetApplicationFavoriteStatus() throws Exception {
        sApplicationSupportManager.setApplicationFavoriteStatus("null",true);
    }
    @Test
    public void testgetApplicationFavoriteStatus() throws Exception {
        sApplicationSupportManager.getApplicationFavoriteStatus("null");
    }
}