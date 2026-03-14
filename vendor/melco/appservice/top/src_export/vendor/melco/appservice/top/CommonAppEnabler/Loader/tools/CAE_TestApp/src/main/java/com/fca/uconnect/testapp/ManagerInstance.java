/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp;

import com.fca.uconnect.testapp.tests.ManagerTest;

import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

// This class encapsulates all data related to uconnect manager (fullQualifiedName, available
// methods to invoke) and also auxiliary service objects to test and communicate with uconnect
// managers (instance, test class)
public class ManagerInstance<T extends ManagerTest>
        implements Comparable<ManagerInstance<? extends ManagerTest>> {

    public static final String UCONNECT_PACKAGE_NAME_PREFIX =
            "com.fca.uconnect.managers.";

    public String fullQualifiedName;
    public String packageName;
    public Map<String, Method> methods = new TreeMap<>();
    public Object managerInstance;
    public Class<T> testCls;

    ManagerInstance(String managerName, Class<T> cls) {
        fullQualifiedName = managerName;
        testCls = cls;
    }

    // to create a Manager that represents non Uconnect Service
    ManagerInstance(String packageName, String fullQualifiedServiceName, Class<T> cls) {
        fullQualifiedName = fullQualifiedServiceName;
        this.packageName = packageName;
        testCls = cls;
    }

    @Override
    public int compareTo(ManagerInstance o) {
        return this.fullQualifiedName.compareTo(o.fullQualifiedName);
    }

    public static class MethodComparator implements Comparator<Method> {
        @Override
        public int compare(Method o1, Method o2) {
            return o1.getName().compareTo(o2.getName());
        }
    }
}
