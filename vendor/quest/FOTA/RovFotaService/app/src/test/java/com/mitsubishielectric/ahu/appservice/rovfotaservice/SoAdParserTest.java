package com.mitsubishielectric.ahu.appservice.rovfotaservice;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.soad.RovDisplayStatus;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.soad.RovWhatsNew;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.soad.SoAdMessage;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.soad.SoAdParser;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class SoAdParserTest {


    @Mock
    LogUtility logUtility;
    @Before
    public void setup() throws Exception{
        PowerMockito.mockStatic(LogUtility.class);
        Mockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID)).thenReturn(logUtility);

    }

    @Test
    public void parseRovDisplayStatusTest() {
        RovDisplayStatus rovDisplayStatus = (RovDisplayStatus) SoAdParser.parseUdpMessage(new byte[]{0x0, 0x0, 0x2, 0x0, 0x0,
                0x0, 0x0, 0x3, 0x11, 0x22, 0x33});
        // Test for rovDisplayStatus with progress=0x11, timeRemaining=0x22, completionTime=0x33
        assertEquals(0x11, rovDisplayStatus.getProgress());
        assertEquals(0x22, rovDisplayStatus.getTimeRemaining());
        assertEquals(0x33, rovDisplayStatus.getEstimatedCompletionTime());

        // Length (3) is less then data size (4). Considered as correct behavior.
        rovDisplayStatus = (RovDisplayStatus) SoAdParser.parseUdpMessage(new byte[]{0x0, 0x0, 0x2, 0x0, 0x0, 0x0, 0x0, 0x3,
                0x11, 0x22, 0x33, 0x44});
        // Check for rovDisplayStatus with progress=0x11, timeRemaining=0x22, completionTime=0x33
        assertEquals(0x11, rovDisplayStatus.getProgress());
        assertEquals(0x22, rovDisplayStatus.getTimeRemaining());
        assertEquals(0x33, rovDisplayStatus.getEstimatedCompletionTime());
    }

    @Test
    public void parseRovWhatsNewTest() {
        // Test for empty data withing FOTA_WhatsNew
        RovWhatsNew rovWhatsNew = (RovWhatsNew) SoAdParser.parseTcpMessage(new byte[]{0x0, 0x0, 0x2, 0x1, 0x0, 0x0, 0x0, 0x3,
                0x01, 0x0, 0x0});

        // Parse "12" string
        rovWhatsNew = (RovWhatsNew) SoAdParser.parseTcpMessage(new byte[]{0x0, 0x0, 0x2, 0x1, 0x0, 0x0, 0x0, 0x5, 0x01, 0x0,
                0x2, 0x31, 0x32});
        assertEquals("12", rovWhatsNew.getWhatsNewString());

        // Parse UTF-8 sequence 'Hello'
        rovWhatsNew = (RovWhatsNew) SoAdParser.parseTcpMessage(new byte[]{0x0, 0x0, 0x2, 0x1,
                0x0, 0x0, 0x0, (byte) 17,
                0x0, 0x0, 0x0, 0x01,
                0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, (byte) 5,
                (byte) 0x48, (byte) 0x65, (byte) 0x6c, (byte) 0x6c, (byte) 0x6f});

        // Parse UTF-16 sequence 'Hello'
        rovWhatsNew = (RovWhatsNew) SoAdParser.parseTcpMessage(new byte[]{0x0, 0x0, 0x2, 0x1, 0x0, 0x0, 0x0, 0x1F, 0x02, 0x0,
                0x1C, 0x04, 0x21, 0x04, 0x3b, 0x04, 0x30, 0x04});
    }

    @Test
    public void test_parseTcpMessageWithoutHeader() throws Exception{
        Charset cs= StandardCharsets.UTF_8;
        SoAdParser.parseTcpMessageWithoutHeader(new byte[]{0x0, 0x0},cs);
    }

    @Test
    public void test_getMessagePduId_if() throws Exception{
        SoAdParser.getMessagePduId(new byte[]{0x0, 0x0});
    }

    @Test
    public void test_getMessagePduId_else() throws Exception{
        SoAdParser.getMessagePduId(new byte[]{0x0, 0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0});
    }
}
