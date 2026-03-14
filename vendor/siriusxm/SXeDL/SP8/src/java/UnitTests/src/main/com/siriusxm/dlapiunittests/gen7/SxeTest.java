package com.siriusxm.dlapiunittests.gen7;

import com.sxm.sxedl.Sxe;
import com.sxm.sxedl.DlException;

public class SxeTest extends DlTestCase {

    /* Test setSdkConfig  */
    public void testSetSdkConfig() throws DlException {
        Sxe s = getSxe();
        assertNotNull("Null Sxe", s);
        Sxe.SdkConfig conf = new Sxe.SdkConfig();
        conf.playSeconds = 2;
        conf.MRefEnabled = true;
        conf.ConfirmationWaitTime = 3;
        conf.I2SControl = Sxe.SdkI2SControl.SXM_SDK_I2S_MASTER;

        conf.lang = Sxe.SdkLanguage.SXM_SDK_LANG_FRENCH;
        conf.unit = Sxe.SdkUnit.SXM_SDK_UNIT_METRIC;
        conf.ioman_profile_type = Sxe.IOManagerProfile.SXM_IOMANAGER_POWER_DOWN_PROFILE;
        conf.audioStartDebugFilter = 4;
        conf.SatIpWbmdTableControl = Sxe.SdkSatIpDecodeControl.SXM_SDK_DECODE_SAT_AND_IP_TABLES;
        conf.UARTBaudRate = Sxe.UARTBaudRateValues.SXM_LNK_BAUD_INDEX_115200;
        conf.wbmdDelayTime = 5;
        conf.SatIpWbmdTableControl = Sxe.SdkSatIpDecodeControl.SXM_SDK_DECODE_SAT_AND_IP_TABLES;
        conf.ReceiverClassControl = Sxe.SdkReceiverClassControl.SXM_SDK_RECEIVER_CLASS_B;
        Sxe.SXMError err = s.setSdkConfig(conf);
        assertEquals("Wrong error code", Sxe.SXMError.SXM_ERR_OK, err);
    }

    /* Test setSdkConfig with broken url. DlException expected */
    public void testSetSdkConfigBroken() throws DlException {
        Sxe s = getBrokenSxe();
        assertNotNull("Null Sxe", s);

        try {
            Sxe.SdkConfig conf = new Sxe.SdkConfig();
            s.setSdkConfig(conf);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }

    /* Test getSdkConfig  */
    public void testGetSdkConfig() throws DlException {
        Sxe s = getSxe();
        assertNotNull("Null Sxe", s);
        Sxe.SdkConfig conf = new Sxe.SdkConfig();

        Sxe.SXMError err = s.getSdkConfig(conf);
        assertEquals("Wrong error code", Sxe.SXMError.SXM_ERR_OK, err);

        assertEquals("Wrong playSeconds", 2, conf.playSeconds.intValue());
        assertEquals("Wrong MRefEnabled", true, conf.MRefEnabled.booleanValue());
        assertEquals("Wrong ConfirmationWaitTime", 3, conf.ConfirmationWaitTime.intValue());
        assertEquals("Wrong I2SControl", Sxe.SdkI2SControl.SXM_SDK_I2S_MASTER, conf.I2SControl);
        assertEquals("Wrong lang", Sxe.SdkLanguage.SXM_SDK_LANG_FRENCH, conf.lang);
        assertEquals("Wrong unit", Sxe.SdkUnit.SXM_SDK_UNIT_METRIC, conf.unit);
        assertEquals("Wrong ioman_profile_type", Sxe.IOManagerProfile.SXM_IOMANAGER_POWER_DOWN_PROFILE, conf.ioman_profile_type);
        assertEquals("Wrong audioStartDebugFilter", 4, conf.audioStartDebugFilter.intValue());
        assertEquals("Wrong SatIpWbmdTableControl", Sxe.SdkSatIpDecodeControl.SXM_SDK_DECODE_SAT_AND_IP_TABLES, conf.SatIpWbmdTableControl);
        assertEquals("Wrong UARTBaudRateValues", Sxe.UARTBaudRateValues.SXM_LNK_BAUD_INDEX_115200, conf.UARTBaudRate);
        assertEquals("Wrong wbmdDelayTime", 5, conf.wbmdDelayTime.intValue());
        assertEquals("Wrong SatIpWbmdTableControl", Sxe.SdkSatIpDecodeControl.SXM_SDK_DECODE_SAT_AND_IP_TABLES, conf.SatIpWbmdTableControl);
        assertEquals("Wrong ReceiverClassControl", Sxe.SdkReceiverClassControl.SXM_SDK_RECEIVER_CLASS_B, conf.ReceiverClassControl);
    }

    /* Test getSdkConfig with broken url. DlException expected */
    public void testGetSdkConfigBroken() throws DlException {
        Sxe s = getBrokenSxe();
        assertNotNull("Null Sxe", s);

        try {
            Sxe.SdkConfig conf = new Sxe.SdkConfig();
            s.getSdkConfig(conf);
            fail("Missing exception");
        } catch (DlException e) {
        }
    }
}
