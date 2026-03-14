/**
 * @file      PresetManagerTest.java.
 * @brief     This class contains the unit test case for PresetManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Hemen.
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.preset;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.PtyInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkDiagEngListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioUtils;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabComponentInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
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
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test suite implementation of PresetManagerTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        DatabaseManager.class,
        RadioAudioManager.class,RadioFrameworkInterface.class,RadioMetadata.class,
        RadioObjectConverter.class,
        ProfileManager.class,
        ProfileManager.IPersonalAccountListenerClass.class,DatabaseManager.class,
        RadioFrameworkListener.class,RadioServiceManager.class,RadioCommonInfo.class,
        LogUtility.class, IPersonalAccountListener.class,
        RadioFrameworkDiagEngListener.class,RadioUtils.class
})
@PowerMockListener(AnnotationEnabler.class)
public class PresetManagerTest {

    /**
     * Member variable for keeping the instance of SourceNotifications.
     */
    @Mock
    private SourceNotifications mSourceNotifications;


    /**
     * Member variable for keeping the instance of DatabaseManager
     */
    @Mock
    private DatabaseManager mDatabaseManager;

    /**
     * Member variable for keeping the instance of StationInfo
     */
    @Mock
    private StationInfo mActiveStationInfo;

    /**
     * Member variable for keeping the instance of MetaInfo
     */
    @Mock
    private MetaInfo mMetaInfo;

    /**
     * Member variable for keeping the instance of RadioObjectConverter
     */
    @Mock
    private RadioObjectConverter mRadioObjectConverter;

    /**
     * Member variable to store object of RadioAudioManager.
     */
    @Mock
    private RadioAudioManager mRadioAudioManager;

    /**
     * Member variable for keeping the instance of PresetManager class.
     */
    private PresetManager mPresetManager;

    /**
     * Member variable for keeping the instance of ProfileManager class.
     */
    @Mock
    private ProfileManager mProfileManager;

    /**
     * Member variable for keeping array list of PresetList instance..
     */
    @Mock
    private List<PresetList> mPresetArrayList;

    /**
     * Member variable for keeping the instance of PresetList.
     */
    @Mock
    private PresetList mPresetList;

    /**
     * Member variable for keeping the instance of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the instance of RadioManager.ProgramInfo.
     */
    @Mock
    private RadioManager.ProgramInfo mProgramInfo;

    /**
     * Member variable for keeping the instance of RadioCommonInfo.
     */
    @Mock
    private RadioCommonInfo mRadioCommonInfo;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterface.
     */
    @Mock
    private RadioFrameworkInterface mRadioFrameworkInterface;

    /**
     * Member variable for keeping the instance of StationIdInfo.
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * Member variable for keeping the instance of DabComponentInfo.
     */
    @Mock
    private DabComponentInfo mDabCompoentInfo;

    /**
     * Member variable for keeping the instance of RadioMetadata.
     */
    @Mock
    private RadioMetadata mRadioMetaData;

    /**
     * Member variable for keeping the instance of PtyInfo.
     */
    @Mock
    private PtyInfo mPtyInfo;

    /**
     * Member variable for keeping the instance of StationIdInfo.
     */
    @Mock
    private RadioFrameworkListener mRadioFrameworkListener;

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    @Mock
    private RadioServiceManager mRadioServiceManager;

    /**
     * Member variable for keeping the instance of StationIdInfo.
     */
    @Mock
    private RadioFrameworkDiagEngListener mRadioFrameworkDiagEngListener;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    /**
     * @brief Method for setting up mocks including static classes.
     */
    @Before
    public void setUp() throws Exception {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(ProfileManager.class);
        //Fix for stub issue in IPersonalAccountListenerClass.
        PowerMockito.mockStatic(ProfileManager.IPersonalAccountListenerClass.class);
        suppress(MemberMatcher.constructor(ProfileManager.IPersonalAccountListenerClass.class));

        //Fix for stub issue in RadioFrameworkListener.
        PowerMockito.mockStatic(RadioFrameworkListener.class);
        when(RadioFrameworkListener.getInstance()).thenReturn(mRadioFrameworkListener);
        suppress(MemberMatcher.constructor(RadioFrameworkListener.class));

        //Fix for stub issue in RadioFrameworkDiagEngListener
        PowerMockito.mockStatic(RadioFrameworkDiagEngListener.class);
        when(RadioFrameworkDiagEngListener.getInstance()).thenReturn(mRadioFrameworkDiagEngListener);
        suppress(MemberMatcher.constructor(RadioFrameworkDiagEngListener.class));

        PowerMockito.mockStatic(RadioServiceManager.class);
        PowerMockito.mockStatic(DatabaseManager.class);
        PowerMockito.when(DatabaseManager.getDatabaseManagerInstance()).thenReturn(mDatabaseManager);
        PowerMockito.mockStatic(RadioAudioManager.class);
        PowerMockito.when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mRadioAudioManager);

        PowerMockito.when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);
        PowerMockito.when(ProfileManager.getProfileManagerInstance()).thenReturn(mProfileManager);
        PowerMockito.when(mRadioServiceManager.getMarketArea()).thenReturn(2);
        Context context = Mockito.mock(Context.class);
        mPresetManager = new PresetManager(context, mSourceNotifications);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
    }

    /**
     * @brief  Method to test get preset list..
     */
    @Test
    public void test_getPresetList_Radio() throws NoSuchFieldException {

        PresetList presetList = new PresetList();
        presetList.setBand(2);
        presetList.setBroadcastId(3);
        presetList.setGenreName("");
        mPresetArrayList.add(presetList);

        when(mProfileManager.getPresetList()).thenReturn(mPresetArrayList);
        when(mPresetArrayList.size()).thenReturn(1);
        when(mPresetArrayList.get(0)).thenReturn(mPresetList);
        when(mPresetList.getStationShortName()).thenReturn("");
        List<PresetInfo> presetInfoList = mPresetManager.getPresetList();
        Assert.assertNotNull(presetInfoList);
    }

   /**
     * @brief  Method to test get preset list..
     */
    @Test
    public void test_getPresetList_Sirius() throws NoSuchFieldException {
        Field fieldContext = mPresetManager.getClass().getDeclaredField("mProfileManager");
        FieldSetter.setField(mPresetManager, fieldContext, mProfileManager);

        PresetList presetList = new PresetList();
        presetList.setBand(2);
        presetList.setBroadcastId(3);
        presetList.setGenreName("");
        mPresetArrayList.add(presetList);

        when(mProfileManager.getPresetList()).thenReturn(mPresetArrayList);
        when(mPresetArrayList.size()).thenReturn(1);
        when(mPresetArrayList.get(0)).thenReturn(mPresetList);
        when(mPresetList.getSourceType()).thenReturn(1);
        List<PresetInfo> presetInfoList = mPresetManager.getPresetList();
        Assert.assertNotNull(presetInfoList);
    }

    /**
     * @brief  Method to test get preset list..
     */
    @Test
    public void test_getPresetList_Presetlist_null() throws NoSuchFieldException {
        Field fieldContext = mPresetManager.getClass().getDeclaredField("mProfileManager");
        FieldSetter.setField(mPresetManager, fieldContext, mProfileManager);

        PresetList presetList = new PresetList();
        presetList.setBand(2);
        presetList.setBroadcastId(3);
        presetList.setGenreName("");
        mPresetArrayList.add(presetList);

        when(mProfileManager.getPresetList()).thenReturn(null);
        when(mPresetArrayList.size()).thenReturn(1);
        when(mPresetArrayList.get(0)).thenReturn(mPresetList);
        when(mPresetList.getSourceType()).thenReturn(1);
        List<PresetInfo> presetInfoList = mPresetManager.getPresetList();
        Assert.assertNotNull(presetInfoList);
    }

    /**
     * @brief  Method to test get preset list..
     */
    @Test
    public void test_getPresetList_Invalid() throws NoSuchFieldException {
        Field fieldContext = mPresetManager.getClass().getDeclaredField("mProfileManager");
        FieldSetter.setField(mPresetManager, fieldContext, mProfileManager);

        PresetList presetList = new PresetList();
        presetList.setBand(2);
        presetList.setBroadcastId(3);
        presetList.setGenreName("");
        mPresetArrayList.add(presetList);

        when(mProfileManager.getPresetList()).thenReturn(mPresetArrayList);
        when(mPresetArrayList.size()).thenReturn(1);
        when(mPresetArrayList.get(0)).thenReturn(mPresetList);
        when(mPresetList.getSourceType()).thenReturn(3);
        List<PresetInfo> presetInfoList = mPresetManager.getPresetList();
        Assert.assertNotNull(presetInfoList);
    }

    /**
     * @brief  Method to test get preset list with null.
     */
    @Test
    public void test_getPresetListNull() {
        //when(mDatabaseManager.getPresetList()).thenReturn(mPresetArrayList);
        List<PresetInfo> presetInfoList = mPresetManager.getPresetList();
        Assert.assertEquals(0, presetInfoList.size());
    }

    /**
     * @brief  Method to test storePreset
     */
    @Test
    public void test_storePreset_Dab() throws Exception {
        PowerMockito.mockStatic(DatabaseManager.class);
        PowerMockito.mockStatic(RadioObjectConverter.class);
        PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.mockStatic(RadioFrameworkInterface.class);

        Field fieldContext = mPresetManager.getClass().getDeclaredField("mProfileManager");
        FieldSetter.setField(mPresetManager, fieldContext, mProfileManager);

        PresetList presetList = new PresetList();
        presetList.setBand(2);
        presetList.setBroadcastId(3);
        presetList.setGenreName("");
        mPresetArrayList.add(presetList);

        when(mProfileManager.getPresetList()).thenReturn(mPresetArrayList);
        when(mPresetArrayList.size()).thenReturn(3);

        PowerMockito.whenNew(DatabaseManager.class).withAnyArguments().thenReturn(mDatabaseManager);
        when(DatabaseManager.getDatabaseManagerInstance()).thenReturn(mDatabaseManager);
        when(mDatabaseManager.getPtyInfo(mProgramInfo.getPtyCode())).thenReturn(mPtyInfo);

        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getSourceType()).thenReturn(1003);
        when(mRadioCommonInfo.getSourceType()).thenReturn(1);
        when(mStationInfo.isFmLink()).thenReturn(true);
        when(mStationInfo.isDabLink()).thenReturn(true);


        when(RadioFrameworkInterface.getInstance()).thenReturn(mRadioFrameworkInterface);

        when(mRadioFrameworkInterface.getLinkProgramInformation()).thenReturn(mProgramInfo);

        when(RadioObjectConverter.getInstance()).thenReturn(mRadioObjectConverter);
        when(mRadioObjectConverter.convertToStationInfo(mProgramInfo)).thenReturn(mStationInfo);

        when(mStationInfo.getBandMode()).thenReturn(1003);
        when(mStationInfo.getDabComponentInfo()).thenReturn(mDabCompoentInfo);
        when(mDabCompoentInfo.getSCIdSType()).thenReturn(2);
        when(mDabCompoentInfo.getSCIdSType()).thenReturn(2);
        when(mProgramInfo.getMetadata()).thenReturn(mRadioMetaData);
        when(mRadioMetaData.getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT)).thenReturn("");

        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(true);
        when(mStationInfo.isServiceLink()).thenReturn(false);
        when(mRadioCommonInfo.getActiveStationInfo()).thenReturn(mActiveStationInfo);

        when(mStationInfo.getId()).thenReturn(mStationIdInfo);

        mPresetManager.storePreset(1,mStationInfo,"stationIcon");
    }

    /**
     * @brief  Method to test updatePresetItem
     */
    @Test
    public void test_updatePresetItem() throws Exception {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.mockStatic(RadioUtils.class);

        when(mMetaInfo.getStationInfo()).thenReturn(mStationInfo);
      when(mStationInfo.getBandMode()).thenReturn(1);

        Field fieldContext = mPresetManager.getClass().getDeclaredField("mMarketArea");
        FieldSetter.setField(mPresetManager, fieldContext, RadioConstants.Region.REGION_VENDOR_EUROPE);
        when(mStationInfo.getStationName()).thenReturn("stationName");
        when(mStationInfo.isServiceLink()).thenReturn(false);

        Field fieldContext2 = mPresetManager.getClass().getDeclaredField("mProfileManager");
        FieldSetter.setField(mPresetManager, fieldContext2, mProfileManager);

        PresetList presetList1 = new PresetList();
        presetList1.setBand(2);
        presetList1.setBroadcastId(3);
        presetList1.setGenreName("");
        presetList1.setStationName("station list");
        mPresetArrayList.add(presetList1);

        PresetList presetList2 = new PresetList();
        presetList2.setBand(2);
        presetList2.setBroadcastId(3);
        presetList2.setGenreName("");
        presetList2.setStationName("station list");
        mPresetArrayList.add(presetList2);

        PresetList presetList3 = new PresetList();
        presetList3.setBand(2);
        presetList3.setBroadcastId(3);
        presetList3.setGenreName("");
        presetList3.setStationName("station list");
        mPresetArrayList.add(presetList3);

        PresetList presetList4 = new PresetList();
        presetList4.setBand(2);
        presetList4.setBroadcastId(3);
        presetList4.setGenreName("");
        presetList4.setStationName("station list");
        mPresetArrayList.add(presetList4);

        when(mProfileManager.getPresetList()).thenReturn(mPresetArrayList);
        when(mPresetArrayList.size()).thenReturn(4);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(mRadioCommonInfo.getPresetHighlightIndex()).thenReturn(2);

        when(mPresetArrayList.get(mRadioCommonInfo.getPresetHighlightIndex())).thenReturn(presetList4);

        when(RadioUtils.isNullOrEmpty(presetList4.getStationName())).thenReturn(true);
        when( mStationInfo.getFrequency()).thenReturn(presetList4.getFrequency());

        when(mPresetArrayList.get(0)).thenReturn(mPresetList);

        //when( mPresetArrayList.get(2)).thenReturn(mPresetList);
        try {
            mPresetManager.updatePresetItem(mMetaInfo);

        } catch (Exception e) {

        }
    }


    /**
     * @brief  Method to test for getting preset list based on visible item count.
     */
    @Test
    public void test_getPresetListVisibleItems() {
        when(mPresetArrayList.get(0)).thenReturn(mPresetList);
        List<PresetInfo> newPresetInfo = mPresetManager. getPresetListVisibleItems(1);
        Assert.assertNotNull(newPresetInfo);
        try {
            Field stepExprField = mPresetManager.getClass().getDeclaredField("newPresetInfo");
            FieldSetter.setField(mPresetManager, stepExprField, newPresetInfo );
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }

    @Test (expected = IndexOutOfBoundsException.class)
    public void test_deletePreset() throws Exception {
        mPresetManager.deletePreset(-1);
    }

    @Test
    public void test_savePresetCount() throws Exception {
        mPresetManager.savePresetCount(1);
    }

    @Test
    public void test_getMixedPresetCount() throws Exception {
        mPresetManager.getMixedPresetCount();
    }

    @Test
    public void test_tunePresetList() throws Exception {
        mPresetManager.tunePresetList(1);
    }

}

