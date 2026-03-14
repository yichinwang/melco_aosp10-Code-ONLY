package com.mitsubishielectric.ahu.app.normalrvc.presentation.view;



import static com.google.common.base.CharMatcher.any;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;

import com.mitsubishielectric.ahu.app.normalrvc.domain.model.NormalRvcPopupModel;
import com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter.INormalRvcPopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PopupManager.class, ScreenResolution.class})
public class CameraRvcPopupViewTest {


    CameraRvcPopupView cameraRvcPopupView;


    /**
     * mock variable to store object of Context.
     */
    @Mock
    private Context mContext;

    @Mock
    PopupManager popupManager;

    @Mock
    Intent intent;

    @Mock
    ScreenResolution screenResolution;

    @Mock
    INormalRvcPopupPresenter mPopupServicePresenter;


    @Before
    public void setUp(){
        MockitoAnnotations.openMocks(this);
        mockStatic(PopupManager.class);
        mockStatic(ScreenResolution.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(popupManager.createIntent()).thenReturn(intent);
        cameraRvcPopupView = new CameraRvcPopupView(mContext);

    }

    /**
     * @brief Method to test showPopup method.
     */
    @Test
    public void test_showPopup() throws Exception {
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        cameraRvcPopupView.showPopup(1);
    }
    /**
     * @brief Method to test showPopup method.
     */
    @Test
    public void test_showPopup_else() throws Exception {
        Whitebox.setInternalState(cameraRvcPopupView,"mContext", (Object[]) null);
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        cameraRvcPopupView.showPopup(1);
    }

    /**
     * @brief Method to test showRvcPopup method.
     */
    @Test
    public void test_showRvcPopup_if() throws Exception {
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        cameraRvcPopupView.showRvcPopup();
    }

    @Test
    public void test_showRvcPopup_else() throws Exception {
        Whitebox.setInternalState(cameraRvcPopupView,"mContext", (Object[]) null);
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        cameraRvcPopupView.showRvcPopup();
    }

    /**
     * @brief Method to test showTrailerSvcPopup method.
     */
    @Test
    public void test_showTrailerSvcPopup() throws Exception {
        when(screenResolution.getScreenSize()).thenReturn(NormalRvcAppServiceConstants.ScreenSize.EIGHT_POINT_FOUR);
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        cameraRvcPopupView.showTrailerSvcPopup();
    }

    /**
     * @brief Method to test dismissPopup method.
     */
    @Test
    public void test_dismissPopup() throws Exception {
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        cameraRvcPopupView.dismissPopup();
    }



}