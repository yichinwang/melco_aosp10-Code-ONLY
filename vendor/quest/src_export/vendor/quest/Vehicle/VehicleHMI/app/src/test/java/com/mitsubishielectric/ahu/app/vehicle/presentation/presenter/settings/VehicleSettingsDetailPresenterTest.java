package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings;

import android.content.Context;
import android.widget.RadioButton;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.ILicenseSettingView;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.ITrailerTypeView;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsDetailModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.ITirePressureSettingsView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.ITrailerPopupSettingsView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.IVehicleSettingsContainerView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.IVehicleSettingsDetailView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.IAudioSettingsView;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleSettingsDetailPresenter.class, Util.class, LogUtility.class,VsmServiceInterfaceManager.class,SystemSettingsInterfaceManager.class, ISystemSettingServiceListener.Stub.class,VehicleSettingsPropertyPool.class,VehicleSettingsProperty.class})
public class VehicleSettingsDetailPresenterTest {

    /**
     * Instance of VehicleSettingsDetailModel
     */
    @Mock
    private VehicleSettingsDetailModel mVehicleSettingsDetailModel;

    /**
     * Variable to hold settings list.
     */
    @Mock
    private ArrayList<SettingsListItem> mSettingsList;

    /**
     * Variable to hold settings list.
     */
    private SettingsListItem settingListItem;

    /**
     * Variable to hold settings Id list.
     */
    private ArrayList<Integer> mSettingIdList;

    /**
     * Instance of Util
     */
    @Mock
    Util mUtil;

    /**
     * Instance of IVehicleSettingsDetailView
     */
    @Mock
    IVehicleSettingsDetailView iVehicleSettingsDetailView;

    /**
     * Instance of IAudioSettingsBaseView interface.
     */
    @Mock
    private IAudioSettingsView mAudioSettingsView;

    /**
     * Instance of IVehicleSettingsListView interface.
     */
    @Mock
    private IVehicleSettingsDetailView mVehicleSettingsDetailView;

    /**
     * Instance of LogDog
     */
    @Mock
    private LogUtility mLoggerInstance;

    /**
     * Instance of IAudioSettingsView
     */
    @Mock
    IAudioSettingsView iAudioSettingsView;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of VehicleSettingsModel
     */
    @Mock
    private VehicleSettingsModel mVehicleSettingsModel;

    /**
     * Radio button array list
     */
    @Mock
    ArrayList<RadioButton> mRradioButtonArrayList;

    /**
     * Instance of VehicleSettingsDetailPresenter
     */
    @Mock
    VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter;

    /**
     * Instance of IVehicleSettingsContainerView
     */
    @Mock
    IVehicleSettingsContainerView mVehicleSettingsContainerView;

    /**
     * Variable is used to hold the reference of ITrailerPopupSettingsView
     */
    @Mock
    ITrailerPopupSettingsView mTrailerPopupSettingsView;

    @Mock
    VehicleSettingsProperty view;


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleSettingsDetailPresenter.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleSettingsDetailPresenter, value);
    }


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleSettingsDetailPresenter.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        try {
            PowerMockito.whenNew(VehicleSettingsDetailModel.class).withNoArguments().thenReturn(mVehicleSettingsDetailModel);
            PowerMockito.whenNew(Util.class).withNoArguments().thenReturn(mUtil);
        } catch (Exception e) {
            e.printStackTrace();
        }

        when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
            .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
//        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
//        SystemSettingsInterfaceManager systemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);
//        PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
//            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
//                ->systemSettingsInterfaceManager);
       // setPrivateField("mLoggerInstance", mLoggerInstance);
        mVehicleSettingsDetailPresenter = new VehicleSettingsDetailPresenter(iVehicleSettingsDetailView, iAudioSettingsView);

    }

    /**
     * Method to be called after a test case to release the resources
     */
    @After
    public void tearDown(){
        mSettingsList = null;
    }

    /**
     * Method to load Settings list data
     */
    public void initSettingsListData() {
        mSettingsList.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.LIGHTS,
                0,0,null, true));
        mSettingsList.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.AUDIO,
                0,0,null, true));
        mSettingsList.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.UNITS,
                0,0,null, true));
        mSettingsList.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.MIRRORS,
                0,0,null, true));
        mSettingsList.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                0,0,null, true));
        mSettingsList.add( new SettingsListItem(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                0,0,null, true));

        mSettingsList.add( new SettingsListItem(VsmServiceInterfaceConstants.Kind.ENGINEERING_MODE,
                0,0,null, true));
        mSettingsList.add( new SettingsListItem(VsmServiceInterfaceConstants.Kind.DEALER_MODE,
                0,0,null, true));
        mSettingsList.add( new SettingsListItem(VsmServiceInterfaceConstants.Kind.ANTI_THEFT,
                0,0,null, true));
        mSettingsList.add( new SettingsListItem(VsmServiceInterfaceConstants.Kind.COMPASS,
                0,0,null, true));
    }


    @Test
    public void testaddVehicleSettingsDetailPresenter() throws Exception {
        mVehicleSettingsDetailPresenter.addVehicleSettingsDetailPresenter(mVehicleSettingsContainerView);
    }


    @Test
    public void testAddViewListener() throws Exception {
       // vehicleSettingsDetailPresenter.addViewListener(new ThirdPartyLicenseFragment());
    }

    @Test
    public void testLoadSettingsDetailList_if() throws Exception {
        when(mVehicleSettingsDetailModel.getSettingsDetailList(anyInt())).thenReturn(mSettingsList);
        when(mVehicleSettingsDetailModel.getActiveSettingsDetailId()).thenReturn(0);
        iVehicleSettingsDetailView.updateSettingsDetailsHeader(anyInt());
        iVehicleSettingsDetailView.updateSettingsDetailList(mSettingsList);


        mVehicleSettingsDetailPresenter.loadSettingsDetailList();

        verify(iVehicleSettingsDetailView, times(2)).
                updateSettingsDetailList(mVehicleSettingsDetailModel.getSettingsDetailList(anyInt()));
    }

    @Test
    public void testLoadSettingsDetailList_else() throws Exception {
        when(mVehicleSettingsDetailModel.getSettingsDetailList(anyInt())).thenReturn(mSettingsList);
        when(mVehicleSettingsDetailModel.getActiveSettingsDetailId()).thenReturn(-1);
        iVehicleSettingsDetailView.updateSettingsDetailsHeader(anyInt());
        iVehicleSettingsDetailView.updateSettingsDetailList(mSettingsList);


        mVehicleSettingsDetailPresenter.loadSettingsDetailList();

        verify(iVehicleSettingsDetailView, times(1)).
                updateSettingsDetailList(mVehicleSettingsDetailModel.getSettingsDetailList(anyInt()));
    }

//    @Test
//    public void testLoadAudioSettingsListItem() throws Exception {
//        when(mVehicleSettingsDetailModel.getSettingsDetailList(anyInt())).thenReturn(new ArrayList<SettingsListItem>(Arrays.asList(new SettingsListItem(0, 0, 0, new int[]{0}, true, 0))));
//        mAudioSettingsView.loadAudioSettingsView(mSettingsList);
////        mLoggerInstance.warn(any());
//
//        vehicleSettingsDetailPresenter.loadAudioSettingsListItem();
//    }
//
//    @Test
//    public void testLoadClockAndDateDetails() throws Exception {
//        mVehicleSettingsDetailModel.setSettingData(anyInt());
//        mVehicleSettingsDetailModel.updateSettingsDetialViewId();
//        mVehicleSettingsDetailView.updateSettingsDetailList(mSettingsList);
//
//        when(mVehicleSettingsDetailModel.getSettingsDetailList(anyInt())).thenReturn(new ArrayList<SettingsListItem>(Arrays.asList(new SettingsListItem(0, 0, 0, new int[]{0}, true, 0))));
//        when(mVehicleSettingsDetailModel.getActiveSettingsDetailId()).thenReturn(0);
//
//        vehicleSettingsDetailPresenter.loadClockAndDateDetails();
//    }
//
//    @Test
//    public void testLoadMyProfileDetails() throws Exception {
//        when(mVehicleSettingsDetailModel.getSettingsDetailList(anyInt())).thenReturn(new ArrayList<SettingsListItem>(Arrays.asList(new SettingsListItem(0, 0, 0, new int[]{0}, true, 0))));
//        when(mVehicleSettingsDetailModel.getActiveSettingsDetailId()).thenReturn(0);
//
//        vehicleSettingsDetailPresenter.loadMyProfileDetails();
//    }

//    @Test
//    public void testLoadNotificationDetails() throws Exception {
//        when(mVehicleSettingsDetailModel.getSettingsDetailList(anyInt())).thenReturn(new ArrayList<SettingsListItem>(Arrays.asList(new SettingsListItem(0, 0, 0, new int[]{0}, true, 0))));
//        when(mVehicleSettingsDetailModel.getActiveSettingsDetailId()).thenReturn(0);
//
//        vehicleSettingsDetailPresenter.loadNotificationDetails();
//    }

    @Test
    public void testLoadSystemTrustedCredentials() throws Exception {
        when(mVehicleSettingsDetailModel.getSettingsDetailList(anyInt())).thenReturn(mSettingsList);
        when(mVehicleSettingsDetailModel.getActiveSettingsDetailId()).thenReturn(0);

        mVehicleSettingsDetailPresenter.loadSystemTrustedCredentials();
    }

    @Test
    public void testHandelTimeoutScreen() throws Exception {
        mVehicleSettingsDetailPresenter.handelTimeoutScreen();
    }

    @Test
    public void testHandleRadioDabCategoriesBack() throws Exception {
        mVehicleSettingsDetailPresenter.handleRadioDabCategoriesBack();
    }

    @Test
    public void testHandleRadioSetupBack() throws Exception {
        mVehicleSettingsDetailPresenter.handleRadioSetupBack();
    }

    /**
     * @brief Method to test loadSettingsListViewOnTimeout.
     */
    @Test
    public void test_loadSettingsListViewOnTimeout() throws Exception {
        when(mVehicleSettingsDetailModel.getViewChangeList()).thenReturn(new ArrayList<Integer>(Arrays.asList(Integer.valueOf(0))));
        mVehicleSettingsDetailPresenter.loadSettingsListViewOnTimeout();
    }

    /**
     * @brief Method to test loadSettingsListViewOnTimeout_else condition.
     */
    @Test
    public void test_loadSettingsListViewOnTimeout_else() throws Exception {
        ArrayList<Integer> arrayList= new ArrayList<Integer>(Arrays.asList(Integer.valueOf(null)));
        //when(mVehicleSettingsDetailModel.getViewChangeList()).thenReturn(arrayList);
        when(arrayList.isEmpty()).thenReturn(false);
        mVehicleSettingsDetailPresenter.loadSettingsListViewOnTimeout();
    }
    /**
     * @brief Method to test loadSettingsListViewOnTimeout1.
     */
    @Test
    public void test_loadSettingsListViewOnTimeout1() throws Exception {
        when(mVehicleSettingsDetailModel.getViewChangeList()).thenReturn(new ArrayList<Integer>(Arrays.asList(Integer.valueOf(0))));
    }

    /**
     * @brief Method to test GetSelectedPosition .
     */
    @Test
    public void testGetSelectedPosition() throws Exception {
        mVehicleSettingsDetailPresenter.getSelectedPosition();
    }

    /**
     * @brief Method to test startObserver.
     */
    @Test
    public void teststartObserver() throws Exception {
        mVehicleSettingsDetailPresenter.startObserver();
    }
    /**
     * @brief Method to test  onSettingsViewChanged.
     */
    @Test
    public void testonSettingsViewChanged() throws Exception {
        mVehicleSettingsDetailPresenter.onSettingsViewChanged(1,any());
    }
    /**
     * @brief Method to test  onSettingsViewChanged with two parameters.
     */
    @Test (expected = Exception.class)
    public void testonSettingsViewChanged1() throws Exception {
        mVehicleSettingsDetailPresenter.onSettingsViewChanged(1,1);
    }
    /**
     * @brief Method to test  onSettingsViewChanged with one parameters.
     */
    @Test (expected = Exception.class)
    public void testonSettingsViewChanged2() throws Exception {
        mVehicleSettingsDetailPresenter.onSettingsViewChanged(1);
    }

    @Test
    public void testOnSettingsViewChanged_RadioButton() throws Exception {
        ArrayList<SettingsListItem> settingDetailListItems = new ArrayList<>();
        settingDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                1, 0, null, true));
        setPrivateField("mSettingDetailListItems", settingDetailListItems);
        mVehicleSettingsDetailPresenter.onSettingsViewChanged(0, mRradioButtonArrayList);
    }

    @Test
    public void testOnSettingsViewChanged() throws Exception {
        ArrayList<SettingsListItem> settingDetailListItems = new ArrayList<>();
        settingDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                1, 0, null, true));
        setPrivateField("mSettingDetailListItems", settingDetailListItems);
        mVehicleSettingsDetailPresenter.onSettingsViewChanged(0, 1);
    }

    @Test
    public void testOnSettingsViewChanged_Boolean() throws Exception {
        List<SettingsListItem> settingDetailListItems = new ArrayList<>();
        settingDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                1, 0, null, true));
        setPrivateField("mSettingDetailListItems", settingDetailListItems);
        mVehicleSettingsDetailPresenter.onSettingsViewChanged(0, true);
    }

    @Test
    public void testOnSettingsViewChanged_Int() throws Exception {
        ArrayList<SettingsListItem> settingDetailListItems = new ArrayList<>();
        settingDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                1, 0, null, true));
        setPrivateField("mSettingDetailListItems", settingDetailListItems);
        mVehicleSettingsDetailPresenter.onSettingsViewChanged(0);
    }

    @Test
    public void testOnSettingsViewChangedForSubListSelection() throws Exception {
        ArrayList<SettingsListItem> settingDetailListItems = new ArrayList<>();
        settingDetailListItems.add(0,new SettingsListItem(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                1, 0, null, true));
        setPrivateField("mSettingDetailListItems", settingDetailListItems);
        mVehicleSettingsDetailPresenter.onSettingsViewChangedForSubListSelection(0);
    }

    @Test
    public void testOnSettingsViewChangedForShortcut() throws Exception {
       SettingsListItem settingsListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                1, 0, null, true);
        ArrayList<SettingsListItem> settingDetailListItems = new ArrayList<>();
        settingsListItem.setRestrictionStatus(1);
        settingDetailListItems.add(settingsListItem);
        setPrivateField("mSettingDetailListItems", settingDetailListItems);
        mVehicleSettingsDetailPresenter.onSettingsViewChangedForShortcut(0);
    }

    /**
     * @brief Method to test loadSettingsDetailSubList().
     */
    @Test
    public void test_loadSettingsDetailSubList() throws Exception {
        ArrayList<SettingsListItem> settingDetailListItems = new ArrayList<>();
        settingDetailListItems.add(new SettingsListItem(55,
                1, 0, null, true));
        setPrivateField("mSettingDetailListItems", settingDetailListItems);
        mVehicleSettingsDetailPresenter.loadSettingsDetailSubList(0);
    }


    @Test
    public void testLoadSettingsListView() throws Exception {
        mVehicleSettingsDetailPresenter.loadSettingsListView();
    }

    @Test
    public void test_handelTimeoutScreen() throws Exception {
        mVehicleSettingsDetailPresenter.handelTimeoutScreen();
    }

    @Test
    public void testResetTimeoutScreen() throws Exception {
        mVehicleSettingsDetailPresenter.resetTimeoutScreen();
    }

    @Test
    public void testStartObserver() throws Exception {
        mVehicleSettingsDetailPresenter.startObserver();
    }

    @Test
    public void testStopObserver() throws Exception {
        mVehicleSettingsDetailPresenter.stopObserver();
    }


    @Test
    public void testOnSettingsPropertyChanged() throws Exception {
        when(mVehicleSettingsDetailModel.getSettingsDetailList(anyInt())).thenReturn(new ArrayList<SettingsListItem>(Arrays.asList(new SettingsListItem(0, 0, 0, new int[]{0}, true, 0))));
        when(mVehicleSettingsDetailModel.getActiveViewId()).thenReturn(0);

        mVehicleSettingsDetailPresenter.onSettingsPropertyChanged(new ArrayList<SettingsListItem>(Arrays.asList(new
                SettingsListItem(0, 0, 0, new int[]{0}, true, 0))), 0, 23);
    }

    @Test
    public void testHideProgressbar() throws Exception {
        mVehicleSettingsDetailPresenter.hideProgressbar();
    }


    @Test
    public void testSetAudioSettings() throws Exception {
        mVehicleSettingsDetailPresenter.setAudioSettings(0, 0);
    }

    @Test
    public void testGetAudioSettings() throws Exception {
        when(mVehicleSettingsDetailModel.getSettingValue(anyInt())).thenReturn(0);

        int result = mVehicleSettingsDetailPresenter.getAudioSettings(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testUpdateView() throws Exception {
        mVehicleSettingsDetailPresenter.updateView();
    }

    @Test
    public void testUpdateListView() throws Exception {
        mVehicleSettingsDetailPresenter.updateListView();
    }

//    @Test
//    public void testOnDistractionStatusChanged() throws Exception {
//        when(mVehicleSettingsDetailModel.getSettingsDetailList(anyInt())).thenReturn(new ArrayList<SettingsListItem>(Arrays.asList(new SettingsListItem(0, 0, 0, new int[]{0}, true, 0))));
//        when(mVehicleSettingsDetailModel.getActiveSettingsDetailId()).thenReturn(0);
//
//        vehicleSettingsDetailPresenter.onDistractionStatusChanged();
//    }
//
//    @Test
//    public void testOnExternalInputKeyObserved() throws Exception {
//        when(mVehicleSettingsDetailModel.getActiveViewId()).thenReturn(0);
//
//        vehicleSettingsDetailPresenter.onExternalInputKeyObserved(0);
//    }

    @Test
    public void testUpdateImplementationStatus() throws Exception {
        mVehicleSettingsDetailPresenter.updateImplementationStatus(Boolean.TRUE);
    }

    @Test
    public void testNotifyAudioSettingsUpdate() throws Exception {
        mVehicleSettingsDetailPresenter.notifyAudioSettingsUpdate(0, 0);
    }

    /**
     * @brief Method to test test_fetchItemsForThirdLayer.
     */
    @Test
    public void test_fetchItemsForThirdLayer() throws Exception {

        ArrayList<Integer> audiosettingItem=new ArrayList<>();

        for(int i=185;i<200;i++){
            audiosettingItem.add(i);
        }

        when(mUtil.getAudioSettingsItems()).thenReturn(audiosettingItem);

        Method method = mVehicleSettingsDetailPresenter.getClass()
                .getDeclaredMethod("fetchItemsForThirdLayer",int.class,int.class);
        method.setAccessible(true);
        for(int i=185;i<200;i++) {
            method.invoke(mVehicleSettingsDetailPresenter, i, 0);
        }

        ArrayList<Integer> systemLicenseItems=new ArrayList<>();

        for(int i=2003;i<2013;i++){
            systemLicenseItems.add(i);
        }

        when(mUtil.getSystemLicenseItems()).thenReturn(systemLicenseItems);
        for(int i=2003;i<2013;i++) {
            method.invoke(mVehicleSettingsDetailPresenter, i, 0);
        }

        systemLicenseItems.clear();
        for(int i=2003;i<2013;i++) {
            method.invoke(mVehicleSettingsDetailPresenter, i, 298);
        }

        for(int i=1420;i<1425;i++) {
            method.invoke(mVehicleSettingsDetailPresenter, i, 1421);
        }

        int [] settingId  = {100, 105, 160, 185, 1, 1449, 1421, 180, 334};
        for(int i = 0; i < settingId.length; i++) {
            method.invoke(mVehicleSettingsDetailPresenter, settingId[i], 218);
        }
    }

    @Test
    public void test_fetchItemsForThirdLayer_vehicleSettingsContainerViewNotNull()
            throws Exception {
        setPrivateField("mVehicleSettingsContainerView", mVehicleSettingsContainerView);
        int settingId[] = {3046, 3047, 3048, 2045};
        for (int i = 0; i < settingId.length; i++) {
            setPrivateMethod("fetchItemsForThirdLayer", int.class, int.class)
                    .invoke(mVehicleSettingsDetailPresenter, settingId[i], 45);
        }
    }


    @Test
    public void testUpdateDriverDistractionStatus() throws Exception {
        mVehicleSettingsDetailPresenter.updateDriverDistractionStatus();
    }

    @Test
    public void testUpdateSettingsContainerBankScroller() throws Exception {
        setPrivateField("mVehicleSettingsContainerView", mVehicleSettingsContainerView);
        mVehicleSettingsDetailPresenter.updateSettingsContainerBankScroller();
    }

    /**
     * @brief Method to test updateSettingsContainerBankScroller with VehicleSettingsContainerView
     * null.
     */
    @Test
    public void test_updateSettingsContainerBankScroller_vehicleSettingsContainerViewNull() throws Exception {
        setPrivateField("mVehicleSettingsContainerView", null);
        mVehicleSettingsDetailPresenter.updateSettingsContainerBankScroller();
    }

    @Test
    public void testOnLanguageChanged() throws Exception {
        when(mVehicleSettingsDetailModel.getActiveSettingsDetailId()).thenReturn(0);

        mVehicleSettingsDetailPresenter.onLanguageChanged();
    }

    @Test
    public void testLoadLicenseData() throws Exception {
        mVehicleSettingsDetailPresenter.loadLicenseData(null);
    }

    @Test
    public void testUpdateDetailView() throws Exception {
        when(mVehicleSettingsDetailModel.getViewChangeList()).thenReturn(new ArrayList<Integer>(Arrays.asList(Integer.valueOf(0))));

        mVehicleSettingsDetailPresenter.updateDetailView();
    }

    @Test
    public void testOnDeveloperOptionTap() throws Exception {
        mVehicleSettingsDetailPresenter.onDeveloperOptionTap(0);
    }

    @Test
    public void testOnDeveloperOptionEnabled() throws Exception {
        mVehicleSettingsDetailPresenter.onDeveloperOptionEnabled();
    }

    @Test
    public void testOnDeveloperOptionAlreadyEnabled() throws Exception {
        mVehicleSettingsDetailPresenter.onDeveloperOptionAlreadyEnabled();
    }

    @Test
    public void testOnSamDisabled() throws Exception {
        mVehicleSettingsDetailPresenter.onSamDisabled();
    }

    /**
     * @brief Method to test audioSettingsChanged.
     */
    @Test
    public void testAudioSettingsChanged() throws Exception {
        mVehicleSettingsDetailPresenter.audioSettingsChanged(0);
    }

    /**
     * @brief Method to test getFadeStatusValue.
     */
    @Test
    public void testGetFadeStatusValue() throws Exception {
        when(mVehicleSettingsDetailModel.getFadeStatusValue()).thenReturn(0);

        int result = mVehicleSettingsDetailPresenter.getFadeStatusValue();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getSettingsViewListCount.
     */
    @Test
    public void testGetSettingsViewListCount() throws Exception {
        when(mVehicleSettingsDetailModel.getViewChangeList()).thenReturn(new ArrayList<Integer>(Arrays.asList(Integer.valueOf(0))));

        int result = mVehicleSettingsDetailPresenter.getSettingsViewListCount();
        Assert.assertTrue("success", 0<=result);
    }

    /**
     * @brief Method to test removeLastView.
     */
    @Test
    public void testRemoveLastView() throws Exception {
        when(mVehicleSettingsDetailModel.getViewChangeList()).thenReturn(new ArrayList<Integer>(Arrays.asList(Integer.valueOf(0))));

        mVehicleSettingsDetailPresenter.removeLastView(0);
    }

    /**
     * @brief Method to test getTrailerSurroundCameraData.
     */
    @Test
    public void test_getTrailerSurroundCameraData() throws Exception {
        when( mVehicleSettingsDetailPresenter.getTrailerSurroundCameraData(0)).thenReturn(1);
        int result = mVehicleSettingsDetailPresenter.getTrailerSurroundCameraData(0);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test getActiveSettingsDetailId.
     */
    @Test
    public void test_getActiveSettingsDetailId() throws Exception {
        when( mVehicleSettingsDetailPresenter.getActiveSettingsDetailId()).thenReturn(1);
        int result = mVehicleSettingsDetailPresenter.getActiveSettingsDetailId();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test showDdcPopup.
     */
    @Test
    public void test_showDdcPopup() throws Exception {
        setPrivateField("mVehicleSettingsDetailModel", mVehicleSettingsDetailModel);
        mVehicleSettingsDetailPresenter.showDdcPopup(22, 5);
    }

    /**
     * @brief Method to test getJudgmentType.
     */
    @Test
    public void test_getJudgmentType() throws Exception {
        when( mVehicleSettingsDetailPresenter.getJudgmentType()).thenReturn(1);
        int result = mVehicleSettingsDetailPresenter.getJudgmentType();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test getJudgmentState.
     */
    @Test
    public void test_getJudgmentState() throws Exception {
        when( mVehicleSettingsDetailPresenter.getJudgmentState()).thenReturn(1);
        int result = mVehicleSettingsDetailPresenter.getJudgmentState();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test isOpenFromUserProfile.
     */
    @Test
    public void test_isOpenFromUserProfile() throws Exception {
        mVehicleSettingsDetailPresenter.isOpenFromUserProfile();
    }

    /**
     * @brief Method to test getworkingConditions.
     */
    @Test
    public void test_getworkingConditions() throws Exception {
        when( mVehicleSettingsDetailPresenter.getworkingConditions()).thenReturn(1);
        int result = mVehicleSettingsDetailPresenter.getworkingConditions();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test showDriverDistractionPopup.
     */
    @Test
    public void test_showDriverDistractionPopup() throws Exception {
        mVehicleSettingsDetailPresenter.showDriverDistractionPopup();
    }

    /**
     * @brief Method to test setTirePressureListOnDriverDistarction.
     */
    @Test
    public void test_setTirePressureListOnDriverDistarction() {
        mVehicleSettingsDetailPresenter.setTirePressureListOnDriverDistarction(25);
    }

    /**
     * @brief Method to test setTirePressureListOnDriverDistarction.
     */
    @Test
    public void test_setTirePressureListOnDriverDistarction_vehicleSettingsDetailViewNull()
            throws Exception {
        int settingId = 22;
        setPrivateField("mVehicleSettingsDetailView", null);
        mVehicleSettingsDetailPresenter.setTirePressureListOnDriverDistarction(settingId);
    }

    /**
     * @brief Method to test setTirePressureListOnDriverDistarction.
     */
    @Test
    public void test_setTirePressureListOnDriverDistarction_lessThanZero() {
        mVehicleSettingsDetailPresenter.setTirePressureListOnDriverDistarction(-1);
    }

    /**
     * @brief Method to test getSettingsSelectedIndex.
     */
    @Test
    public void test_getSettingsSelectedIndex() throws Exception {
        setPrivateField("mVehicleSettingsContainerView", mVehicleSettingsContainerView);
        when( mVehicleSettingsContainerView.getBankScrollSelectedIndex()).thenReturn(1);
        int result = mVehicleSettingsDetailPresenter.getSettingsSelectedIndex();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test getSettingsSelectedIndex with VehicleSettingsContainerView null.
     */
    @Test
    public void test_getSettingsSelectedIndex_vehicleSettingsContainerViewNotNull() throws Exception {
        setPrivateField("mVehicleSettingsContainerView", null);
        mVehicleSettingsDetailPresenter.getSettingsSelectedIndex();
    }

    /**
     * @brief Method to test resetToMain.
     */
    @Test
    public void test_resetToMain() throws Exception {
        VehicleSettingsPropertyPool vehicleSettingsPropertyPool=PowerMockito.mock(VehicleSettingsPropertyPool.class);
        PowerMockito.mockStatic(VehicleSettingsPropertyPool.class);
        PowerMockito.when(VehicleSettingsPropertyPool.getInstance())
            .thenAnswer((Answer<VehicleSettingsPropertyPool>) invocation
                ->vehicleSettingsPropertyPool);

        Field privateField = mVehicleSettingsDetailModel.getClass().getDeclaredField("mSettingsView");
        privateField.setAccessible(true);
        privateField.set(mVehicleSettingsDetailModel,view );


        mVehicleSettingsDetailPresenter.resetToMain();
    }

    /**
     * @brief Method to test isSystemSettingServiceInterfaceAvailable.
     */
    @Test
    public void test_isSystemSettingServiceInterfaceAvailable() throws Exception {
       boolean isAvailable
               = mVehicleSettingsDetailPresenter.isSystemSettingServiceInterfaceAvailable();
       Assert.assertFalse(isAvailable);
    }

    /**
     * @brief Method to test getAutoOnDriverComfort.
     */
    @Test
    public void test_getAutoOnDriverComfort() throws Exception {
        when( mVehicleSettingsDetailPresenter.getAutoOnDriverComfort()).thenReturn(1);
        int result = mVehicleSettingsDetailPresenter.getAutoOnDriverComfort();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test getTrailerTypeValue.
     */
    @Test
    public void test_getTrailerTypeValue() throws Exception {
        when( mVehicleSettingsDetailPresenter.getTrailerTypeValue()).thenReturn(1);
        int result = mVehicleSettingsDetailPresenter.getTrailerTypeValue();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test getTrailerCameraHeightValue.
     */
    @Test
    public void test_getTrailerCameraHeightValue() throws Exception {
        when( mVehicleSettingsDetailPresenter.getTrailerCameraHeightValue()).thenReturn(1);
        int result = mVehicleSettingsDetailPresenter.getTrailerCameraHeightValue();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test getTrailerWidthValue.
     */
    @Test
    public void test_getTrailerWidthValue() throws Exception {
        when( mVehicleSettingsDetailPresenter.getTrailerWidthValue()).thenReturn(1);
        int result = mVehicleSettingsDetailPresenter.getTrailerWidthValue();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test getTrailerLengthValue.
     */
    @Test
    public void test_getTrailerLengthValue() throws Exception {
        when( mVehicleSettingsDetailPresenter.getTrailerLengthValue()).thenReturn(1);
        int result = mVehicleSettingsDetailPresenter.getTrailerLengthValue();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test getVehicleModel.
     */
    @Test
    public void test_getVehicleModel() throws Exception {
        when( mVehicleSettingsDetailPresenter.getVehicleModel()).thenReturn(1);
        int result = mVehicleSettingsDetailPresenter.getVehicleModel();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test onInfoSelection.
     */
    @Test
    public void test_onInfoSelection() throws Exception {
        mVehicleSettingsDetailPresenter.onInfoSelection(33,1);
    }

    /**
     * @brief Method to test updateSettingView.
     */
    @Test
    public void test_updateSettingView() throws Exception {
        ILicenseSettingView licenseSettingView = Mockito.mock(ILicenseSettingView.class);
        setPrivateField("mLicenseSettingView", licenseSettingView);
        mVehicleSettingsDetailPresenter.updateSettingView(33,"propertyValue");
    }

    /**
     * @brief Method to test onRefreshLanguageList.
     */
    @Test
    public void test_onRefreshLanguageList() throws Exception {
        mVehicleSettingsDetailPresenter.onRefreshLanguageList();
    }

    /**
     * @brief Method to test onRefreshLanguageList with not valid setting id.
     */
    @Test
    public void test_onRefreshLanguageList_settingIdNotValid() throws Exception {
        when(mVehicleSettingsDetailModel.getActiveSettingsDetailId()).thenReturn(34);
        mVehicleSettingsDetailPresenter.onRefreshLanguageList();
    }

    /**
     * @brief Method to test notifyPowerModeChangeInTrailer.
     */
    @Test
    public void test_notifyPowerModeChangeInTrailer() throws Exception {
        mVehicleSettingsDetailPresenter.notifyPowerModeChangeInTrailer(2234, 1);
    }

    /**
     * @brief Method to test notifyDeleteTyrePressureConfiguration.
     */
    @Test
    public void test_notifyDeleteTyrePressureConfiguration() throws Exception {
        mVehicleSettingsDetailPresenter.notifyDeleteTyrePressureConfiguration(2234, 1);
    }

    /**
     * @brief Method to test notifyDeleteTirePressure.
     */
    @Test
    public void test_notifyDeleteTirePressure() throws Exception {
        int id[] = {3075, 3252, 3656, 3298, 4000};
        for (int i = 0; i < id.length; i++) {
            mVehicleSettingsDetailPresenter.notifyDeleteTirePressure(id[i], 1);
        }
    }

    /**
     * @brief Method to test notifyDeleteTirePressure with mVehicleSettingsContainerView not null.
     */
    @Test
    public void test_notifyDeleteTirePressure_vehicleSettingsContainerViewNotNull() throws Exception {
        int id[] = {3075, 3252, 3656, 3298, 4000};
        setPrivateField("mVehicleSettingsContainerView",mVehicleSettingsContainerView);
        for (int i = 0; i < id.length; i++) {
            mVehicleSettingsDetailPresenter.notifyDeleteTirePressure(id[i], 1);
        }
    }

    /**
     * @brief Method to test notifyAudioSettingsListUpdate.
     */
    @Test
    public void test_notifyAudioSettingsListUpdate() throws Exception {
        mVehicleSettingsDetailPresenter.notifyAudioSettingsListUpdate(2234);

    }

    /**
     * @brief Method to test notifyAudioSettingsListUpdate.
     */
    @Test
    public void test_notifyAudioSettingsListUpdate_without_parameter() throws Exception {
        mVehicleSettingsDetailPresenter.notifyAudioSettingsListUpdate();

    }

    /**
     * @brief Method to test onExternalInputKeyObserved.
     */
    @Test
    public void test_onExternalInputKeyObserved() throws Exception {
        mVehicleSettingsDetailPresenter.onExternalInputKeyObserved(12);
    }

    /**
     * @brief Method to test updateSettingsList.
     */
    @Test
    public void test_updateSettingsList() throws Exception {
        mVehicleSettingsDetailPresenter.updateSettingsList();

    }

    /**
     * @brief Method to test onDistractionStatusChangedForReset.
     */
    @Test
    public void test_onDistractionStatusChangedForResett() throws Exception {
        mVehicleSettingsDetailPresenter.onDistractionStatusChangedForReset();
    }

    /**
     * @brief Method to test onDistractionStatusChanged.
     */
    @Test
    public void test_onDistractionStatusChanged() throws Exception {
        mVehicleSettingsDetailPresenter.onDistractionStatusChanged();
    }

    /**
     * @brief Method to test notifyTirePressurePairingUpdate.
     */
    @Test
    public void test_notifyTirePressurePairingUpdate() throws Exception {
        mVehicleSettingsDetailPresenter.notifyTirePressurePairingUpdate(3070, 1);
    }

    /**
     * @brief Method to test setInitialItemPosition.
     */
    @Test
    public void test_setInitialItemPosition() throws Exception {
        mVehicleSettingsDetailPresenter.setInitialItemPosition(true);
    }

    /**
     * @brief Method to test getInitialItemPosition.
     */
    @Test
    public void test_getInitialItemPosition() throws Exception {
        mVehicleSettingsDetailPresenter.getInitialItemPosition();
    }

    /**
     * @brief Method to test updateTirePressure.
     */
    @Test
    public void test_updateTirePressure() throws Exception {
        mVehicleSettingsDetailPresenter.updateTirePressure(32, 1);
    }

    /**
     * @brief Method to test setReturnFromLanguage.
     */
    @Test
    public void test_setReturnFromLanguage() throws Exception {
        mVehicleSettingsDetailPresenter.setReturnFromLanguage(true);
    }

    /**
     * @brief Method to test isThirdLevelSettingDetail.
     */
    @Test
    public void test_isThirdLevelSettingDetail() throws Exception {
        setPrivateMethod("isThirdLevelSettingDetail", int.class)
                .invoke(mVehicleSettingsDetailPresenter,1348);
    }

    /**
     * @brief Method to test isThirdLevelSettingDetail.
     */
    @Test
    public void test_isThirdLevelSettingDetail_defaultPropertyType() throws Exception {
        setPrivateMethod("isThirdLevelSettingDetail", int.class)
                .invoke(mVehicleSettingsDetailPresenter,1);
    }

    /**
     * @brief Method to test isReturnFromLanguage.
     */
    @Test
    public void test_isReturnFromLanguage() {
        mVehicleSettingsDetailPresenter.isReturnFromLanguage();
    }


    /**
     * @brief Method to test setContext.
     */
    @Test
    public void test_setContext()  {
        mVehicleSettingsDetailPresenter.setContext(mContext, true);
    }

    /**
     * @brief Method to test getKeySenseTimerStatus.
     */
    @Test
    public void test_getKeySenseTimerStatus()  {
        mVehicleSettingsDetailPresenter.getKeySenseTimerStatus();
    }

    /**
     * @brief Method to test closeKeypad.
     */
    @Test
    public void test_closeKeypad() {
        mVehicleSettingsDetailPresenter.closeKeypad();
    }

    /**
     * @brief Method to test startKeysenseSettingsList.
     */
    @Test
    public void test_startKeysenseSettingsList()  {
        mVehicleSettingsDetailPresenter.startKeysenseSettingsList(1, 0);
    }

    /**
     * @brief Method to test showPinSetUpKeyPad.
     */
    @Test
    public void test_showPinSetUpKeyPad() {
        mVehicleSettingsDetailPresenter.showPinSetUpKeyPad(1);
    }

    /**
     * @brief Method to test handelResetTimeoutScreen.
     */
    @Test
    public void test_handelResetTimeoutScreen() {
        mVehicleSettingsDetailPresenter.handelResetTimeoutScreen();
    }

    /**
     * @brief Method to test loadNotificationDetails.
     */
    @Test
    public void test_loadNotificationDetails() {
        mVehicleSettingsDetailPresenter.loadNotificationDetails();
    }

    /**
     * @brief Method to test loadMyProfileDetails.
     */
    @Test
    public void test_loadMyProfileDetails() {
        mVehicleSettingsDetailPresenter.loadMyProfileDetails();
    }

    /**
     * @brief Method to test loadClockAndDateDetails.
     */
    @Test
    public void test_loadClockAndDateDetails() {
        mVehicleSettingsDetailPresenter.loadClockAndDateDetails();
    }

    /**
     * @brief Method to test loadClockAndDateDetails with VehicleSettingsDetailView null.
     */
    @Test
    public void test_loadClockAndDateDetails_vehicleSettingsDetailViewNull() throws Exception {
        setPrivateField("mVehicleSettingsDetailView", null);
        mVehicleSettingsDetailPresenter.loadClockAndDateDetails();
    }

    /**
     * @brief Method to test notifyTrailerType.
     */
    @Test
    public void test_notifyTrailerType() {
        mVehicleSettingsDetailPresenter.notifyTrailerType(12,0);
    }

    /**
     * @brief Method to test notifyTrailerType with TrailerTypeView not null.
     */
    @Test
    public void test_notifyTrailerType_trailerTypeViewNotNull() throws Exception {
        ITrailerTypeView iTrailerTypeView
                = Mockito.mock(ITrailerTypeView.class);
        setPrivateField("mTrailerTypeView", iTrailerTypeView);
        mVehicleSettingsDetailPresenter.notifyTrailerType(12,0);
    }

    /**
     * @brief Method to test onNotifyPopupAutoClose.
     */
    @Test
    public void test_onNotifyPopupAutoClose() {
        mVehicleSettingsDetailPresenter.onNotifyPopupAutoClose();
    }

    /**
     * @brief Method to test setIsOpenFromDeleteTireSettings.
     */
    @Test
    public void test_setIsOpenFromDeleteTireSettings() {
        mVehicleSettingsDetailPresenter.setIsOpenFromDeleteTireSettings(true);
    }

    /**
     * @brief Method to test setBackButtonPressed.
     */
    @Test
    public void test_setBackButtonPressed() {
        mVehicleSettingsDetailPresenter.setBackButtonPressed();
    }

    /**
     * @brief Method to test onNotifyPopupAutoClose with trailerPopupSettingsView not null.
     */
    @Test
    public void test_onNotifyPopupAutoClose_trailerPopupSettingsViewNotNull() throws Exception {
        setPrivateField("mTrailerPopupSettingsView", mTrailerPopupSettingsView);
        mVehicleSettingsDetailPresenter.onNotifyPopupAutoClose();
    }

    /**
     * @brief Method to test updateTrailerSurroundCameraData.
     */
    @Test
    public void test_updateTrailerSurroundCameraData() {
        mVehicleSettingsDetailPresenter.updateTrailerSurroundCameraData(22, 1);
    }

    /**
     * @brief Method to test startTimer.
     */
    @Test
    public void test_startTimer() throws Exception {
        mVehicleSettingsDetailPresenter.startTimer();
    }

    /**
     * @brief Method to test showKeysensePinEntryBlocked.
     */
    @Test
    public void test_showKeysensePinEntryBlocked() {
        mVehicleSettingsDetailPresenter.showKeysensePinEntryBlocked(1223);
    }

    /**
     * @brief Method to test checkKeysenseStatus.
     */
    @Test
    public void test_checkKeysenseStatus() {
        mVehicleSettingsDetailPresenter.checkKeysenseStatus(1223);
    }

    /**
     * @brief Method to test isOpenFromDeleteTireSettings.
     */
    @Test
    public void test_isOpenFromDeleteTireSettings()  {
        boolean result = mVehicleSettingsDetailPresenter.isOpenFromDeleteTireSettings();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test loadCurrentTrailerDetails.
     */
    @Test
    public void test_loadCurrentTrailerDetails()  {
        mVehicleSettingsDetailPresenter.loadCurrentTrailerDetails(2344);
    }

    /**
     * @brief Method to test loadCurrentTrailerDetails with not valid setting id.
     */
    @Test
    public void test_loadCurrentTrailerDetails_notValidSettingId()  {
        mVehicleSettingsDetailPresenter.loadCurrentTrailerDetails(-5);
    }

    /**
     * @brief Method to test loadCurrentTrailerDetails with VehicleSettingsDetailView null.
     */
    @Test
    public void test_loadCurrentTrailerDetails_vehicleSettingsDetailViewNull() throws Exception {
        setPrivateField("mVehicleSettingsDetailView", null);
        mVehicleSettingsDetailPresenter.loadCurrentTrailerDetails(564);
    }

    /**
     * @brief Method to test loadNumberOfAxlesTires.
     */
    @Test
    public void test_loadNumberOfAxlesTires()  {
        mVehicleSettingsDetailPresenter.loadNumberOfAxlesTires();
    }

    /**
     * @brief Method to test checkKeysenseStatus with keysense status not fail.
     */
    @Test
    public void test_checkKeysenseStatus_keysenseStatusNotFail() throws Exception {
        when(mVehicleSettingsDetailModel.getKeySenseStatus()).thenReturn(22);
        mVehicleSettingsDetailPresenter.checkKeysenseStatus(12);
    }

    /**
     * @brief Method to test loadAudioSettingsListItem.
     */
    @Test
    public void test_loadAudioSettingsListItem()  {
        mVehicleSettingsDetailPresenter.loadAudioSettingsListItem();
    }

    /**
     * @brief Method to test loadAudioSettingsListItem with AudioSettingsView null.
     */
    @Test
    public void test_loadAudioSettingsListItem_audioSettingsViewNull() throws Exception {
        setPrivateField("mAudioSettingsView", null);
        mVehicleSettingsDetailPresenter.loadAudioSettingsListItem();
    }

    /**
     * @brief Method to test addViewListener.
     */
    @Test
    public void test_addViewListener()  {
        ILicenseSettingView licenseSettingView = Mockito.mock(ILicenseSettingView.class);
        mVehicleSettingsDetailPresenter.addViewListener(licenseSettingView);
    }

    /**
     * @brief Method to test onSettingsPropertyChanged.
     */
    @Test
    public void test_onSettingsPropertyChanged() {
        for (int i = 0; i < 3014; i++) {
            when(mVehicleSettingsDetailModel.getActiveViewId()).thenReturn(i);
            mVehicleSettingsDetailPresenter.onSettingsPropertyChanged(mSettingsList, 1,
                    102);
        }
    }

    /**
     * @brief Method to test startKeysenseSettingsList with not valid kind.
     */
    @Test
    public void test_startKeysenseSettingsList_notValidKind() {
        mVehicleSettingsDetailPresenter.startKeysenseSettingsList(-5, 0);
    }

    /**
     * @brief Method to test updateTitle.
     */
    @Test
    public void test_updateTitle() {
        mVehicleSettingsDetailPresenter.updateTitle();
    }

    /**
     * @brief Method to test VehicleSettingsDetailPresenter constructor with
     * tirePressureSettingsView parameter.
     */
    @Test
    public void test_VehicleSettingsDetailPresenter() {
        ITirePressureSettingsView iTirePressureSettingsView
                = Mockito.mock(ITirePressureSettingsView.class);
        new VehicleSettingsDetailPresenter(iTirePressureSettingsView);
    }

    /**
     * @brief Method to test VehicleSettingsDetailPresenter constructor with
     * ITrailerTypeView parameter.
     */
    @Test
    public void test_VehicleSettingsDetailPresenter_paramterITrailerTypeView() {
        ITrailerTypeView iTrailerTypeView
                = Mockito.mock(ITrailerTypeView.class);
        new VehicleSettingsDetailPresenter(iTrailerTypeView);
    }

    /**
     * @brief Method to test VehicleSettingsDetailPresenter constructor with
     * VehicleSettingsDetailPresenter parameter.
     */
    @Test
    public void test_VehicleSettingsDetailPresenter_paramterITrailerPopupSettingsView() {
        ITrailerPopupSettingsView iTrailerPopupSettingsView
                = Mockito.mock(ITrailerPopupSettingsView.class);
        new VehicleSettingsDetailPresenter(iTrailerPopupSettingsView);
    }

    /**
     * @brief Method to test onSettingListItemChange.
     */
    @Test
    public void test_onSettingListItemChange() {
        int[] array= new int[5];
        settingListItem = PowerMockito.mock(SettingsListItem.class);
       settingListItem = new SettingsListItem(VsmServiceInterfaceConstants.Kind.LIGHTS,
                0,0,array, true);
                mVehicleSettingsDetailPresenter.onSettingListItemChange(settingListItem,
                settingListItem, settingListItem);
    }

    /**
     * @brief Method to test trailerSurroundCameraClicked.
     */
    @Test
    public void test_trailerSurroundCameraClicked() {
        mVehicleSettingsDetailPresenter.trailerSurroundCameraClicked(new SettingsListItem
                (VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS, 1, 0, null,
                        true));
    }

    /**
     * @brief Method to test onSettingsViewChanged with isChecked parameter.
     */
    @Test (expected = Exception.class)
    public void test_oonSettingsViewChanged_withBooleanisCheckedParameter() throws Exception {
        mVehicleSettingsDetailPresenter.onSettingsViewChanged(1,true);
    }
    @Test
    public void test_onSettingsViewChanged() throws Exception {
        ArrayList<SettingsListItem> settingDetailListItems = new ArrayList<>();
        settingDetailListItems.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
            1, 0, null, true));
        setPrivateField("mSettingDetailListItems", settingDetailListItems);
      mVehicleSettingsDetailPresenter.onSettingsViewChanged(1, 1);
    }




}

