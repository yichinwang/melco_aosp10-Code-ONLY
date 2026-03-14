package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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
import org.robolectric.RobolectricTestRunner;

import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class LicenseHtmlLoaderTest {

    /**
     * Instance of VehicleSettingsDetailModel
     */
    @Mock
    VehicleSettingsDetailModel mOnCompleteTaskListener;

    /**
     * Instance of Context
     */
    @Mock
    Context mContextRef;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Variable to hold file list.
     */
    @Mock
    List<File> fileList;

    /**
     * Instance of Executor
     */
    @Mock
    Executor mExecutor;

    /**
     * Instance of LicenseHtmlLoader
     */
    @Mock
    LicenseHtmlLoader mLicenseHtmlLoader;


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mLicenseHtmlLoader.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mLicenseHtmlLoader, value);
    }


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mLicenseHtmlLoader.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);

        mLicenseHtmlLoader=new LicenseHtmlLoader(mContextRef, mOnCompleteTaskListener);
    }

    /**
     * @brief Method to test generateHtmlFromDefaultXmlFiles() method.
     */
    @Test
    public void test_generateHtmlFromDefaultXmlFiles() throws Exception {
       Method method= setPrivateMethod("generateHtmlFromDefaultXmlFiles");
       method.invoke(mLicenseHtmlLoader);
    }

    /**
     * @brief Method to test getVaildXmlFiles() method.
     */
    @Test
    public void test_getVaildXmlFiles() throws Exception {
        Method method=  setPrivateMethod("getVaildXmlFiles");
        method.invoke(mLicenseHtmlLoader);
    }

    /**
     * @brief Method to test onPostExecute() method.
     */
    @Test
    public void test_onPostExecute() throws Exception {
        mLicenseHtmlLoader.onPostExecute("result");
    }

    /**
     * @brief Method to test readLicencesFromAssets() method.
     */
    @Test(expected = Exception.class)
    public void test_readLicencesFromAssets() throws Exception {
        setPrivateField("mContextRef",mContextRef);
        mLicenseHtmlLoader.readLicencesFromAssets();
    }

    /**
     * @brief Method to test doInBackground() method.
     */
    @Test
    public void test_doInBackground() throws Exception {
        setPrivateField("mContextRef",mContextRef);
        mLicenseHtmlLoader.doInBackground(new Void[]{});
    }

    /**
     * @brief Method to test generateHtmlString() method.
     */
    @Test
    public void test_generateHtmlString() throws Exception {
        List<File> xmlFiles = new ArrayList<>();
        setPrivateMethod("generateHtmlString", List.class)
                .invoke(mLicenseHtmlLoader,xmlFiles);
    }

}
