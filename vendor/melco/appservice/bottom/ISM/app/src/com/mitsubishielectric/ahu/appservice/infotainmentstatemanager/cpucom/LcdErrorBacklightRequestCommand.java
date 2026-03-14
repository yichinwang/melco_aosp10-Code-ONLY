package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

public class LcdErrorBacklightRequestCommand extends BacklightControlRequestCommand {
    private static byte BACKLIGHT_FORCED_OFF = 0x01;
    private static byte REASON_LCD_ERROR = 0x03;

    public LcdErrorBacklightRequestCommand() {
        data = new byte[2];
        data[0] = BACKLIGHT_FORCED_OFF;
        data[1] = REASON_LCD_ERROR;
    }
}
