/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.media;

public class AudioDeviceInfo {
    private String address;
    public static final int TYPE_USB_DEVICE = 11;
    public static final int TYPE_USB_HEADSET = 22;
    private boolean isSinkVal;

    AudioDeviceInfo(String address) {
        this.address = address;
    }

    public String getAddress() {
        return address;
    }

    public int[] getSampleRates() {
        return new int[1];
    }

    public int[] getChannelMasks() {
        return new int[1];
    }

    public int[] getEncodings() {
        return new int[1];
    }

    public int getType() {
        return 0;
    }

    public boolean isSink() { return isSinkVal; }
}
