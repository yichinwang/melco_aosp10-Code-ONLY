package com.mitsubishielectric.ahu.app.tbmfotahmi.domain.model;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

@RunWith(PowerMockRunner.class)
public class TbmFotaUpdateDataTest {
    @Mock
    ExtPopupReqInfo mPopupReqInfo;
    @Mock
    ExtPopupNotificationListener mPopupNotificationListener;

    @InjectMocks
    TbmFotaUpdateData tbmFotaUpdateData;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void test_getErrorCode(){
        tbmFotaUpdateData.setErrorCode(2);
        Assert.assertEquals(2, tbmFotaUpdateData.getErrorCode());
    }

    @Test
    public void test_setErrorCode(){
        tbmFotaUpdateData.setErrorCode(2);
    }

    @Test
    public void test_getErrorMessage(){

        tbmFotaUpdateData.setErrorMessage("");
        Assert.assertEquals("", tbmFotaUpdateData.getErrorMessage());
    }

    @Test
    public void test_setErrorMessage(){
        tbmFotaUpdateData.setErrorMessage("");
    }

    @Test
    public void test_isSameVersion(){

        tbmFotaUpdateData.setSameVersion(false);
        Assert.assertEquals(false, tbmFotaUpdateData.isSameVersion());
    }

    @Test
    public void test_setSameVersion(){
        tbmFotaUpdateData.setSameVersion(false);
    }

    @Test
    public void test_getProgressTimeRemaining(){

        tbmFotaUpdateData.setProgressTimeRemaining(1);
        Assert.assertEquals(1, tbmFotaUpdateData.getProgressTimeRemaining());
    }

    @Test
    public void test_setProgressTimeRemaining(){
        tbmFotaUpdateData.setProgressTimeRemaining(1);
    }

    @Test
    public void test_getDisclaimerTimeRemaining(){

        tbmFotaUpdateData.setDisclaimerTimeRemaining(1);
        Assert.assertEquals(1, tbmFotaUpdateData.getDisclaimerTimeRemaining());
    }

    @Test
    public void test_setDisclaimerTimeRemaining(){
        tbmFotaUpdateData.setDisclaimerTimeRemaining(1);
    }

    @Test
    public void test_getPhase(){

        tbmFotaUpdateData.setPhase(1);
        Assert.assertEquals(1, tbmFotaUpdateData.getPhase());
    }

    @Test
    public void test_setPhase(){
        tbmFotaUpdateData.setPhase(1);
    }

    @Test
    public void test_getProgress(){

        tbmFotaUpdateData.setProgress(1);
        Assert.assertEquals(1, tbmFotaUpdateData.getProgress());
    }

    @Test
    public void test_setProgress(){
        tbmFotaUpdateData.setProgress(1);
    }

    @Test
    public void test_getTimeout(){

        tbmFotaUpdateData.setTimeout(1);
        Assert.assertEquals(1, tbmFotaUpdateData.getTimeout());
    }

    @Test
    public void test_setTimeout(){
        tbmFotaUpdateData.setTimeout(1);
    }

    @Test
    public void test_getUpdateDetails(){

        tbmFotaUpdateData.setUpdateDetails("");
        Assert.assertEquals("", tbmFotaUpdateData.getUpdateDetails());
    }

    @Test
    public void test_setUpdateDetails(){
        tbmFotaUpdateData.setUpdateDetails("");
    }

    @Test
    public void testGetPopupReqInfo() throws Exception{
        tbmFotaUpdateData.getPopupReqInfo();
    }
}