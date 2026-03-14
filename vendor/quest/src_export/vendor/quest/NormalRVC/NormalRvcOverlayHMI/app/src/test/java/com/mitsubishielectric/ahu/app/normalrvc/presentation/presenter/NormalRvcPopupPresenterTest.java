package com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.normalrvc.domain.model.INormalRvcPopupModel;
import com.mitsubishielectric.ahu.app.normalrvc.domain.model.NormalRvcPopupModel;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({PopupManager.class, ExtSrvManager.class,NormalRvcPopupPresenter.class,INormalRvcPopupPresenter.class, NormalRvcPopupModel.class})
public class NormalRvcPopupPresenterTest {

    /**
     * Instance of INormalRvcPopupPresenter.
     */
    @Mock
    NormalRvcPopupPresenter mNormalRvcPopupPresenter;
    /**
     * Instance of INormalRvcPopupModel.
     */
    @Mock
    INormalRvcPopupModel mPopupModel;
    /**
     * Instance of ExtPopupReqInfo.
     */
    @Mock
    private ExtPopupReqInfo mReqInfo;
    /**
     * Instance of Intent.
     */
    @Mock
    private final Context mContext = mock(Context.class);
    /**
     * Instance of ExtPopupNotificationListener.
     */
    @Mock
    private ExtPopupNotificationListener mPopupNotificationListener;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mNormalRvcPopupPresenter = (NormalRvcPopupPresenter) NormalRvcPopupPresenter.getInstance(mContext);
        Field field = mNormalRvcPopupPresenter.getClass().getDeclaredField("mPopupModel");
        field.setAccessible(true);
        field.set(mNormalRvcPopupPresenter, mPopupModel);
    }

    /**
     * @brief Test method used to show popup.
     */
    @Test
    public void test_ShowPopup() throws Exception {
        int result = mNormalRvcPopupPresenter.showPopup(mReqInfo, mPopupNotificationListener);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method used to dismiss popup.
     */
    @Test
    public void test_DismissPopup() throws Exception {
        boolean result = mNormalRvcPopupPresenter.dismissPopup(0);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test method used to register intent for popup.
     */
    @Test
    public void test_RegisterIntent() throws Exception {
        List<Intent> intentList = new ArrayList<>();
        intentList.add(Intent.getIntent(Intent.ACTION_DEFINE));
        mNormalRvcPopupPresenter.registerIntent(intentList, 0);
    }

    /**
     * @brief Test method used to getInstance for popup.
     */
    @Test
    public void test_getInstance() {
        NormalRvcPopupPresenter.getInstance(mContext);
    }
}
