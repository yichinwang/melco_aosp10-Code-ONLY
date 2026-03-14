/**
 * @file HiddenAbcJumpManagerTest.java
 * @brief Test class for HiddenAbcJumpManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.phone.common;

import android.app.PendingIntent;
import android.text.BidiFormatter;

import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.PhoneMenuBarSupport;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceSettingsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.RecentsModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DriverDistractionLockPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.PhoneBookDownloadCompleteHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IHiddenAbcJumpListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PhoneBaseModel.class, PopupServiceModel.class, DeviceDetailsPresenter.class, ProjectionDetailsPresenter.class, DriverDistractionPresenter.class,
        PhoneFragmentPresenter.class, DeviceSettingsModel.class, PhoneBookModel.class, DeviceSettingsPresenter.class, DeviceDetailsModel.class, RecentsModel.class,
        PhoneUtilities.class,PhoneBookModel.class, PhoneBookPresenter.class, PhoneBookModel.class,CallDetailsPresenter.class, PopupManager.class, IPopupServicePresenter.class, PhoneMenuBarSupport.class, PhoneBookDownloadCompleteHandler.PhoneBookDownloadCompletePopupReceiver.class, ScreenResolution.class, PendingIntent.class, PopupServicePresenter.class, BidiFormatter.class, DriverDistractionLockPopupHandler.class})

public class HiddenAbcJumpManagerTest extends TestCase {
    @Mock
    HiddenAbcJumpManager hiddenAbcJumpManager;

    @Mock
    IHiddenAbcJumpListener iHiddenAbcJumpListener;

    @Mock
    IPhoneBookPresenter phoneBookPresenter;

    @Mock
    IPhoneBookModel phoneBookModel;

    List<AbcSectionIndex> mAbcSectionIndexList = new ArrayList<>();

    private void setPrivateField(String field, Object value) throws Exception {
        Field classField = hiddenAbcJumpManager.getClass().getDeclaredField(field);
        classField.setAccessible(true);
        classField.set(hiddenAbcJumpManager, value);
    }

    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(PhoneBookPresenter.class);
        PowerMockito.mockStatic(PhoneBookModel.class);
        PowerMockito.mockStatic(PhoneUtilities.class);
        when(PhoneBookPresenter.getInstance()).thenReturn(phoneBookPresenter);
        when(phoneBookPresenter.getCountryCode()).thenReturn(1);
        hiddenAbcJumpManager = new HiddenAbcJumpManager(iHiddenAbcJumpListener);
    }


    @Test
    public void test_isHiddenAbcJumpAvailable() throws Exception {
        mAbcSectionIndexList.add(mock(AbcSectionIndex.class));
        setPrivateField("mAbcSectionIndexList",mAbcSectionIndexList);
        when(PhoneBookPresenter.getInstance()).thenReturn(phoneBookPresenter);
        when(phoneBookPresenter.getCountryCode()).thenReturn(1);
        setPrivateField("mPhoneBookPresenter",phoneBookPresenter);
        hiddenAbcJumpManager.isHiddenAbcJumpAvailable(1, "test", 41);
    }

    @Test
    public void test_isNeedToEnableAbcJumpMode_1() throws Exception{
        List<AbcSectionIndex> abcSectionIndexList = new ArrayList<>();
        abcSectionIndexList.add(mock(AbcSectionIndex.class));
        when(phoneBookPresenter.getAbcSectionIndex(anyString())).thenReturn(abcSectionIndexList);
        hiddenAbcJumpManager.isNeedToEnableAbcJumpMode(1,true,"test",1);
    }

    @Test
    public void test_isNeedToEnableAbcJumpMode_2() throws Exception{
        List<AbcSectionIndex> abcSectionIndexList = new ArrayList<>();
        abcSectionIndexList.add(mock(AbcSectionIndex.class));
        when(phoneBookPresenter.getAbcSectionIndex(anyString())).thenReturn(abcSectionIndexList);
        hiddenAbcJumpManager.isNeedToEnableAbcJumpMode(1,false,"test",1);
    }

    @Test
    public void test_getHiddenAbcJumpIndex_1() throws Exception{
        HiddenAbcJumpManager hiddenAbcJumpManager_spy = spy(hiddenAbcJumpManager);
        List<AbcSectionIndex> abcSectionIndexList = new ArrayList<>();
        abcSectionIndexList.add(mock(AbcSectionIndex.class));
        when(phoneBookPresenter.getAbcSectionIndex(anyString())).thenReturn(abcSectionIndexList);
        RecyclerView.Adapter adapter = mock(RecyclerView.Adapter.class);
        when(PhoneUtilities.getSectionName(anyInt(),any())).thenReturn("test");
        hiddenAbcJumpManager.getHiddenAbcJumpIndex(false,1,"test",1,0,adapter);
    }

    @Test
    public void test_getHiddenAbcJumpIndex_2() throws Exception{
        List<AbcSectionIndex> abcSectionIndexList = new ArrayList<>();
        abcSectionIndexList.add(mock(AbcSectionIndex.class));
        when(phoneBookPresenter.getAbcSectionIndex(anyString())).thenReturn(abcSectionIndexList);
        RecyclerView.Adapter adapter = mock(RecyclerView.Adapter.class);
        when(PhoneUtilities.getSectionName(anyInt(),any())).thenReturn("test");
        hiddenAbcJumpManager.getHiddenAbcJumpIndex(true,1,"test",1,0,adapter);
    }

    @Test
    public void test_getAbcJumpModeAppliedStepSize_1() throws Exception{
        List<AbcSectionIndex> abcSectionIndexList = new ArrayList<>();
        abcSectionIndexList.add(mock(AbcSectionIndex.class));
        abcSectionIndexList.add(mock(AbcSectionIndex.class));
        when(phoneBookPresenter.getAbcSectionIndex(anyString())).thenReturn(abcSectionIndexList);
        hiddenAbcJumpManager.getAbcJumpModeAppliedStepSize(10,true,"test",0,1);
    }
    @Test
    public void test_getAbcJumpModeAppliedStepSize_2() throws Exception{
        List<AbcSectionIndex> abcSectionIndexList = new ArrayList<>();
        abcSectionIndexList.add(mock(AbcSectionIndex.class));
        abcSectionIndexList.add(mock(AbcSectionIndex.class));
        when(phoneBookPresenter.getAbcSectionIndex(anyString())).thenReturn(abcSectionIndexList);
        hiddenAbcJumpManager.getAbcJumpModeAppliedStepSize(10,false,"test",0,1);
    }

    @Test
    public void test_getHiddenAbcJumpStatus() throws Exception{
        hiddenAbcJumpManager.getHiddenAbcJumpStatus();
    }

    @Test
    public void test_findNextIndexFromIndexList_1() throws Exception{
        List<AbcSectionIndex> abcSectionIndexList = new ArrayList<>();
        AbcSectionIndex abcSectionIndex = new AbcSectionIndex("s",1);
        abcSectionIndex.setCharacter("test");


        abcSectionIndexList.add(abcSectionIndex);
        RecyclerView.Adapter adapter = mock(RecyclerView.Adapter.class);
        when(PhoneUtilities.getSectionName(anyInt(),any())).thenReturn("test");
        when(phoneBookPresenter.getAbcSectionIndex(anyString())).thenReturn(abcSectionIndexList);
        setPrivateField("mAbcSectionIndexList",abcSectionIndexList);
        Method method = hiddenAbcJumpManager.getClass().getDeclaredMethod("findNextIndexFromIndexList", boolean.class, int.class, int.class, int.class, RecyclerView.Adapter.class);
        method.setAccessible(true);
        method.invoke(hiddenAbcJumpManager,true,1,1,1,adapter);
    }
    @Test
    public void test_findNextIndexFromIndexList_2() throws Exception{
        List<AbcSectionIndex> abcSectionIndexList = new ArrayList<>();
        AbcSectionIndex abcSectionIndex = new AbcSectionIndex("s",1);
        abcSectionIndex.setCharacter("test");


        abcSectionIndexList.add(abcSectionIndex);
        RecyclerView.Adapter adapter = mock(RecyclerView.Adapter.class);
        when(PhoneUtilities.getSectionName(anyInt(),any())).thenReturn("test");
        when(phoneBookPresenter.getAbcSectionIndex(anyString())).thenReturn(abcSectionIndexList);
        setPrivateField("mAbcSectionIndexList",abcSectionIndexList);
        Method method = hiddenAbcJumpManager.getClass().getDeclaredMethod("findNextIndexFromIndexList", boolean.class, int.class, int.class, int.class, RecyclerView.Adapter.class);
        method.setAccessible(true);
        method.invoke(hiddenAbcJumpManager,false,1,1,1,adapter);
    }

    @Test
    public void test_findNextIndexFromIndexList_3() throws Exception{
        List<AbcSectionIndex> abcSectionIndexList = new ArrayList<>();
        AbcSectionIndex abcSectionIndex = new AbcSectionIndex("s",1);
        abcSectionIndex.setCharacter("test");
        abcSectionIndexList.add(abcSectionIndex);
        RecyclerView.Adapter adapter = mock(RecyclerView.Adapter.class);
        when(PhoneUtilities.getSectionName(anyInt(),any())).thenReturn("");
        when(phoneBookPresenter.getAbcSectionIndex(anyString())).thenReturn(abcSectionIndexList);
        setPrivateField("mAbcSectionIndexList",abcSectionIndexList);
        Method method = hiddenAbcJumpManager.getClass().getDeclaredMethod("findNextIndexFromIndexList", boolean.class, int.class, int.class, int.class, RecyclerView.Adapter.class);
        method.setAccessible(true);
        method.invoke(hiddenAbcJumpManager,false,1,1,1,adapter);
    }

    @Test
    public void test_findNextIndexForScrollUp() throws Exception{
        RecyclerView.Adapter adapter = mock(RecyclerView.Adapter.class);
        List<AbcSectionIndex> abcSectionIndexList = new ArrayList<>();
        setPrivateField("mAbcSectionIndexList",abcSectionIndexList);
        AbcSectionIndex abcSectionIndex = new AbcSectionIndex("s",1);
        abcSectionIndex.setCharacter("test");
        abcSectionIndexList.add(abcSectionIndex);
        when(PhoneUtilities.getSectionName(anyInt(),any())).thenReturn("test");
        when(PhoneUtilities.getSectionName(5,adapter)).thenReturn("t");

        Method method = hiddenAbcJumpManager.getClass().getDeclaredMethod("findNextIndexForScrollUp", int.class, int.class, int.class, int.class, RecyclerView.Adapter.class);
        method.setAccessible(true);
        method.invoke(hiddenAbcJumpManager,1,5,1,1,adapter);
    }
}