/**
 * @file        PersonalAccountManagerTest.java
 * @brief       This file contains the Junit test cases for PersonalAccountManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Radhika B S
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.ServiceConnection;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.projection.ProjectionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
//import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
//import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static junit.framework.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;

@RunWith(PowerMockRunner.class)
@PowerMockRunnerDelegate(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class,
        IPersonalAccountListenerService.Stub.class,
        PersonalAccountManager.class, PersonalAccountListener.class})
@Config(manifest = Config.NONE)
public class PersonalAccountManagerTest {

    /**
     * Variable for holding mock instance of context
     */
    @Mock
    Context mContext;

    /**
     * Variable store mock object of PersonalAccountManager
     */
    private PersonalAccountManager mPersonalAccountManager;

    /**
     * Instance of IPersonalAccountListenerService.Stub
     */
    @Mock
    IPersonalAccountListenerService.Stub mIPersonalAccountListenerService;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of LogUtility.
     */
    @Mock
    List<ShortcutData> mshortcutList;

    @Rule
    public PowerMockRule mPowerMockRule = new PowerMockRule();

    @Mock
    PersonalAccountListener mPersonalAccountListener;
    /**
     * Instance of ArgumentCaptor.
     */
    @Captor
    private ArgumentCaptor<List<ShortcutData>> mArgumentCaptor;

    /**
     * Variable to store the object of Runnable.
     */
    @Mock
    private Runnable mRetryAction;

    /**
     * @brief Method to set fields to private variables.
     * @param field  : field name to set.
     * @param object : object to set.
     * @throws NoSuchFieldException : NoSuchFieldException
     */
    private void setFields(String field, Object object) throws Exception {
        Field dataMember = ProjectionManager.class.getDeclaredField(field);
        dataMember.setAccessible(true);
        dataMember.set(mPersonalAccountManager, object);
    }

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PersonalAccountListener.class);
        PowerMockito.mockStatic(IPersonalAccountListenerService.Stub.class);
        PowerMockito.suppress(constructor(IPersonalAccountListenerService.Stub.class));
        PowerMockito.whenNew(PersonalAccountListener.class).withNoArguments().thenReturn(mPersonalAccountListener);
        mLogUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        ContentResolver contentResolver = mock(ContentResolver.class);
        when(mContext.getContentResolver()).thenReturn(contentResolver);
        MediaConfigManager mediaConfigManager = Mockito.mock(MediaConfigManager.class);
        //when(MediaConfigManager.getInstance()).thenReturn(mediaConfigManager);
        mPersonalAccountManager = PersonalAccountManager.getInstance();
        setReflectPrivateField("mMediaConfigManager").set(mPersonalAccountManager, mediaConfigManager);
        FieldSetter.setField(mPersonalAccountManager, PersonalAccountManager.class.getDeclaredField("mPersonalAccountListener"),
                mPersonalAccountListener);
        mPersonalAccountManager.init(mContext, mock(PersonalAccountManager.IPersonalAccListener.class));
    }

    /**
     * @brief Method for testing setFavorites method.
     */
    @Test
    public void test_setFavorites() throws Exception {
        int[] fav = {1, 2, 3};
        mPersonalAccountManager.setFavorites(fav);
    }

    /**
     * @brief Method for testing getFavorites method.
     */
    @Test
    public void test_getFavorites() {
        int[] fav = {1, 2, 3};
        mPersonalAccountManager.setFavorites(fav);
        mPersonalAccountManager.getFavorites(false);
        mPersonalAccountManager.getFavorites(true);
    }

    /**
     * @brief Method for testing setSourceItems method.
     */
    @Test
    public void test_setSourceItems() {
        int[] sourceItesms = {1, 2, 3};
        mPersonalAccountManager.setSourceItems(sourceItesms);
    }

    /**
     * @brief Method for testing setVolumeAdjustmentFeatures method.
     */
    @Test
    public void test_setVolumeAdjustmentFeatures() {
        for (int i = 0; i <= 5; i++) {
            mPersonalAccountManager.setVolumeAdjustmentFeatures(i, i);
        }
    }

    /**
     * @brief Method for testing getSourceItems method.
     */
    @Test
    public void test_getSourceItems() {
        int[] sourceItesms = {1, 2, 3};
        mPersonalAccountManager.setSourceItems(sourceItesms);
        mPersonalAccountManager.getSourceItems(false);
        mPersonalAccountManager.getSourceItems(true);
    }

    /**
     * @brief Method for testing setLastSource method.
     */
    @Test
    public void test_setLastSource() {
        int lastSource = 1;
        int result = mPersonalAccountManager.setLastSource(lastSource);
    }

    /**
     * @brief Method for testing getInstance method.
     */
    @Test
    public void test_getLastSource() {
        int result = mPersonalAccountManager.getLastSource();
    }


    /**
     * @brief Method for testing initSettings method.
     */
    @Test
    public void initSettings() {
        mPersonalAccountManager.initSettings();
    }

    /**
     * @brief Method for testing resetToDefault method.
     */
    @Test
    public void test_resetToDefault() {
        mPersonalAccountManager.resetToDefault();
    }

    /**
     * @brief Method for testing init method.
     */
    @Test
    public void init() {
        Context context = mock(Context.class);
        mPersonalAccountManager.init(context, null);
        Whitebox.setInternalState(mPersonalAccountManager, "mIPersonalAccountListenerService", mIPersonalAccountListenerService);
    }

    /**
     * @brief Method for testing getMediaSettingsValues method.
     */
    @Test
    public void test_getMediaSettingsValues() {
    }

    /**
     * @brief Method for testing setBalanceFadeValues method.
     */
    @Test
    public void test_setBalanceFadeValues() {
        int result = mPersonalAccountManager.setBalanceFadeValues(1, 1, 1.5f, 2.5f);
    }

    /**
     * @brief Method for testing setFadeValue method.
     */
    @Test
    public void test_setFadeValue() {
        int result = mPersonalAccountManager.setFadeValue(1);
    }

    /**
     * @brief Method for testing setBalancePixelPosition method.
     */
    @Test
    public void test_setBalancePixelPosition() {
        int result = mPersonalAccountManager.setBalancePixelPosition(1);
    }

    /**
     * @brief Method for testing setFadePixelPosition method.
     */
    @Test
    public void test_setFadePixelPosition() {
        int result = mPersonalAccountManager.setFadePixelPosition(1);
    }

    /**
     * @brief Method for testing setBalanceValue method.
     */
    @Test
    public void test_setBalanceValue() {
        int result = mPersonalAccountManager.setBalanceValue(1);
    }

    /**
     * @brief Method for testing setAutoPlay method.
     */
    @Test
    public void test_setAutoPlay() {
        int result = mPersonalAccountManager.setAutoPlay(1);
    }

    /**
     * @brief Method for testing setSurroundSound method.
     */
    @Test
    public void test_setSurroundSound() {
        int result = mPersonalAccountManager.setSurroundSound(1);
    }

    /**
     * @brief Method for testing setLastLoudnessValue method.
     */
    @Test
    public void test_setLastLoudnessValue() {
        int result = mPersonalAccountManager.setLastLoudnessValue(1);
    }

    /**
     * @brief Method for testing setSpeedAdjustedVolume method.
     */
    @Test
    public void test_setSpeedAdjustedVolume() {
        int result = mPersonalAccountManager.setSpeedAdjustedVolume(1);
    }

    /**
     * @brief Method for testing setLastBassValue method.
     */
    @Test
    public void test_setLastBassValue() {
        int result = mPersonalAccountManager.setLastBassValue(1);
    }

    /**
     * @brief Method for testing setLastMiddleValue method.
     */
    @Test
    public void test_setLastMiddleValue() {
        int result = mPersonalAccountManager.setLastMiddleValue(1);
    }

    /**
     * @brief Method for testing setLastTrebleValue method.
     */
    @Test
    public void test_setLastTrebleValue() {
        int result = mPersonalAccountManager.setLastTrebleValue(1);
    }

    /**
     * @brief Method for testing setLastAuxVolumeOffset method.
     */
    @Test
    public void test_setLastAuxVolumeOffset() {
        int result = mPersonalAccountManager.setLastAuxVolumeOffset(1);
    }

    /**
     * @brief Method to test retry Runnable action.
     */
    @Test
    public void testPaRunnableTimer() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        mPersonalAccountManager.checkIsPersonalAccountReady();
        mRetryAction = (Runnable) getField("mRetryAction");
        mRetryAction.run();
    }

    /**
     * @brief Method to set fields to private variables.
     * @param fieldName : field name to get.
     * @throws NoSuchFieldException,IllegalAccessException : NoSuchFieldException,IllegalAccessException
     */
    private Object getField(String fieldName) throws NoSuchFieldException, IllegalAccessException {
        return getField(mPersonalAccountManager, fieldName);
    }

    /**
     * @brief Method to set fields to private variables.
     * @param fieldName : field name to get.
     * @param object    : object.
     * @throws NoSuchFieldException,IllegalAccessException : NoSuchFieldException,IllegalAccessException
     */
    private Object getField(Object object, String fieldName) throws NoSuchFieldException, IllegalAccessException {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(object);
    }

    /**
     * @brief Test case for onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Field mServiceConnection = mPersonalAccountManager.getClass().getDeclaredField("mServiceConnection");
        mServiceConnection.setAccessible(true);
        Object obj = mServiceConnection.get(mPersonalAccountManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        onServiceConnected.invoke(obj, null, iBinder);
    }

    /**
     * @brief Test case for onServiceDisConnected method
     */
    @Test
    public void test_onServiceDisConnected() throws Exception {
        Field mServiceConnection = mPersonalAccountManager.getClass().getDeclaredField("mServiceConnection");
        mServiceConnection.setAccessible(true);
        Object obj = mServiceConnection.get(mPersonalAccountManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName);
    }

    /**
     * @brief Method for testing addShortcuts_on_empty method.
     */
    @Test
    public void test_addShortcuts_on_empty() throws Exception {
        String shortCutId = "46bc3c68-e2c5-4452-9636-58f290af2199";
        int sourceType = 1;
        String widgetSize = "H100_W50";
        PersonalAccountManager manager = Mockito.spy(mPersonalAccountManager);
        Whitebox.setInternalState(manager, "mAccountChangeStatus",
                PersonalAccountListenerConstants.OperationStatus.ACCOUNT_LOADED);
        manager.addShortCut(shortCutId, sourceType, widgetSize);
        verify(manager).setShortCut(mArgumentCaptor.capture());
        List<ShortcutData> shortcutData = mArgumentCaptor.getValue();
        ShortcutData shortcutDataItem = shortcutData.get(0);
        assertEquals(shortCutId, shortcutDataItem.getShortcutId());
        assertEquals(sourceType, shortcutDataItem.getSourceType());
    }

    /**
     * @brief Method for testing addShortcuts method.
     */
    @Test
    public void test_addShortcuts() throws Exception {
        String shortCutId = "46bc3c68-e2c5-4452-9636-58f290af2199";
        String shortCutId1 = "46bc3c68-e2c5-4452-9636-58f290af2198";
        int sourceType = 1;
        String widgetSize = "H100_W50";
        PersonalAccountManager manager = Mockito.spy(mPersonalAccountManager);
        ArrayList<ShortcutData> value = new ArrayList<>();
        value.add(new ShortcutData(2, shortCutId1, widgetSize));
        doReturn(value).when(manager).getShortcutList(false);
        manager.addShortCut(shortCutId, sourceType, widgetSize);
        verify(manager).setShortCut(mArgumentCaptor.capture());
        List<ShortcutData> shortcutData = mArgumentCaptor.getValue();
        ShortcutData shortcutDataItem = shortcutData.get(1);
        assertEquals(shortCutId, shortcutDataItem.getShortcutId());
        assertEquals(sourceType, shortcutDataItem.getSourceType());
    }

    /**
     * @brief Method for testing removeShortcuts method.
     */
    @Test
    public void test_removeShortcuts() throws Exception {
        String shortCutId = "46bc3c68-e2c5-4452-9636-58f290af2199";
        int sourceType = 1;
        String widgetSize = "H100_W50";
        PersonalAccountManager manager = Mockito.spy(mPersonalAccountManager);
        FieldSetter.setField(mPersonalAccountManager, PersonalAccountManager.class.getDeclaredField("mPersonalAccountListener"),
                mPersonalAccountListener);
        manager.init(mContext, mock(PersonalAccountManager.IPersonalAccListener.class));
        ArrayList<ShortcutData> value = new ArrayList<>();
        value.add(new ShortcutData(sourceType, shortCutId, widgetSize));
        doReturn(value).when(manager).getShortcutList(false);
        manager.addShortCut(shortCutId, sourceType, widgetSize);
        verify(manager).setShortCut(mArgumentCaptor.capture());
        List<ShortcutData> shortcutData = mArgumentCaptor.getValue();
        assertEquals(sourceType, shortcutData.get(0).getSourceType());
        manager.removeShortCut(shortCutId);
        List<ShortcutData> removedShortcut = mArgumentCaptor.getValue();
        assertEquals(0, removedShortcut.size());
    }

    /**
     * @brief Method for testing getShortcuts method.
     */
    @Test
    public void test_getShortcuts() {
        mshortcutList = new ArrayList<>();
        List<ShortcutData> list = mPersonalAccountManager.getShortcutList(false);
        Assert.assertEquals(mshortcutList.size(), list.size());
    }

    /**
     * @brief Method for testing the updateSourcesAndFavoritesBasedOnProxy method
     * @throws NoSuchFieldException
     * @throws NoSuchMethodException
     * @throws IllegalAccessException
     * @throws InvocationTargetException
     */
    @Test
    public void test_updateSourcesAndFavoritesBasedOnProxy() throws NoSuchFieldException, NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        MediaConfigManager mediaConfigManager = Mockito.mock(MediaConfigManager.class);
        String methodName = "updateSourcesAndFavoritesBasedOnProxy";
        Method method = setReflectPrivateMethod(methodName);
        VehicleConfig vehconfig = new VehicleConfig();
        Mockito.when(mediaConfigManager.getVehicleConfig()).thenReturn(vehconfig);
        setReflectPrivateField("mMediaConfigManager").set(mPersonalAccountManager, mediaConfigManager);
        if (method != null) {
            method.invoke(mPersonalAccountManager);
        }
    }

    /**
     * @brief Method for testing the updateSourcesAndFavoritesBasedOnDabPresence method
     */
    @Test
    public void test_updateSourcesAndFavoritesBasedOnDabPresence() {
        mPersonalAccountManager.updateSourcesAndFavoritesBasedOnDabPresence();
    }

    /**
     * @brief Method for testing the getSourceList method
     * @throws NoSuchMethodException
     * @throws IllegalAccessException
     * @throws InvocationTargetException
     */
    @Test
    public void test_getSourceList() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        Object requiredObj = null;
        String methodName = "getSourceList";
        int[] sourceArray = new int[]{2, 3, 4};
        requiredObj = setReflectPrivateMethod_withParam(methodName, int[].class).invoke(mPersonalAccountManager,
                sourceArray);
        List<Integer> sourceList = (List<Integer>) requiredObj;
        List<Integer> initialList = Arrays.stream(sourceArray).boxed().collect(Collectors.toList());
        assertEquals(initialList, sourceList);
    }

    /**
     * @brief Method to test setLastActiveCarLifeSource functionality.
     */
    @Test
    public void test_setLastActiveCarLifeSource() {
        mPersonalAccountManager.setLastActiveCarLifeSource(Constants.SourceType.USB1);
        ArgumentCaptor<String> selArgs = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<ContentValues> contentValues = ArgumentCaptor.forClass(ContentValues.class);
        ArgumentCaptor<Object> capture = ArgumentCaptor.forClass(Object.class);
        verify(mContext.getContentResolver())
                .update(any(Uri.class), contentValues.capture(),
                        selArgs.capture(), (String[]) capture.capture());
        ContentValues values = contentValues.getValue();
    }

    /**
     * @brief Method to test getLastActiveCarLifeSource functionality.
     */
    @Test
    public void test_getLastActiveCarLifeSource() throws JSONException {
        Cursor cursor = mock(Cursor.class);
        Uri any = Uri.parse(Constants.URL_PATH_MEDIA);
        when(mContext.getContentResolver().query(any, null,
                null, new String[]{Constants.LAST_CL_SOURCE}, null))
                .thenReturn(cursor);
        when(cursor.moveToFirst()).thenReturn(true);
        when(cursor.getColumnIndex(Constants
                .COLUMN_DATA_VALUE)).thenReturn(1);
        when(cursor.getString(1)).thenReturn("Test");
        mPersonalAccountManager.getLastActiveCarLifeSource();
    }

    /**
     * @brief Method for reflection of private method.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public Method setReflectPrivateMethod(String name) throws NoSuchMethodException {
        Method method = mPersonalAccountManager.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private method.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public Method setReflectPrivateMethod_withParam(String name, Class<?>... parameterTypes) throws NoSuchMethodException {
        Method method = mPersonalAccountManager.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mPersonalAccountManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method to test pa retry method.
     */
    @Test
    public void test_runPaRetry() throws Exception {
        try {
            Handler mKeyHandler = mock(Handler.class);
            setFields("mRetryAction", mRetryAction);
            IPersonalAccountListenerService personalAccountListenerService = mock(IPersonalAccountListenerService.class);
            Field fieldP = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountListenerService");
            FieldSetter.setField(mPersonalAccountManager, fieldP, personalAccountListenerService);
            when(personalAccountListenerService.isPersonalAccountInitialised()).thenReturn(true);
            mPersonalAccountManager.checkIsPersonalAccountReady();
            verify(mKeyHandler, atLeastOnce()).postDelayed((mRetryAction), 500);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "MediaService", e.getMessage());
        }
    }

    /**
     * @brief Method to test pa connected.
     */
    @Test
    public void test_runPaConnected() throws Exception {
        try {
            IPersonalAccountListenerService personalAccountListenerService = mock(IPersonalAccountListenerService.class);
            Field fieldP = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountListenerService");
            FieldSetter.setField(mPersonalAccountManager, fieldP, personalAccountListenerService);
            when(personalAccountListenerService.isPersonalAccountInitialised()).thenReturn(false);
            mPersonalAccountManager.checkIsPersonalAccountReady();
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "MediaService", e.getMessage());
        }
    }

    /**
     * @brief Method to test pa retry failed.
     */
    @Test
    public void test_runPaRetryFailed() throws Exception {
        try {
            Handler mKeyHandler = mock(Handler.class);
            IPersonalAccountListenerService personalAccountListenerService = mock(IPersonalAccountListenerService.class);
            Field fieldP = mPersonalAccountManager.getClass().getDeclaredField("mPersonalAccountListenerService");
            FieldSetter.setField(mPersonalAccountManager, fieldP, personalAccountListenerService);
            when(personalAccountListenerService.isPersonalAccountInitialised()).thenReturn(false);
            when(personalAccountListenerService).thenReturn(null);
            mPersonalAccountManager.checkIsPersonalAccountReady();
            verify(mKeyHandler, atLeastOnce()).removeCallbacksAndMessages(null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "MediaService", e.getMessage());
        }
    }

    /**
     * @brief Method to test updatePersonalAccountInfoChanging
     */
    @Test
    public void test_updatePersonalAccountInfoChanging() throws Exception {
        Whitebox.setInternalState(mPersonalAccountManager, "mContext", (Object) null);
        Whitebox.invokeMethod(mPersonalAccountManager, "updatePersonalAccountInfo", "", "");
        Whitebox.setInternalState(mPersonalAccountManager, "mContext", mContext);
        Whitebox.setInternalState(mPersonalAccountManager, "mAccountChangeStatus",
                PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING);
        ContentResolver contentResolver = mock(ContentResolver.class);
        when(mContext.getContentResolver()).thenReturn(contentResolver);
        when(contentResolver.update(any(), any(), any(), any())).thenReturn(1);
        Whitebox.invokeMethod(mPersonalAccountManager, "updatePersonalAccountInfo", "", "");
    }

    /**
     * @brief Method to test updatePersonalAccountInfoSwitching
     */
    @Test
    public void test_updatePersonalAccountInfoSwitching() throws Exception {
        Whitebox.setInternalState(mPersonalAccountManager, "mContext", (Object) null);
        Whitebox.invokeMethod(mPersonalAccountManager, "updatePersonalAccountInfo", "", "");
        Whitebox.setInternalState(mPersonalAccountManager, "mContext", mContext);
        Whitebox.setInternalState(mPersonalAccountManager, "mAccountChangeStatus",
                PersonalAccountListenerConstants.OperationStatus.ACCOUNT_SWITCHING);
        ContentResolver contentResolver = mock(ContentResolver.class);
        when(mContext.getContentResolver()).thenReturn(contentResolver);
        when(contentResolver.update(any(), any(), any(), any())).thenReturn(1);
        Whitebox.invokeMethod(mPersonalAccountManager, "updatePersonalAccountInfo", "", "");
    }

    /**
     * @brief Method to test updatePersonalAccountInfoNotChanging
     */
    @Test
    public void test_updatePersonalAccountInfoNotChanging() throws Exception {
        Whitebox.setInternalState(mPersonalAccountManager, "mContext", (Object) null);
        Whitebox.invokeMethod(mPersonalAccountManager, "updatePersonalAccountInfo", "", "");
        Whitebox.setInternalState(mPersonalAccountManager, "mContext", mContext);
        Whitebox.setInternalState(mPersonalAccountManager, "mAccountChangeStatus",
                PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED);
        ContentResolver contentResolver = mock(ContentResolver.class);
        when(mContext.getContentResolver()).thenReturn(contentResolver);
        when(contentResolver.update(any(), any(), any(), any())).thenReturn(1);
        Whitebox.invokeMethod(mPersonalAccountManager, "updatePersonalAccountInfo", "", "");
    }

    /**
     * @brief Method to test registerPaCallbacks
     */
    @Test
    public void test_registerPaCallbacks() throws Exception {
        Whitebox.setInternalState(mPersonalAccountManager, "mIPersonalAccountListenerService", mock(IPersonalAccountListenerService.class));
        Whitebox.setInternalState(mPersonalAccountManager, "mPersonalAccountListener", mock(PersonalAccountListener.class));
        mPersonalAccountManager.registerPaCallbacks();
    }

    /**
     * @brief Method to test registerPaCallbacks_catch
     */
    @Test
    public void test_registerPaCallbacks_catch() throws Exception {
        Whitebox.setInternalState(mPersonalAccountManager, "mIPersonalAccountListenerService", mIPersonalAccountListenerService);
        Whitebox.setInternalState(mPersonalAccountManager, "mPersonalAccountListener", mPersonalAccountListener);
        doThrow(RemoteException.class).when(mIPersonalAccountListenerService).registerCallBack(any());
        mPersonalAccountManager.registerPaCallbacks();
    }

    /**
     * @brief Method to test registerPaCallbacks else if
     */
    @Test
    public void test_registerPaCallbacks_else_if() throws Exception {
        Whitebox.setInternalState(mPersonalAccountManager, "mIPersonalAccountListenerService", (Object[]) null);
        mPersonalAccountManager.registerPaCallbacks();
    }

    /**
     * @brief Method to test unRegisterPaCallbacks
     */
    @Test
    public void test_unRegisterPaCallbacks() throws Exception {
        Whitebox.setInternalState(mPersonalAccountManager, "mPersonalAccountCloudDataManager", mock(PersonalAccountCloudDataManager.class));
        Whitebox.setInternalState(mPersonalAccountManager, "mPersonalAccountListener", mock(PersonalAccountListener.class));
        mPersonalAccountManager.unRegisterPaCallbacks();
    }

    /**
     * @brief Method to test unRegisterPaCallbacks else
     */
    @Test
    public void test_unRegisterPaCallbacks_else() throws Exception {
        Whitebox.setInternalState(mPersonalAccountManager, "mPersonalAccountCloudDataManager", (Object[]) null);
        mPersonalAccountManager.unRegisterPaCallbacks();
    }

    /**
     * @brief Method to test unregisterPaCallbacks_catch
     */
    @Test
    public void test_unregisterPaCallbacks_catch() throws Exception {
        Whitebox.setInternalState(mPersonalAccountManager, "mIPersonalAccountListenerService", mIPersonalAccountListenerService);
        Whitebox.setInternalState(mPersonalAccountManager, "mPersonalAccountListener", mPersonalAccountListener);
        doThrow(RemoteException.class).when(mIPersonalAccountListenerService).unregisterCallback(any());
        mPersonalAccountManager.unRegisterPaCallbacks();
    }

    /**
     * @brief Method for testing test_updateSourcesAndFavoritesBasedOnAlexaPresence method.
     */
    @Test
    public void test_updateSourcesAndFavoritesBasedOnAlexaPresence() throws Exception {
        mPersonalAccountManager.updateSourcesAndFavoritesBasedOnAlexaPresence();
    }

    /**
     * @brief Method for testing test_initProfileCache method.
     */
    @Test
    public void test_initProfileCache() throws Exception {
        mPersonalAccountManager.initProfileCache();
    }
}