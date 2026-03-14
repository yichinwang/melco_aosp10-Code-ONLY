package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.xmlpull.v1.XmlPullParser;

import java.io.File;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RunWith(PowerMockRunner.class)
public class LicenseHtmlGeneratorFromXmlTest {

    List<File> mXmlFiles;
    @Mock
    Map<String, String> mFileNameToContentIdMap;
    @Mock
    Map<String, String> mContentIdToFileContentMap;

    @Mock
    LicenseHtmlGeneratorFromXml mLicenseHtmlGeneratorFromXml;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mXmlFiles=new ArrayList<>();
         LicenseHtmlGeneratorFromXml.generateHtml(mXmlFiles);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mLicenseHtmlGeneratorFromXml.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }


    @Test
    public void testGenerateHtml() throws Exception {

        try {
            LicenseHtmlGeneratorFromXml.generateHtml(Arrays.<File>asList(new File(getClass().getResource("/com/mitsubishielectric/ahu/app/vehicle/domain/model/settings/PleaseReplaceMeWithTestFile.txt").getFile())));

        }
        catch (Exception ex){

        }

    }

    @Test
    public void testGenerateHtml2() throws Exception {
        LicenseHtmlGeneratorFromXml.generateHtml(mFileNameToContentIdMap,mContentIdToFileContentMap);
    }

    @Test
    public void testGetHtml() throws Exception {
        String result = LicenseHtmlGeneratorFromXml.getHtml();

    }

    @Test
    public void testunescapeXml() throws Exception {
//        LicenseHtmlGeneratorFromXml.unescapeXml("<Parent><Child></Child></Parent>");

    }

    @Test
    public void testParse() throws Exception {
        try {
            LicenseHtmlGeneratorFromXml.parse(null, new HashMap<String, String>() {{
                put("String", "String");
            }}, new HashMap<String, String>() {{
                put("String", "String");
            }});
        }
        catch (Exception ex){

        }

    }

    /**
     * @brief Method to test buildBuiltinXmlEntityMap() method.
     */
    @Test
    public void test_buildBuiltinXmlEntityMap() throws Exception {
      setPrivateMethod("buildBuiltinXmlEntityMap")
              .invoke(mLicenseHtmlGeneratorFromXml);
    }

    /**
     * @brief Method to test unescapeXml() method.
     */
    @Test
    public void test_unescapeXml() throws Exception {
        setPrivateMethod("unescapeXml", String.class)
                .invoke(mLicenseHtmlGeneratorFromXml, "xml");
    }

    /**
     * @brief Method to test parse() method.
     */
    @Test
    public void test_parse() throws Exception {
        File xmlFile = Mockito.mock(File.class);
        setPrivateMethod("parse", File.class)
                .invoke(mLicenseHtmlGeneratorFromXml, xmlFile);
    }

    /**
     * @brief Method to test readText() method.
     */
    @Test
    public void test_readText() throws Exception {
        XmlPullParser xmlPullParser = Mockito.mock(XmlPullParser.class);
        setPrivateMethod("readText", XmlPullParser.class)
                .invoke(mLicenseHtmlGeneratorFromXml, xmlPullParser);
    }
}

