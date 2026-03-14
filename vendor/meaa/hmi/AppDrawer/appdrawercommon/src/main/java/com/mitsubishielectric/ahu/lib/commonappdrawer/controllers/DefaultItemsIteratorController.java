/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.controllers;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 03.05.23.
 */

public class DefaultItemsIteratorController implements SelectableItemsIterator {
    @Override
    public int getNextIndex(int currentIndex) {
        return currentIndex++;
    }

    @Override
    public int getPreviousIndex(int currentIndex) {
        return currentIndex--;
    }
}
