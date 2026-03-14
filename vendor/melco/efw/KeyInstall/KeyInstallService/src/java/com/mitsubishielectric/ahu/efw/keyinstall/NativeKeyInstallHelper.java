/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.keyinstall;

/*
 * Class NativeKeyInstallHelper can be used by Key Master Wrapper services for access to key blobs
 */
final class NativeKeyInstallHelper {

    static {
        System.loadLibrary("nativekeyinstallhelper_jni");
    }

    /*
     * Get Key blob
     *
     * @param packageName - Key's requestor package name
     *
     * @return keyBlob    - Opaque, encrypted descriptor of the generated key,
     *                      which will generally contain a copy of the key material,
     *                      wrapped in a key unavailable outside secure hardware.
     */
    public static byte[] getKeyBlob(String packageName) {
        return nativeGetKeyBlob(packageName);
    }

    /*
     * Get installed keys status
     *
     * byte[0] - reserved
     * byte[1] - reserved
     * byte[2] - reserved
     * byte[3] - reserved
     * byte[4] - reserved
     * byte[5] - reserved
     * byte[6] - reserved
     * byte[7] - error code
     *
     * @return installed keys status
     */
    public static long getInstalledKeysStatus() {
        return nativeGetInstalledKeysStatus();
    }

    private static native long nativeGetInstalledKeysStatus();

    private static native byte[] nativeGetKeyBlob(String packageName);

    private NativeKeyInstallHelper() {}
}
