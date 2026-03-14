package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.messagequeue;

import static org.junit.experimental.results.ResultMatchers.isSuccessful;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.res.Configuration;
import android.os.LocaleList;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.SiriusxmFactoryResetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceHandler;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.model.ProfileData;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.model.ProfileSetting;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.profile.ProfileManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.Counter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.ArtistAndSongAlerts;
import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.Diagnostics;
import com.siriusxm.emma.generated.DisplayType;
import com.siriusxm.emma.generated.EmmaIvsmMessageType;
import com.siriusxm.emma.generated.IConversionService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.IvsmMsg;
import com.siriusxm.emma.generated.Presets;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceStatus;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.SupportConfig;
import com.siriusxm.emma.generated.UserNotification;
import com.siriusxm.emma.generated.V1UserSettings;
import com.siriusxm.emma.generated.VectorSportsFavoriteItem;

import junit.framework.TestCase;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.List;


/**
 * @brief Junit Test class for NotificationQueueManger.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({NotificationQueueManger.class,
        LogUtility.class, SiriusxmServiceManager.class,StringBuilder.class, ServiceUtil.class, SiriusxmCommonInfo.class})
@PowerMockListener(AnnotationEnabler.class)

public class NotificationQueueManagerTest<addMessageToQueue> extends TestCase {

    /**
     * Member variable for keeping the instance of Account
     */
    @InjectMocks
    private NotificationQueueManger mNotificationQueueManger;

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    @Mock
    private addMessageToQueue maddMessageToQueue;


    /**
     * @brief Method to set up the handler.
     */
    @Before
    public void setup() {

        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
        SiriusxmServiceManager mSiriusxmServiceManager = null;
        when(SiriusxmServiceManager.getInstance()).thenReturn(mSiriusxmServiceManager);
        SiriusxmCommonInfo siriusxmCommonInfo = null;
        when(SiriusxmCommonInfo.getInstance()).thenReturn(siriusxmCommonInfo);

    }

    @Test
    public void test_NotificationQueueManger() throws Exception {
        Whitebox.invokeMethod(mNotificationQueueManger, "NotificationQueueManger");
    }

    @Test
    public void test_addMessageToQueue() throws Exception {
        Whitebox.invokeMethod(mNotificationQueueManger, "addMessageToQueue");
    }

    @Test
    public void test_addAndShowMessage() throws Exception {
        UserNotification message = mock(UserNotification.class);
        mNotificationQueueManger.addAndShowMessage(message);
    }

    @Test
    public void test_showPendingMessageFromQueue() throws Exception {
        when(SiriusxmCommonInfo.getInstance()).thenReturn(mock(SiriusxmCommonInfo.class));
        when(SiriusxmCommonInfo.getInstance().getParkingStatus()).thenReturn(true);
        Whitebox.invokeMethod(mNotificationQueueManger, "showPendingMessageFromQueue");
    }


    @Test
    public void test_processMessage() throws Exception {
        QueueItem<UserNotification> queueItem = mock(QueueItem.class);
        Whitebox.invokeMethod(mNotificationQueueManger, "processMessage", queueItem);
    }

    @Test
    public void test_getItemAndRemove() throws Exception {
        mNotificationQueueManger.getItemAndRemove(1);
    }

    @Test
    public void test_dismissProcessingQueueMessages() throws Exception {
        Whitebox.invokeMethod(mNotificationQueueManger, "dismissProcessingQueueMessages");
    }

    @Test
    public void test_getQueueValue() throws Exception {
        mNotificationQueueManger.getQueueValue(1);
    }

    @Test
    public void test_setMessageInfo() throws Exception {
        Whitebox.invokeMethod(mNotificationQueueManger, "setMessageInfo");
    }

    @Test
    public void test_isIvsmMessage() throws InvocationTargetException {
        /*Whitebox.invokeMethod(mNotificationQueueManger, "isIvsmMessage");*/
        UserNotification message = PowerMockito.mock(UserNotification.class);
       // when(message.getIvsmMessageType()).thenReturn(mock(EmmaIvsmMessageType.class));
        when(message.getDisplayType()).thenReturn(mock(DisplayType.class));
        mNotificationQueueManger.isIvsmMessage(message);
//        IvsmMsg ivsmMsg = mock(IvsmMsg.class);
//        //when(message.getIvsmMessageType().get()).thenReturn(ivsmMsg);
//        verify(mNotificationQueueManger, times(1)).isIvsmMessage(message);
    }

    @Test
    public void test_getNotificationMessageType() throws Exception {
        UserNotification message = mock(UserNotification.class);
        Whitebox.invokeMethod(mNotificationQueueManger, "getNotificationMessageType", message);
    }

    @Test
    public void test_getInboxMessages() throws Exception {
        Whitebox.invokeMethod(mNotificationQueueManger, "getInboxMessages");
    }

    @Test
    public void test_getInboxMessageList() throws Exception {
        Whitebox.invokeMethod(mNotificationQueueManger, "getInboxMessageList");
    }

    @Test
    public void test_setInboxMessageList() throws Exception {
        List<String> getInboxMessageList = mock(List.class);
        mNotificationQueueManger.setInboxMessageList(getInboxMessageList);
    }

    @Test
    public void test_notifyAllInboxMessages() throws Exception {
        Whitebox.invokeMethod(mNotificationQueueManger, "notifyAllInboxMessages");
    }

    @Test
    public void test_getCallBackForUserMessageList() throws Exception {
        Counter counter = mock(Counter.class);
        List<UserMessageInfo> list = mock(List.class);
        Whitebox.invokeMethod(mNotificationQueueManger, "getCallBackForUserMessageList", counter, list);
    }

    @Test
    public void test_getCallBackForUserMessage() throws Exception {
        UserMessageInfo userMessageInfo = mock(UserMessageInfo.class);
        Whitebox.invokeMethod(mNotificationQueueManger, "getCallBackForUserMessage", userMessageInfo);
    }

    @Test
    public void test_setIconForType() throws Exception {
        UserMessageInfo userMessageInfo = mock(UserMessageInfo.class);
        Whitebox.invokeMethod(mNotificationQueueManger, "setIconForType", "uriString",1,userMessageInfo);
    }

    @Test
    public void test_setMessageIcons() throws Exception {
        UserNotification message = mock(UserNotification.class);
        AsyncResult<String> logoCallBack = mock(AsyncResult.class);
        Whitebox.invokeMethod(mNotificationQueueManger, "setMessageIcons",message,1,logoCallBack);
    }

    @Test
    public void test_getMessageRightIcon() throws Exception {
        UserNotification message = mock(UserNotification.class);
        AsyncResult<String> logoCallBack = mock(AsyncResult.class);
        Whitebox.invokeMethod(mNotificationQueueManger, "getMessageRightIcon",message,1,logoCallBack,1);
    }

    @Test
    public void test_getMessageLeftIcon() throws Exception {
        UserNotification message = mock(UserNotification.class);
        AsyncResult<String> logoCallBack = mock(AsyncResult.class);
        Whitebox.invokeMethod(mNotificationQueueManger, "getMessageLeftIcon",message,1,logoCallBack,1);
    }

    @Test
    public void test_getMessageIcon() throws Exception {
        Whitebox.invokeMethod(mNotificationQueueManger, "getMessageIcon");
    }

    @Test
    public void test_getBundle() throws Exception {
        Whitebox.invokeMethod(mNotificationQueueManger, "getMessageIcon");
    }





}