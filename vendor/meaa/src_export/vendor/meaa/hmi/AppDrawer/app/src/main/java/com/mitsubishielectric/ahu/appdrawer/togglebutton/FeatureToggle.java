/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.togglebutton;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public interface FeatureToggle {

    /**
     * Sets the next working level for a feature
     * @param appName {@link String} related featureType instance
     */
    void switchFeatureLevel(String appName);
}
