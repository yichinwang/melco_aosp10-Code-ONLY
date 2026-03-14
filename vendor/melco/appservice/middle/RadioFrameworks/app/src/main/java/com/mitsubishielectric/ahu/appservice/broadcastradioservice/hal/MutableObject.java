/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
/**
 * Copyright (C) 2017 The Android Open Source Project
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
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

/**
 * A wrapper class for MutableObject objects to be used in non-MutableObject contexts
 * (i.e. final variables catched in lambda closures).
 *
 * @param <E> type of boxed value.
 */
final class MutableObject<E> {
    /**
     * A MutableObject value.
     */
    public E value;

    /**
     * Initialize value with null pointer.
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-MutableObject-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-MutableObject-MutableObject-V01#
     */
    public MutableObject() {
        value = null;
    }

    /**
     * Initialize value with specific value.
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-MutableObject-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-MutableObject-MutableObject-2-V01#
     * @param value initial value.
     */
    public MutableObject(E value) {
        this.value = value;
    }
}
