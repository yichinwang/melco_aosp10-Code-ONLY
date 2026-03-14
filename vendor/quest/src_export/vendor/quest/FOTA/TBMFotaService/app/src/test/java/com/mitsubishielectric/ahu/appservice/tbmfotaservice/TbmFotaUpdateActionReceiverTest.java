package com.mitsubishielectric.ahu.appservice.tbmfotaservice;


import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbmfotaservice.arbiter.ITbmUpdateStatusChangeListener;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.ITbmFotaCpuComManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.TbmFotaCpuComManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.ism.IsmManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static junit.framework.Assert.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;


/**
 * @brief test class for TbmFotaUpdateActionReceiver.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ITbmFotaCpuComManager.class,TbmFotaUpdateActionReceiver.class,LogUtility.class,
        ITbmFotaCpuComManager.class})
public class TbmFotaUpdateActionReceiverTest {

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Instance of TbmFotaUpdateActionReceiver.
     */
//    @InjectMocks
    @Mock
    TbmFotaUpdateActionReceiver mTbmFotaUpdateActionReceiver;

    /**
     * Instance of ITbmFotaCpuComManager.
     */
    @Mock
    ITbmFotaCpuComManager mITbmFotaCpuComManager;

    /**
     * instance of Intent
     */
    @Mock
     Intent mIntent = mock(Intent.class);

    /**
     * instance of Context
     */
    @Mock
    private Context mContext;

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = TbmFotaUpdateActionReceiver.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mTbmFotaUpdateActionReceiver, value);
    }


    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.suppress(constructor(TbmFotaUpdateActionReceiver.class));
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(TbmFotaCpuComManager.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        mITbmFotaCpuComManager =  mock(ITbmFotaCpuComManager.class);

        mTbmFotaUpdateActionReceiver = new TbmFotaUpdateActionReceiver(mITbmFotaCpuComManager);
        setPrivateField("mLoggerInstance", mLoggerInstance);
        setPrivateField("mITbmUpdateStatusChangeListener", mock(ITbmUpdateStatusChangeListener.class));

    }
    /**
     * @brief method to test onReceive()
     * intent - null
     */
    @Test
    public void testOnReceive_firstIf() throws Exception{
        mTbmFotaUpdateActionReceiver.onReceive(mContext,null);
    }

    /**
     /**
     * @brief method to test onReceive()
     * intent - not null, mTbmFotaCpuComManager - not nul
     * intent.getAction - ACTION_TBM_UPDATE
     */
    @Test
    public void testOnReceive_secondIf_ACTION_TBM_UPDATE_if() throws Exception {
        when(mIntent.hasCategory(TbmFotaServiceConstants.CATEGORY_TBM_UPDATE_ACTION_NOTIFICATION)).thenReturn(true);
        when(mIntent.getAction()).thenReturn(TbmFotaServiceConstants.ACTION_TBM_UPDATE);
        when(mIntent.getExtras()).thenReturn(mock(Bundle.class));
        setPrivateField("mTbmFotaCpuComManager", mock(ITbmFotaCpuComManager.class));
        mTbmFotaUpdateActionReceiver.onReceive(mContext, mIntent);
    }

    /**
     /**
     * @brief method to test onReceive()
     * intent - not null, mTbmFotaCpuComManager - not null
     * intent.getAction - ACTION_TBM_UPDATE
     */
    @Test
    public void testOnReceive_secondIf_ifIf_ACTION_TBM_UPDATE_else() throws Exception {
        when(mIntent.hasCategory(TbmFotaServiceConstants.CATEGORY_TBM_UPDATE_ACTION_NOTIFICATION)).thenReturn(true);
        when(mIntent.getAction()).thenReturn(TbmFotaServiceConstants.ACTION_TBM_UPDATE);
        when(mIntent.getExtras()).thenReturn(mock(Bundle.class));
        setPrivateField("mTbmFotaCpuComManager", null);
        mTbmFotaUpdateActionReceiver.onReceive(mContext, mIntent);
    }

    /**
     /**
     * @brief method to test onReceive()
     * intent - not null, mITbmUpdateStatusChangeListener - not null
     * intent.getAction - ACTION_TBM_UPDATE_NOT_AVAILABLE
     */
    @Test
    public void testOnReceive_secondIf_ACTION_TBM_UPDATE_NOT_AVAILABLE_if() throws Exception {
        when(mIntent.hasCategory(TbmFotaServiceConstants.CATEGORY_TBM_UPDATE_ACTION_NOTIFICATION)).thenReturn(true);
        when(mIntent.getAction()).thenReturn(TbmFotaServiceConstants.ACTION_TBM_UPDATE_NOT_AVAILABLE);
        when(mIntent.getExtras()).thenReturn(mock(Bundle.class));
        mTbmFotaUpdateActionReceiver.onReceive(mContext, mIntent);
    }

    /**
     /**
     * @brief method to test onReceive()
     * intent - not null, mITbmUpdateStatusChangeListener -  null
     * intent.getAction - ACTION_TBM_UPDATE_NOT_AVAILABLE
     */
    @Test
    public void testOnReceive_secondIf_ACTION_TBM_UPDATE_NOT_AVAILABLE_else() throws Exception {
        when(mIntent.hasCategory(TbmFotaServiceConstants.CATEGORY_TBM_UPDATE_ACTION_NOTIFICATION)).thenReturn(true);
        when(mIntent.getAction()).thenReturn(TbmFotaServiceConstants.ACTION_TBM_UPDATE_NOT_AVAILABLE);
        when(mIntent.getExtras()).thenReturn(mock(Bundle.class));
        setPrivateField("mITbmUpdateStatusChangeListener", null);
        mTbmFotaUpdateActionReceiver.onReceive(mContext, mIntent);
    }

    /**
     /**
     * @brief method to test onReceive()
     * intent - not null, mITbmUpdateStatusChangeListener - not null
     * intent.getAction - ACTION_TBM_UPDATE_ONGOING
     */
    @Test
    public void testOnReceive_secondIf_ACTION_TBM_UPDATE_ONGOING_ONGOING_if() throws Exception {
        when(mIntent.hasCategory(TbmFotaServiceConstants.CATEGORY_TBM_UPDATE_ACTION_NOTIFICATION)).thenReturn(true);
        when(mIntent.getAction()).thenReturn(TbmFotaServiceConstants.ACTION_TBM_UPDATE_ONGOING);
        when(mIntent.getExtras()).thenReturn(mock(Bundle.class));
        mTbmFotaUpdateActionReceiver.onReceive(mContext, mIntent);
    }

    /**
     /**
     * @brief method to test onReceive()
     * intent - not null, mITbmUpdateStatusChangeListener -  null
     * intent.getAction - ACTION_TBM_UPDATE_ONGOING
     */
    @Test
    public void testOnReceive_secondIf_ACTION_TBM_UPDATE_ONGOING_ONGOING_else() throws Exception {
        when(mIntent.hasCategory(TbmFotaServiceConstants.CATEGORY_TBM_UPDATE_ACTION_NOTIFICATION)).thenReturn(true);
        when(mIntent.getAction()).thenReturn(TbmFotaServiceConstants.ACTION_TBM_UPDATE_ONGOING);
        when(mIntent.getExtras()).thenReturn(mock(Bundle.class));
        setPrivateField("mITbmUpdateStatusChangeListener", null);
        mTbmFotaUpdateActionReceiver.onReceive(mContext, mIntent);
    }

    /**
     /**
     * @brief method to test onReceive()
     * intent - not null, mITbmUpdateStatusChangeListener - not null
     * intent.getAction - ACTION_TBM_UPDATE_TIMEOUT
     */
    @Test
    public void testOnReceive_secondIf_ACTION_TBM_UPDATE_TIMEOUTG_if() throws Exception {
        when(mIntent.hasCategory(TbmFotaServiceConstants.CATEGORY_TBM_UPDATE_ACTION_NOTIFICATION)).thenReturn(true);
        when(mIntent.getAction()).thenReturn(TbmFotaServiceConstants.ACTION_TBM_UPDATE_TIMEOUT);
        when(mIntent.getExtras()).thenReturn(mock(Bundle.class));
        mTbmFotaUpdateActionReceiver.onReceive(mContext, mIntent);
    }

    /**
     /**
     * @brief method to test onReceive()
     * else
     */
    @Test
    public void testOnReceive_else() throws Exception {
        when(mIntent.hasCategory(TbmFotaServiceConstants.CATEGORY_TBM_UPDATE_ACTION_NOTIFICATION)).thenReturn(false);
        mTbmFotaUpdateActionReceiver.onReceive(mContext, mIntent);
    }

}
