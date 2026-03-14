/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.data.page;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.page.exception.PageNotFoundException;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 26.06.20
 */
public class PageUtil {
    private static final String TAG = PageUtil.class.getSimpleName();

    public Page findPageById(final List<Page> pages, final String pageId) throws PageNotFoundException {
        GLog.d(TAG, "getPageById(), id = " + pageId);
        for (Page page : pages) {
            if (pageId.equals(page.getId())) {
                GLog.d(TAG, "getPageById(), pageFound = " + page);
                return page;
            }
        }
        throw new PageNotFoundException();
    }

    public List<Page> addNewPage(List<Page> pages, Page page) {
        GLog.d(TAG, "addNewPage()");

        pages.add(page);
        return pages;
    }

    public List<Page> addPageToPosition(List<Page> pages, int index, Page page) {
        GLog.d(TAG, "addPageToPosition()");

        pages.add(index, page);
        return pages;
    }

    public List<Page> removePages(List<Page> pages, List<Integer> pageIndexesToRemove) {
        GLog.d(TAG, "removePages()");

        Iterator<Page> iterator = pages.iterator();

        int pageIndex = 0;
        while (iterator.hasNext()) {
            iterator.next();
            if (pageIndexesToRemove.contains(pageIndex)) {
                iterator.remove();
            }
            pageIndex++;
        }
        return pages;
    }

    public List<Page> removePage(List<Page> pages, int pageIndex) throws PageNotFoundException {
        GLog.d(TAG, "removePage(); page index = " + pageIndex);
        if (pageIndex >= pages.size()) {
            throw new PageNotFoundException();
        }

        pages.remove(pageIndex);
        return pages;
    }

    public List<Page> reorderPages(List<Page> pages, List<Integer> newIndexes) {
        GLog.d(TAG, "reorderPages()");
        List<Page> newPages = new ArrayList<>();

        if (newIndexes.size() != pages.size()) {
            GLog.d(TAG, "newIndexes.size() != pages.size(); return old pages");
            return pages;
        }

        for (int i = 0; i < newIndexes.size(); i++) {
            int newIndex = newIndexes.indexOf(i);
            Page page = pages.get(newIndex);
            newPages.add(page);
        }
        return newPages;
    }
}
