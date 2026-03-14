/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class TestUtil {
    public static Object getPrivateField(Object target_object, String field_name) throws Exception{
        Class c = target_object.getClass();
        Field fld = c.getDeclaredField(field_name);
        fld.setAccessible(true);

        return fld.get(target_object);
    }

    public static void setPrivateField(Object target_object, String field_name, Object value) throws Exception{
        Class c = target_object.getClass();
        Field fld = c.getDeclaredField(field_name);
        fld.setAccessible(true);
        fld.set(target_object, value);
    }

    // 引数あり
    public static Object doPrivateMethod(Object target_object, String field_name, Class[] classArray, Object[] args) throws Exception{

        Class c = target_object.getClass();
        Method method = c.getDeclaredMethod(field_name, classArray);
        method.setAccessible(true);

        return method.invoke(target_object, args);
    }

    // 引数なし
    public static Object doPrivateMethod(Object target_object, String field_name) throws Exception{
        Class c = target_object.getClass();
        Method method = c.getDeclaredMethod(field_name);
        method.setAccessible(true);

        return method.invoke(target_object, null);
    }

    public static <T> List<List<T>> partition(List<T> list, int size) {
        List<List<T>> ret = new ArrayList<>();
        if (size < 1) {
            return ret;
        }
        for (int fromIndex = 0; fromIndex < list.size(); fromIndex += size) {
            int toIndex = Math.min(fromIndex + size, list.size());
            ret.add(list.subList(fromIndex, toIndex));
        }
        return ret;
    }
}
