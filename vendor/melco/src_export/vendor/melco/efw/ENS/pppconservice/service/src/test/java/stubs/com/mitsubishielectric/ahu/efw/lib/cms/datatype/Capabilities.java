// package com.mitsubishielectric.ahu.efw.lib.cms.datatype;
//
// import android.os.Parcel;
// import android.os.Parcelable;
// import android.os.Parcelable.Creator;
// import android.support.annotation.NonNull;
// import java.lang.annotation.Documented;
// import java.lang.annotation.Retention;
// import java.lang.annotation.RetentionPolicy;
// import java.util.ArrayList;
// import java.util.HashSet;
// import java.util.Iterator;
// import java.util.Objects;
// import java.util.Set;
//
// public class Capabilities implements Iterable<String>, Parcelable {
//    public static final Creator<Capabilities> CREATOR = new Capabilities.CapabilitiesCreator();
//    public static final String CAP_DVM_CARPLAY = "dvm.cp";
//    public static final String CAP_DVM_WIFI_CARPLAY = "dvm.wlcp";
//    public static final String CAP_DVM_ANDROIDAUTO = "dvm.aa";
//    public static final String CAP_DVM_WIFI_ANDROIDAUTO = "dvm.wlaa";
//    public static final String CAP_DVM_CARLIFE = "dvm.cl";
//    public static final String CAP_DVM_WIFI_CARLIFE = "dvm.wlcl";
//    public static final String CAP_AUDIO_IPOD = "aud.ipod";
//    public static final String CAP_AUDIO_MTP = "aud.mtp";
//    public static final String CAP_AUDIO_A2DP = "aud.a2dp";
//    public static final String CAP_BT_PBAP = "bt.pbap";
//    public static final String CAP_AUDIO_USBMEM = "aud.usbmem";
//    public static final String CAP_PHONE_HFP = "phn.hfp";
//    public static final String CAP_ENS_TCU = "ens.tcu";
//    public static final String CAP_ENS_LUF = "ens.luf";
//    private final Set<String> mCapabilities = new HashSet<>();
//
//    public Capabilities() {}
//
//    @NonNull
//    public Iterator<String> iterator() {
//        return this.mCapabilities.iterator();
//    }
//
//    public void add(@NonNull String var1) {
//        this.mCapabilities.add(Objects.requireNonNull(var1));
//    }
//
//    public boolean contains(@NonNull String var1) {
//        return this.mCapabilities.contains(Objects.requireNonNull(var1));
//    }
//
//    public void remove(@NonNull String var1) {
//        this.mCapabilities.remove(Objects.requireNonNull(var1));
//    }
//
//    public void clear() {
//        this.mCapabilities.clear();
//    }
//
//    public int describeContents() {
//        return 0;
//    }
//
//    public void writeToParcel(Parcel var1, int var2) {
//        var1.writeStringList(new ArrayList(this.mCapabilities));
//    }
//
//    public void readFromParcel(Parcel var1) {
//        ArrayList var2 = var1.createStringArrayList();
//        if (var2 != null) {
//            this.mCapabilities.addAll(var2);
//        }
//    }
//
//    @NonNull
//    public String toString() {
//        return this.mCapabilities.toString();
//    }
//
//    public boolean isEmpty() {
//        return this.mCapabilities.isEmpty();
//    }
//
//    private static class CapabilitiesCreator implements Creator<Capabilities> {
//        private CapabilitiesCreator() {}
//
//        public Capabilities createFromParcel(Parcel var1) {
//            Capabilities var2 = new Capabilities();
//            var2.readFromParcel(var1);
//            return var2;
//        }
//
//        public Capabilities[] newArray(int var1) {
//            var1 = Math.max(0, var1);
//            return new Capabilities[var1];
//        }
//    }
//
//    @Documented
//    @Retention(RetentionPolicy.SOURCE)
//    public @interface Capability {}
// }
