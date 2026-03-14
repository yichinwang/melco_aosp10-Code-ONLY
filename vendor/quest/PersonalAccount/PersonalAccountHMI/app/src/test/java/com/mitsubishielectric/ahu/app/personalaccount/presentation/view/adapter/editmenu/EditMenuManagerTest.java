package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertNotNull;

@RunWith(PowerMockRunner.class)
@PrepareForTest({EditMenuManager.class})
public class EditMenuManagerTest {
    @Mock
    Context mContext;

    @Before
    public void setup(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.when(mContext.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_off)).thenReturn("Off");
        PowerMockito.when(mContext.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_small)).thenReturn("Small");
        PowerMockito.when(mContext.getString(hmi.common.resources.R.string.pa_action_dialog_popup_size_large)).thenReturn("Large");
    }

    @Test
    public void testGetEditItemList_Strada() throws Exception {
        assertNotNull(EditMenuManager.getEditItemList(PersonalAccountConstants.VehicleModel.STRADA,
                CommonControlConstants.ScreenSize.SEVEN_INCH, mContext, false));
    }

    @Test
    public void testGetEditItemList_GCherokee() throws Exception {
        assertNotNull(EditMenuManager.getEditItemList(PersonalAccountConstants.VehicleModel.G_CHEROKEE,
                CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR, mContext, false));
    }

    @Test
    public void testGetEditItemList_DC() throws Exception {
        assertNotNull(EditMenuManager.getEditItemList(PersonalAccountConstants.VehicleModel.DJ_D2,
                CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR, mContext, true));
    }


    @Test
    public void testGetEditItemList_Renegade() throws Exception {
        assertNotNull(EditMenuManager.getEditItemList(PersonalAccountConstants.VehicleModel.RENEGADE,
                CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR, mContext, false));
    }

    @Test
    public void testGetEditItemList_Renegade_7() throws Exception {
        assertNotNull(EditMenuManager.getEditItemList(PersonalAccountConstants.VehicleModel.RENEGADE,
                CommonControlConstants.ScreenSize.SEVEN_INCH, mContext, false));
    }

    @Test
    public void testGetEditItemList_Default() throws Exception {
        assertNotNull(EditMenuManager.getEditItemList(PersonalAccountConstants.VehicleModel.BEV,
                CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH, mContext, false));
    }

    @Test
    public void testGetEditItemList_Default_7() throws Exception {
        assertNotNull(EditMenuManager.getEditItemList(PersonalAccountConstants.VehicleModel.BEV,
                CommonControlConstants.ScreenSize.SEVEN_INCH, mContext, false));
    }

    @Test
    public void testGetEditItemList_Default_Other() throws Exception {
        assertNotNull(EditMenuManager.getEditItemList(PersonalAccountConstants.VehicleModel.BEV,
                CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR, mContext, false));
    }


}
