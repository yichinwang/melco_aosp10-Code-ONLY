/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.net.wifi;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.BackupUtils;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.BitSet;

public class WifiConfiguration implements Parcelable {
    public static final int AP_BAND_2GHZ = 0;
    public static final int AP_BAND_5GHZ = 1;

    public int apChannel = 0;
    public String preSharedKey;
    public String SSID;
    public BitSet allowedKeyManagement;
    public BitSet allowedAuthAlgorithms;
    public BitSet allowedPairwiseCiphers;

    public int apBand = 0;

    public WifiConfiguration(WifiConfiguration base) {
        this();
    }

    public WifiConfiguration() {
        allowedKeyManagement = new BitSet();
        allowedAuthAlgorithms = new BitSet();
        allowedPairwiseCiphers = new BitSet();
    }

    public static WifiConfiguration getWifiConfigFromBackup(DataInputStream in)
            throws IOException, BackupUtils.BadVersionException {
        WifiConfiguration config = new WifiConfiguration();
        int version = in.readInt();
        if (version >= 1 && version <= 2) {
            if (version == 1) {
                return null;
            } else {
                config.SSID = BackupUtils.readString(in);
                config.apBand = in.readInt();
                config.apChannel = in.readInt();
                config.preSharedKey = BackupUtils.readString(in);
                config.allowedKeyManagement.set(in.readInt());
                return config;
            }
        } else {
            throw new BackupUtils.BadVersionException("Unknown Backup Serialization Version");
        }
    }

    public byte[] getBytesForBackup() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(baos);
        out.writeInt(2);
        BackupUtils.writeString(out, this.SSID);
        out.writeInt(this.apBand);
        out.writeInt(this.apChannel);
        BackupUtils.writeString(out, this.preSharedKey);
        out.writeInt(this.getAuthType());
        return baos.toByteArray();
    }

    public int getAuthType() {
        if (this.allowedKeyManagement.cardinality() > 1) {
            throw new IllegalStateException("More than one auth type set");
        } else if (this.allowedKeyManagement.get(1)) {
            return 1;
        } else if (this.allowedKeyManagement.get(4)) {
            return 4;
        } else if (this.allowedKeyManagement.get(2)) {
            return 2;
        } else {
            return this.allowedKeyManagement.get(3) ? 3 : 0;
        }
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {}

    public static class KeyMgmt {
        public static final int NONE = 0;
        public static final int WPA_PSK = 1;
        public static final int WPA_EAP = 2;
        public static final int IEEE8021X = 3;
        public static final int WPA2_PSK = 4;
        public static final int OSEN = 5;
        public static final int FT_PSK = 6;
        public static final int FT_EAP = 7;
        public static final int SAE = 8;
        public static final int OWE = 9;
        public static final int SUITE_B_192 = 10;
        public static final int WPA_PSK_SHA256 = 11;
        public static final int WPA_EAP_SHA256 = 12;
        public static final String varName = "key_mgmt";
        public static final String[] strings =
                new String[] {
                    "NONE",
                    "WPA_PSK",
                    "WPA_EAP",
                    "IEEE8021X",
                    "WPA2_PSK",
                    "OSEN",
                    "FT_PSK",
                    "FT_EAP",
                    "SAE",
                    "OWE",
                    "SUITE_B_192",
                    "WPA_PSK_SHA256",
                    "WPA_EAP_SHA256"
                };

        private KeyMgmt() {}
    }

    public static class PairwiseCipher {
        public static final int NONE = 0;
        public static final int TKIP = 1;
        public static final int CCMP = 2;
        public static final String varName = "pairwise";
        public static final String[] strings = new String[] {"NONE", "TKIP", "CCMP"};

        private PairwiseCipher() {}
    }

    public static class AuthAlgorithm {
        public static final int OPEN = 0;
        public static final int SHARED = 1;
        public static final int LEAP = 2;
        public static final String varName = "auth_alg";
        public static final String[] strings = new String[] {"OPEN", "SHARED", "LEAP"};

        private AuthAlgorithm() {}
    }
}
