/**
 * @file      RadioObjectConverterTest.java
 * @brief     This class contains the Junit test case for RadioObjectConverter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Harish Kumar K
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.PtyInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkDiagEngListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkListener;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

import static org.mockito.ArgumentMatchers.anyInt;

@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioServiceManager.class,
        LogUtility.class,RadioObjectConverter.class,
        RadioFrameworkListener.class,
        RadioFrameworkDiagEngListener.class,
        RadioFrameworkInterface.class,RadioManager.ProgramInfo.class,
        DatabaseManager.class,RadioManager.ServiceId.class,
        ExternalInputKeyServiceManager.class,RadioConstants.class,
        RadioAudioManager.class,
        RadioMetadata.class,
        RadioManager.ServiceId.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioObjectConverterTest {

    /**
     * Member variable for keeping the value for PTY_CODE
     */
    private static final int PTY_CODE = 005;

    /**
     * Member variable for keeping the instance of RadioObjectConverterTest
     */
    private RadioObjectConverter mRadioObjectConverter;

    /**
     * Member variable for keeping the instance of RadioManager.ProgramInfo
     */
    @Mock
    RadioManager.ProgramInfo programInfo;

    /**
     * Member variable for keeping the instance of mLogUtility.
     */

    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of StationIdInfo.
     */
    @Mock
    StationIdInfo mStationIdInfoForDab;

    /**
     * Member variable for keeping the instance of DatabaseManager
     */
    @Mock
    private DatabaseManager mDatabaseManager;

    /**
     * Member variable for keeping the instance of RadioMetadata mRadioMetadata
     */
    @Mock
    private RadioMetadata mRadioMetadata;

    /**
     * Member variable for keeping the instance of RadioMetadata mRadioMetadata
     */
    @Mock
    private RadioManager.ProgramInfo mRadioMetadataProgram;

    /**
     * Member variable for keeping the instance of RadioMetadata mRadioMetadata
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * Member variable for keeping the instance of RadioManager.ServiceId
     */
    @Mock
    private RadioManager.ServiceId mServiceId;

    /**
     * Member variable for keeping the instance of RadioConstants
     */
    @Mock
    private RadioConstants mRadioConstant;

    /**
     * Member variable for keeping the instance ofRadioManager.TunerUseStatus
     */
    @Mock
    private  RadioManager.TunerUseStatus mTunerStatus;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        mRadioObjectConverter =  RadioObjectConverter.getInstance();
        PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.mockStatic(DatabaseManager.class);
        PowerMockito.mockStatic(RadioManager.ServiceId.class);
        Mockito.when(DatabaseManager.getDatabaseManagerInstance()).thenReturn(mDatabaseManager);
        Field fieldLogUtility = mRadioObjectConverter.getClass().getDeclaredField("mLogUtility");
        FieldSetter.setField(mRadioObjectConverter, fieldLogUtility, mLogUtility);
    }

    /**
     * @brief Method which getInstance
     */
    @Test
    public void test_getInstance() {
        mRadioObjectConverter =  RadioObjectConverter.getInstance();
        Assert.assertNotNull(mRadioObjectConverter);
    }

    /**
     * @brief Method which convertToStationInfo if null part
     */
    @Test
    public void test_convertToStationInfoNull() {
        mRadioObjectConverter.convertToStationInfo(null);
        Assert.assertNotNull(mRadioObjectConverter.convertToStationInfo(null));
    }

    /**
     * @brief Method which convertToStationInfoForDiag
     */
    @Test
    public void test_convertToStationInfoForDiag() {
        try {
            Method convertToStationInfoForDiag = mRadioObjectConverter.getClass().
                    getDeclaredMethod("convertToRadioMetaInfo",RadioManager.ServiceId.class);
            convertToStationInfoForDiag.setAccessible(Constants.CONST_TRUE);
            convertToStationInfoForDiag.invoke(mRadioObjectConverter,mServiceId);
            Assert.assertNotNull(convertToStationInfoForDiag.invoke(mRadioObjectConverter,mServiceId));
        } catch (NoSuchMethodException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method which convertToStationInfoForDiag if null part
     */
    @Test
    public void test_convertToStationInfoForDiagNullPart() {
        mRadioObjectConverter.convertToStationInfoForDiag(null);
        Assert.assertNotNull(mRadioObjectConverter.convertToStationInfoForDiag(null));
    }

    /**
     * @brief Method which convertToStationInfoForDiag
     */
    @Test
    public void test_convertToStationInfoForDiag2() throws Exception {
        PtyInfo ptyInfo = new PtyInfo();
        ptyInfo.setCode(PTY_CODE);
        ptyInfo.setGenre("Sports");
        PowerMockito.mockStatic(RadioManager.ProgramInfo.class);
        PowerMockito.mockStatic(RadioConstants.class);
        PowerMockito.mockStatic(DatabaseManager.class);
        PowerMockito.whenNew(RadioConstants.class).withAnyArguments().thenReturn(mRadioConstant);
        PowerMockito.whenNew(RadioManager.ProgramInfo.class).withAnyArguments().thenReturn(programInfo);
        PowerMockito.whenNew(StationIdInfo.class).withAnyArguments().thenReturn(mStationIdInfoForDab);

        Mockito.when(programInfo.getBand()).thenReturn(1003);
        Mockito.when(programInfo.getPrimaryServiceId()).thenReturn(mServiceId);

        Mockito.when(DatabaseManager.getDatabaseManagerInstance()).thenReturn(mDatabaseManager);
        //Mockito.when(RadioConstants.Band.BAND_DAB).thenReturn(1003);
        Mockito.when(programInfo.getMetadata()).thenReturn(mRadioMetadata);
        Mockito.when(mDatabaseManager.getPtyInfo(anyInt())).thenReturn(ptyInfo);
        Mockito.when(programInfo.getMetadata()).thenReturn(mRadioMetadata);
        Mockito.when(mRadioMetadata.getString
                (RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT)).thenReturn("");

        mRadioObjectConverter.convertToStationInfoForDiag(programInfo);
        Assert.assertNotNull(mRadioObjectConverter.convertToStationInfoForDiag(null));
    }

    /**
     * @brief Method which convertToRadioMetaInfo
     */
    @Test
    public void test_convertToRadioMetaInfo() throws Exception {


        PtyInfo ptyInfo = new PtyInfo();
        ptyInfo.setCode(PTY_CODE);
        ptyInfo.setGenre("Sports");
        Mockito.when(mDatabaseManager.getPtyInfo(anyInt())).thenReturn(ptyInfo);
        Mockito.when(programInfo.getMetadata()).thenReturn(mRadioMetadata);
        Mockito.when(programInfo.getMetadata()).thenReturn(mRadioMetadata);
        mRadioObjectConverter.convertToRadioMetaInfo(programInfo);
    }

    /**
     * @brief Method which convertToServiceIdInfo
     */
    @Test
    public void test_convertToServiceIdInfo() throws Exception {
        PowerMockito.mockStatic(RadioManager.ServiceId.class);
       Mockito.when(mStationIdInfo.getBand()).thenReturn(2);
       Mockito.when(mStationIdInfo.getLogicalid()).thenReturn(2L);
       Mockito.when(mStationIdInfo.getLogicalidtype()).thenReturn(2);
       Mockito.when(mStationIdInfo.getPhysicalid()).thenReturn(2L);
       Mockito.when(mStationIdInfo.getPhysicalidtype()).thenReturn(2);
        PowerMockito.whenNew(RadioManager.ServiceId.class).withAnyArguments().thenReturn(mServiceId);
        try {
            mRadioObjectConverter.convertToServiceIdInfo(mStationIdInfo);

        } catch (Exception e) {

        }

    }

    /**
     * @brief Method which convertToRadioMetaInfo if null part
     */
    @Test
    public void test_convertToRadioMetaInfoNull() {
        mRadioObjectConverter.convertToRadioMetaInfo(null);
        Assert.assertEquals(null,mRadioObjectConverter.convertToRadioMetaInfo(null));
    }

    /**
     * @brief Method which convertToRadioMetaInfo
     */
    @Test
    public void test_convertToRadioMetaInfoRadioMetadata() {
        try {
            Method convertToRadioMetaInfo = mRadioObjectConverter.getClass().
                    getDeclaredMethod("convertToRadioMetaInfo",RadioManager.ServiceId.class);
            convertToRadioMetaInfo.setAccessible(Constants.CONST_TRUE);
            convertToRadioMetaInfo.invoke(mRadioObjectConverter,mServiceId);
            Assert.assertNotNull(convertToRadioMetaInfo.invoke(mRadioObjectConverter,mServiceId));
        } catch (NoSuchMethodException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    /**
     * @brief Method which ConvertToStationIdInfo
     */
    @Test
    public void test_convertToStationIdInfo(){
        try {
            Method convertToStationIdInfo = mRadioObjectConverter.getClass().
                    getDeclaredMethod("convertToStationIdInfo",RadioManager.ServiceId.class);
            convertToStationIdInfo.setAccessible(Constants.CONST_TRUE);
            convertToStationIdInfo.invoke(mRadioObjectConverter,mServiceId);
            Assert.assertNotNull(convertToStationIdInfo.invoke(mRadioObjectConverter,mServiceId));
        } catch (NoSuchMethodException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

    }


    @Test
    public void test_getReceptionStatus_valid() {
        Mockito.when(programInfo.getServiceName()).thenReturn("service name");
        Mockito.when(programInfo.isMuted()).thenReturn(false);
        Assert.assertEquals(3,mRadioObjectConverter.getReceptionStatus(programInfo));
    }


    @Test
    public void test_getReceptionStatus_receptionLossShort() {
        Mockito.when(programInfo.getServiceName()).thenReturn("service name");
        Mockito.when(programInfo.isMuted()).thenReturn(true);
        Assert.assertEquals(1,mRadioObjectConverter.getReceptionStatus(programInfo));
    }

    @Test
    public void test_convertToTunerUseStatus() {
        Assert.assertNotNull(mRadioObjectConverter.convertToTunerUseStatus(mTunerStatus));
    }

    @Test
    public void test_convertToAnnouncementSettingInfoList_criticalPriority() {
        Set<Integer> type = new HashSet<>();
        type.add(100);
        Assert.assertEquals(1000,mRadioObjectConverter.convertToAnnouncementSettingInfoList(type).get(0).getPriority());

    }

    @Test
    public void test_convertToAnnouncementSettingInfoList_InvalidAnnouncementType() {
        Set<Integer> type = new HashSet<>();
        type.add(1);
        Assert.assertEquals(0,mRadioObjectConverter.convertToAnnouncementSettingInfoList(type).get(0).getPriority());

    }

}