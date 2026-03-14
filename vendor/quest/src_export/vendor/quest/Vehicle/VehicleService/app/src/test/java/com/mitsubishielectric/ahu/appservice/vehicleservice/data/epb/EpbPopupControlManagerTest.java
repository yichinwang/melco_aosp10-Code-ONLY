package com.mitsubishielectric.ahu.appservice.vehicleservice.data.epb;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;

import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import static org.mockito.Mockito.*;
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({VsmServiceManager.class, PopupManager.class})
public class EpbPopupControlManagerTest {
    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();
    EpbPopupControlManager sEpbPopupControlManager;
    @Mock
    LogUtility mLoggerInstance;

    EpbPopupControlManager epbPopupControlManager;

    @Mock
    PopupManager popupManager;

    @Mock
    VsmServiceManager vsmServiceManager;
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);

        PowerMockito.mockStatic(VsmServiceManager.class);
        when(VsmServiceManager.getInstance()).thenReturn(vsmServiceManager);
        sEpbPopupControlManager=EpbPopupControlManager.getInstance();
    }

    @Test
    public void testGetInstance() throws Exception {

        EpbPopupControlManager result = EpbPopupControlManager.getInstance();

    }

    @Test
    public void testOnButtonSelected() throws Exception {
        for(int i=5;i<50;i++){
            try{
                sEpbPopupControlManager.onButtonSelected(i, 0, 0, 0);
            }
            catch (Exception ex){}
        }

        sEpbPopupControlManager.onButtonSelected(21, 1, 0, 0);
        sEpbPopupControlManager.onButtonSelected(21, 2, 0, 0);
    }
}