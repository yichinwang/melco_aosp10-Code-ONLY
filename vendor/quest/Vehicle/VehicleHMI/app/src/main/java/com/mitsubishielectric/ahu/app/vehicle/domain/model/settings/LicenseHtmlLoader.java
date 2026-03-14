/**
 * @file LicenseHtmlLoader.java
 * @brief LicenseHtmlLoader is a loader which loads a license html file from default license xml files.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Abhilash
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import android.content.Context;
import android.os.AsyncTask;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

/**
 * LicenseHtmlLoader is a loader which loads a license html file from default license xml files.
 */
public class LicenseHtmlLoader extends AsyncTask<Void, Void, String> {

    /**
     * Variable to hold default license xml path.
     */
    private static final String[] DEFAULT_LICENSE_XML_PATHS = {
        "/system/etc/NOTICE.xml.gz",
        "/vendor/etc/NOTICE.xml.gz"};

    /**
     * Variable to hold task complete listener.
     */
    private VehicleSettingsDetailModel mOnCompleteTaskListener;

    /**
     * Variable to hold context.
     */
    private Context mContextRef;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * @brief Constructor of LicenseHtmlLoader class.
     */
    public LicenseHtmlLoader(Context context, VehicleSettingsDetailModel vehicleSettingsDetailModel) {
        mContextRef = context;
        mOnCompleteTaskListener = vehicleSettingsDetailModel;
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to generate XML files.
     */
    private String generateHtmlFromDefaultXmlFiles() {
        String output = null;
        final List<File> xmlFiles = getVaildXmlFiles();
        if (xmlFiles.isEmpty()) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NO_NOTICE_FILE_EXISTS);
        } else {
            generateHtmlString(xmlFiles);
            output = LicenseHtmlGeneratorFromXml.getHtml();
        }
        return output;
    }

    /**
     * @return xml files : List File.
     * @brief Method to validate XML files.
     */
    private List<File> getVaildXmlFiles() {
        final List<File> xmlFiles = new ArrayList();
        for (final String xmlPath : DEFAULT_LICENSE_XML_PATHS) {
            File file = new File(xmlPath);
            if (file.exists() && file.length() != 0) {
                xmlFiles.add(file);
            }
        }
        return xmlFiles;
    }

    /**
     * @return status : boolean.
     * @brief Method to generate Html string.
     */
    private boolean generateHtmlString(List<File> xmlFiles) {
        return LicenseHtmlGeneratorFromXml.generateHtml(xmlFiles);
    }

    /**
     * @return html result : string.
     * @brief Method to execute code in background.
     */
    @Override
    protected String doInBackground(Void[] voids) {
        StringBuilder htmlString = new StringBuilder();
        htmlString.append(generateHtmlFromDefaultXmlFiles());
        htmlString.append(readLicencesFromAssets());
        return htmlString.toString();
    }

    /**
     * @brief Method to execute code in after background operation.
     */
    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        mOnCompleteTaskListener.loadLicenseResult(result);
    }

    /**
     * @return result : string.
     * @brief Method to read license from assets folder.
     */

    protected String readLicencesFromAssets() {
        String result = "";
        InputStream istream = null;
        try {
            istream = mContextRef.getAssets().open("NOTICE.xml");

            DocumentBuilderFactory builderFactory = DocumentBuilderFactory.newInstance();

            try {
                builderFactory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                builderFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
                builderFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                builderFactory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                builderFactory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            } catch (ParserConfigurationException e) {
                //Always gets here
                TraceLog.exceptionLog("readLanguageSetFromXml IOException", e);
            }

            DocumentBuilder docBuilder = builderFactory.newDocumentBuilder();

            Document doc = docBuilder.parse(istream);
            StringBuilder value = new StringBuilder();
            NodeList nList = doc.getElementsByTagName("licenses");
            NodeList mSubList = nList.item(0).getChildNodes();
            for (int i = 0; i < mSubList.getLength(); i++) {
                if (mSubList.item(i).getFirstChild() != null) {
                    value.append(mSubList.item(i).getFirstChild().getNodeValue())
                            .append("\n");
                }
            }
            result = value.toString();
        } catch (IOException e) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, e);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_READ_FILE_EXCEPTION, e.getMessage());
        } catch (ParserConfigurationException | SAXException e) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, e);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_PARSE_FILE_EXCEPTION, e.getMessage());
        } finally {
            try {
                if (istream != null) {
                    istream.close();
                }
            } catch (IOException e) {
                TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, e);
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_READ_FILE_EXCEPTION, e.getMessage());
            }
        }
        return result;
    }
}
