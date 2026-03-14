/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_CMG;

import android.provider.MediaStore;

// import com.mitsubishielectric.ahu.efw.lib.common.annotation.NonRecommendedHideApi;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

class ContentManagerUtility {

    /**
     * Long型Listからbyte配列への変換.
     *
     * @param list 変換元List
     * @return 変換後byte配列
     */
    static byte[] toByteArrayFrom(List<Long> list) {
        ByteBuffer buf = ByteBuffer.allocate(list.size() * 8);  // int 3つ分
        for (long value : list) {
            buf.putLong(value);
        }
        return buf.array();
    }

    /**
     * byte配列からLong型Listへの変換.
     *
     * @param byteArray 変換元byte配列
     * @return 変換後Lonb型List
     */
    static List<Long> toLongListFrom(byte[] byteArray) {
        ByteBuffer buffer = ByteBuffer.wrap(byteArray);
        List<Long> list = new ArrayList<>();
        for (int i = buffer.position(); i < buffer.capacity() / 8; i++) {
            list.add(buffer.getLong());
        }
        return list;
    }

    /**
     * MediaStoreカラム名称取得.
     *
     * @param fldName フィールド名称
     * @return カラム名
     */
    // @NonRecommendedHideApi
    static String getMediaStoreColumnName(String fldName) {
        MediaStore.Audio.Media mediaStore = new MediaStore.Audio.Media();
        String ret = "";

        Field fld;
        try {
            fld = mediaStore.getClass().getField(fldName);
        } catch (NoSuchFieldException e) {
            MLogger.info(MLogger.log(LOG_KIND_PDB_CMG,
                "[getMediaStoreColumnName][INFO] getField NoSuchFieldException."));
            return ret;
        }

        if (fld != null) {
            try {
                ret = (String) fld.get(null);
            } catch (IllegalAccessException e) {
                MLogger.info(MLogger.log(LOG_KIND_PDB_CMG,
                    "[getMediaStoreColumnName][INFO] Field.get() IllegalAccessException."));
            } catch (IllegalArgumentException e) {
                MLogger.info(MLogger.log(LOG_KIND_PDB_CMG,
                    "[getMediaStoreColumnName][INFO] Field.get() IllegalArgumentException."));
            }
        }

        return ret;
    }

}
