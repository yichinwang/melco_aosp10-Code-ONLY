/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

package com.mitsubishielectric.ahu.efw.firewall;

/**
 * Generates CSV files for Logdog.
 *
 * <p>To run from Android Studio you might need to add to the file .idea/gradle.xml to the section
 * '<GradleProjectSettings>', the line <option name="delegatedBuild" value="false" />
 *
 * <p>Use Android Studio to run this class. In order for JNI libs to be found add
 * "-Djava.library.path=../../../../../../out/host/linux-x86/lib64" to VM options in Run
 * Configuration.
 *
 * <p>liblogdogcommonjni should be available on that path
 */
public class FirewallLogMsgCsvGenerator {
    public static void main(String[] args) {
        FirewallLogMsg.init();
        FirewallLogMsg.dump();
        FirewallLogMsg.terminate();
    }
}
