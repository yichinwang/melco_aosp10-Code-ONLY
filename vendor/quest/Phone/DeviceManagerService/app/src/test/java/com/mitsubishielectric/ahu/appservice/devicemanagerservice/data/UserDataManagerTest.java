/**
 * @author Reshma C R
 * @version 1.0
 * @brief This class is for JUNIT testcases of device service when bootUp event is recieved.
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/*
 *@brief   This class is for JUNIT testcases of  UserDataManager.
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest(UserDb.class)
public class UserDataManagerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Instance of UserDataManager
     */
    private UserDataManager userDataManager;

    /**
     * Application context instance
     */
    @Mock
    private Context context;

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Instance of UserDb
     */
    private UserDb mUserDb;

    /**
     * @brief This method will run to initialise the member variables before running test
     */
   @Before
    public void setUp(){
       MockitoAnnotations.initMocks(this);
       suppress(constructor(UserDb.class));
       userDataManager = new UserDataManager(context);
       mUserDb = UserDb.getInstance(context);

       try {
           Field field1= userDataManager.getClass().getDeclaredField("mLogUtility");
           Field field2= userDataManager.getClass().getDeclaredField("mUserDb");
           field1.setAccessible(true);
           field2.setAccessible(true);
           field1.set(userDataManager,mLogUtility);
           field2.set(userDataManager,mUserDb);
       } catch (NoSuchFieldException | IllegalAccessException e) {
           e.printStackTrace();
       }
      }

    /**
     * @brief test case for addDevice()
     */
    @Test
    public void test_addDevice() {
        PowerMockito.suppress(methodsDeclaredIn(UserDb.class));
        userDataManager.addDevice("ABC");
    }

    /**
     * @brief test case for delete()
     */
    @Test
    public void test_delete(){
       userDataManager.closeDb();
    }

}