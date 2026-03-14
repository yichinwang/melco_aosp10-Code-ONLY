/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
/**
 * Copyright (C) 2018 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import android.os.DeadObjectException;
import android.os.DeadSystemException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Radio Utils Class
 * <p>
 * for framework use only
 */
final class RadioUtils {

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioUtils-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioUtils-RadioUtils-V01#
     */
    private RadioUtils() {
        // NOP
    }

    /**
     * Map書き込み(文字列)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioUtils-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioUtils-parcelToStringMap-V01#
     * @param dest  [in] 書き込み対象
     * @param map   [in] 書き込むMap
     */
    static void parcelToStringMap(@NonNull Parcel dest, @Nullable Map<String, String> map) {
        if (map == null) {
            dest.writeInt(0);
            return;
        }
        dest.writeInt(map.size());
        for (Map.Entry<String, String> entry : map.entrySet()) {
            dest.writeString(entry.getKey());
            dest.writeString(entry.getValue());
        }
    }

    /**
     * Map読み込み(文字列)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioUtils-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioUtils-stringMapFromParcel-V01#
     * @return 読み込んだMap
     * @param in    [in] 読み込み対象
     */
    static @NonNull Map<String, String> stringMapFromParcel(@NonNull Parcel in) {
        int size = in.readInt();
        Map<String, String> map = new HashMap<>();
        while (size > 0) {
            size--;
            String key = in.readString();
            String value = in.readString();
            map.put(key, value);
        }
        return map;
    }

    /**
     * Map書き込み(数値)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioUtils-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioUtils-parcelToStringIntMap-V01#
     * @param dest  [in] 書き込み対象
     * @param map   [in] 書き込むMap
     */
    static void parcelToStringIntMap(@NonNull Parcel dest, @Nullable Map<String, Integer> map) {
        if (map == null) {
            dest.writeInt(0);
            return;
        }
        dest.writeInt(map.size());
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            dest.writeString(entry.getKey());
            dest.writeInt(entry.getValue());
        }
    }

    /**
     * Map読み込み(数値)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioUtils-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioUtils-stringIntMapFromParcel-V01#
     * @return 読み込んだMap
     * @param in    [in] 読み込み対象
     */
    static @NonNull Map<String, Integer> stringIntMapFromParcel(@NonNull Parcel in) {
        int size = in.readInt();
        Map<String, Integer> map = new HashMap<>();
        while (size > 0) {
            size--;
            String key = in.readString();
            int value = in.readInt();
            map.put(key, value);
        }
        return map;
    }

    /**
     * ParcelをSetに変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioUtils-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioUtils-parcelToSet-V01#
     * @param dest  [in] 変換元
     * @param set   [in] 変換先
     */
    static <T extends Parcelable> void parcelToSet(@NonNull Parcel dest, @Nullable Set<T> set) {
        if (set == null) {
            dest.writeInt(0);
            return;
        }
        dest.writeInt(set.size());
        set.stream().forEach(elem -> dest.writeTypedObject(elem, 0));
    }

    /**
     * ParcelをSetを作成
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioUtils-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioUtils-createSetbyParcel-V01#
     * @return Parcel
     * @param in    [in] 変換元
     * @param c     [in] 変換先
     */
    static <T> Set<T> createSetbyParcel(@NonNull Parcel in, Parcelable.Creator<T> c) {
        int size = in.readInt();
        Set<T> set = new HashSet<>();
        while (size > 0) {
            size--;
            set.add(in.readTypedObject(c));
        }
        return set;
    }

    /**
     * ParcelをCollectionに変換
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioUtils-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioUtils-writeParcelToTypedCollection-V01#
     * @param dest  [in] 変換元
     * @param coll  [in] 変換先
     */
    @SuppressWarnings("deprecation")
    static <T extends Parcelable> void writeParcelToTypedCollection(@NonNull Parcel dest,
            @Nullable Collection<T> coll) {
        ArrayList<T> list = null;
        if (coll != null) {
            if (coll instanceof ArrayList) {
                list = (ArrayList<T>) coll;
            } else {
                list = new ArrayList<>(coll);
            }
        }
        dest.writeTypedList(list);
    }

    /**
     * Handleのclose
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioUtils-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioUtils-closeHandle-V01#
     * @param handle    [in] Handle
     * @todo VerificationRequiredFrameworkApi<BR>
     * Hide APIであるRemoteExceptionクラスのrethrowFromSystemServerの処理を移植しています。<BR>
     * そのためAndroidのOSバージョンアップ時に該当APIの処理が更新されている場合は同等の処理をこのAPIでも実装するか検証が必要です。
     */
    static void closeHandle(IRadioCloseHandle handle) {
        try {
            handle.close();
        } catch (RemoteException ex) {
             if (ex instanceof DeadObjectException) {
                 throw new RuntimeException(new DeadSystemException());
            } else {
                throw new RuntimeException(ex);
            }
        }
    }

    /**
     * Ensures that the {@link Collection} is not {@code null}, and none of its elements are
     * {@code null}.
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioUtils-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioUtils-checkCollectionElementsNotNull-V01#
     *
     * @param value a {@link Collection} of boxed objects
     * @param valueName the name of the argument to use if the check fails
     *
     * @return the validated {@link Collection}
     *
     * @throws NullPointerException if the {@code value} or any of its elements were {@code null}
     *
     * @todo VerificationRequiredFrameworkApi<BR>
     * Hide APIであるPreconditionsクラスのcheckCollectionElementsNotNullの処理を移植しています。<BR>
     * そのためAndroidのOSバージョンアップ時に該当APIの処理が更新されている場合は同等の処理をこのAPIでも実装するか検証が必要です。
     */
    static @NonNull <C extends Collection<T>, T> C checkCollectionElementsNotNull(
            final C value, final String valueName) {
        if (value == null) {
            throw new NullPointerException(valueName + " must not be null");
        }

        long ctr = 0;
        for (T elem : value) {
            if (elem == null) {
                throw new NullPointerException(
                        String.format("%s[%d] must not be null", valueName, ctr));
            }
            ++ctr;
        }

        return value;
    }
}
