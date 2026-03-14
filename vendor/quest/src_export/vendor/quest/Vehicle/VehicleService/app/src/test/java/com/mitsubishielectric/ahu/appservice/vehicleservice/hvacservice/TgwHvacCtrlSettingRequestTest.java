package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import android.os.Parcelable;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacUtil;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Method;

import static org.mockito.Mockito.*;
@RunWith(PowerMockRunner.class)
@PrepareForTest({TgwHvacCtrlSettingRequest.class})
public class TgwHvacCtrlSettingRequestTest {
    @Mock
    HvacUtil mHvacUtil;
    @Mock
    Parcelable.Creator<AbstractCommand> CREATOR;

    @InjectMocks
    TgwHvacCtrlSettingRequest tgwHvacCtrlSettingRequest;
    @Mock
    TgwHvacCtrlReq tgwHvacCtrlReq;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        tgwHvacCtrlSettingRequest=new TgwHvacCtrlSettingRequest(52,1,tgwHvacCtrlReq);
    }

    @Test
    public void testAssignRequestData() throws Exception {
        tgwHvacCtrlSettingRequest.assignRequestData(tgwHvacCtrlReq);
    }

    @Test
    public void testFillData() throws Exception {
       Method method = tgwHvacCtrlSettingRequest.getClass()
                .getDeclaredMethod("fillData",int.class,int.class,TgwHvacCtrlReq.class);
        method.setAccessible(true);
        for(int i=1;i<55;i++) {
            method.invoke(tgwHvacCtrlSettingRequest,i,1,tgwHvacCtrlReq);
        }
    }


}