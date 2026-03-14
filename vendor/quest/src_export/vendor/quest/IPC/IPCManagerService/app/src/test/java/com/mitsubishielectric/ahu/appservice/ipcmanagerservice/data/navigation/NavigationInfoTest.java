package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

public class NavigationInfoTest {

    NavigationInfo mNavigationInfo;

    @Mock
    AbstractCommand mNavigationmsg;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mNavigationInfo = new NavigationInfo();
    }

    @Test
    public void test_getNavigationMsg() {
        mNavigationInfo.getNavigationMsg();
    }

    @Test
    public void test_setNavigationMsg() {
        mNavigationInfo.setNavigationMsg(mNavigationmsg);
    }

    @Test
    public void test_isValid() {
        mNavigationInfo.isValid();
    }

    @Test
    public void test_setValid() {
        mNavigationInfo.setValid(true);
    }
}