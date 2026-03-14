/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.data.group;

import android.content.Context;
import android.text.format.DateUtils;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.utils.Utils;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 21.05.19.
 * <p>
 * This class provide group item by day.
 * From today index 0 to last week index 6
 * Date older than last week save in last week group
 * Support new day update
 */

public class TimeStampGroupHolder<T extends ITimeStampItem<T>> {

    private static final String TAG = TimeStampGroupHolder.class.getSimpleName();

    /**
     * GROUP_SIZE is a sum of Group indexes:
     * 0    -> today
     * 1..6 -> days during the past week
     * 7    -> a week ago
     * 8    -> other
     */
    private static final int GROUP_SIZE = 9;
    private static final int GROUP_OTHER = GROUP_SIZE - 1;
    private static final int GROUP_WEEK_AGO = GROUP_SIZE - 2;

    /**
     * For today we don't need header
     */
    private static final int SKIP_INDEX_HEADER = 0;

    private final Context mContext;
    private DateFormat mDateFormat = SimpleDateFormat.getDateInstance();

    public TimeStampGroupHolder(Context context) {
        mContext = context;
    }

    @SuppressWarnings("unchecked")
    private final List<T>[] mDates = new List[GROUP_SIZE];
    private List<T> mFormattedDates = new ArrayList<>();

    public void onNewDay() {
        GLog.d(TAG, "onNewDay: ");

        for (int i = mDates.length - 2; i >= 0; --i) {
            if (mDates[i] == null || mDates[i].isEmpty()) {
                continue;
            }
            int nextDay = i + 1;
            if (mDates[nextDay] == null) {
                mDates[nextDay] = new ArrayList<>();
            }
            mDates[nextDay].addAll(0, mDates[i]);
            mDates[i].clear();
        }

        mFormattedDates = toFormattedList(mDates);
    }

    public void setDateFormat(DateFormat dateFormat) {
        String logString = String.format(Locale.US, "setDateFormat(%s)", dateFormat);
        GLog.d(TAG, logString);

        mDateFormat = dateFormat;
        mFormattedDates = toFormattedList(mDates);
    }

    public void setData(List<T> dates) {
        String logString = String.format(Locale.US, "setData(%s)", dates);
        GLog.d(TAG, logString);

        final List<Integer> sortedDayIndexes = new ArrayList<>();
        clear();

        for (int i = 0; i < dates.size(); ++i) {
            T myData = dates.get(i);
            final long time = myData.getTime();
            final int dayIndex = calculateDayIndex(time);

            List<T> timeStamps = mDates[dayIndex];
            if (timeStamps == null) {
                timeStamps = new ArrayList<>();
                mDates[dayIndex] = timeStamps;
            }

            if (!sortedDayIndexes.contains(dayIndex)) {
                sortedDayIndexes.add(dayIndex);
            }
            timeStamps.add(myData);
        }

        sortDates(sortedDayIndexes);
        mFormattedDates = toFormattedList(mDates);
        GLog.d(TAG, "setData: " + this);
    }

    private void sortDates(final List<Integer> sortDayIndexes) {
        sortDayIndexes.forEach(index -> {
            final List<T> timeStamps = mDates[index];
            timeStamps.sort((o1, o2) -> Long.compare(o2.getTime(), o1.getTime()));
        });

        String logString = String.format(Locale.US, "sortDates(%s) => %s", sortDayIndexes, mDates);
        GLog.d(TAG, logString);
    }

    public List<T> getItems() {
        return mFormattedDates;
    }

    public void addNew(T data) {
        String logString = String.format(Locale.US, "addNew(%s)", data);
        GLog.d(TAG, logString);

        final List<T> newData = new ArrayList<>();
        final int dayIndex = calculateDayIndex(data.getTime());
        boolean isNeedAddHeader = SKIP_INDEX_HEADER != dayIndex && (mDates[dayIndex] == null || mDates[dayIndex].isEmpty());

        int index = add(dayIndex, data);
        if (isNeedAddHeader) {
            T groupInstance = data.createGroupInstance();
            groupInstance.setText(createText(dayIndex, data.getTime()));
            newData.add(groupInstance);
            --index;
        }
        newData.add(data);
        mFormattedDates.addAll(index, newData);
    }

    public void remove(T item) {
        String logString = String.format(Locale.US, "remove(%s)", item);
        GLog.d(TAG, logString);

        int dayIndex = calculateDayIndex(item.getTime());
        List<T> items = mDates[dayIndex];
        if (items == null) {
            dayIndex = searchDayIndex(item);
            items = mDates[dayIndex];
        }
        if (items == null) {
            return;
        }

        final int deleteIndex = items.indexOf(item);//NOSONAR
        if (deleteIndex == -1) {
            return;
        }
        items.remove(deleteIndex);

        // also we need to delete item from formatted list
        int formattedDeleteIndex = mFormattedDates.indexOf(item);//NOSONAR
        if (formattedDeleteIndex == -1) {
            return;
        }
        boolean deleteHeader = formattedDeleteIndex != SKIP_INDEX_HEADER && items.isEmpty();

        final int headerIndex = formattedDeleteIndex - 1;
        mFormattedDates.remove(formattedDeleteIndex);
        if (deleteHeader && headerIndex >= 0) {
            mFormattedDates.remove(headerIndex);
        }
    }

    public void clear() {
        GLog.d(TAG, "clear()");

        for (List<T> item : mDates) {
            if (item != null) {
                item.clear();
            }
        }
        mFormattedDates.clear();
    }

    public int getItemsSize() {
        int result = mFormattedDates.size();

        String logString = String.format(Locale.US, "getItemsSize() => %d", result);
        GLog.d(TAG, logString);

        return result;
    }

    public T getItem(int index) {
        T result = null;
        if (index >= 0 && index < mFormattedDates.size()) {
            result = mFormattedDates.get(index);
        }

        String logString = String.format(Locale.US, "getItem(%d) => %s", index, result);
        GLog.d(TAG, logString);

        return result;
    }

    private List<T> toFormattedList(List<T>[] dates) {
        List<T> result = new ArrayList<>();
        for (int i = 0; i < mDates.length; i++) {
            List<T> data = dates[i];
            if (data == null || data.isEmpty()) {
                continue;
            }
            if (i != SKIP_INDEX_HEADER) {
                T t = data.get(0);
                T groupInstance = t.createGroupInstance();
                groupInstance.setText(createText(i, t.getTime()));
                result.add(groupInstance);
            }
            result.addAll(data);
        }

        String logString = String.format(Locale.US, "toFormattedList(%s) => %s", Arrays.toString(dates), result);
        GLog.d(TAG, logString);

        return result;
    }

    private int add(int dayIndex, T myData) {
        String logString = String.format(Locale.US, "add(%d, %s)", dayIndex, myData);
        GLog.d(TAG, logString);

        final int headerShift = 1;

        //shift in this day
        if (mDates[dayIndex] == null) {
            mDates[dayIndex] = new ArrayList<>();
        }
        int shiftIndex = 0;
        for (; shiftIndex < mDates[dayIndex].size(); shiftIndex++) {
            if (mDates[dayIndex].get(shiftIndex).getTime() < myData.getTime()) {
                break;
            }
        }

        mDates[dayIndex].add(shiftIndex, myData);
        shiftIndex += (dayIndex == SKIP_INDEX_HEADER) ? 0 : headerShift;

        //total shift
        for (int i = 0; i < dayIndex; ++i) {
            if (mDates[i] != null && !mDates[i].isEmpty()) {
                shiftIndex += (mDates[i].size() + ((i == SKIP_INDEX_HEADER) ? 0 : headerShift));
            }
        }

        GLog.d(TAG, "add: shiftIndex: " + shiftIndex);
        return shiftIndex;
    }

    /**
     * Calculate the index of the day where the element should be stored at
     * This won't work if the date was changed at runtime since the elements will require to be re-organized
     * @param time - timestamp of the element to search
     * @return index of the day containing the element
     */
    private int calculateDayIndex(long time) {
        if (time > System.currentTimeMillis()) {
            String logString = String.format(Locale.US, "getDayIndex(%d) => %d", time, GROUP_OTHER);
            GLog.d(TAG, logString);
            return GROUP_OTHER;
        }

        for (int i = 0; i < GROUP_WEEK_AGO; i++) {
            final long correctedTime = time + DateUtils.DAY_IN_MILLIS * i;
            if (DateUtils.isToday(correctedTime)) {
                String logString = String.format(Locale.US, "getDayIndex(%d) => %d", time, i);
                GLog.d(TAG, logString);
                return i;
            }
        }
        for (int i = GROUP_WEEK_AGO; i < GROUP_WEEK_AGO + 7; i++) {
            final long correctedTime = time + DateUtils.DAY_IN_MILLIS * i;
            if (DateUtils.isToday(correctedTime)) {
                String logString = String.format(Locale.US, "getDayIndex(%d) => %d", time, GROUP_WEEK_AGO);
                GLog.d(TAG, logString);
                return GROUP_WEEK_AGO;
            }
        }

        String logString = String.format(Locale.US, "getDayIndex(%d) => %d", time, GROUP_OTHER);
        GLog.d(TAG, logString);
        return GROUP_OTHER;
    }

    /**
     * Straight-forward iteration over the mDates to find the day index of the provided item
     * @param item - element to search
     * @return index of the day containing the element
     */
    private int searchDayIndex(T item) {
        for (int i = 0; i < mDates.length; i++) {
            if (mDates[i] != null && mDates[i].contains(item)) { //NOSONAR
                String logString = String.format(Locale.US, "searchDayIndex(%s) => %d", item, i);
                GLog.d(TAG, logString);
                return i;
            }
        }

        String logString = String.format(Locale.US, "searchDayIndex(%s) => %d", item, GROUP_OTHER);
        GLog.d(TAG, logString);
        return GROUP_OTHER;
    }

    /**
     * Generate the text for the group header based on the group index
     * @param index - group index
     * @param time - timestamp of the header item
     * @return - group header text
     */
    private String createText(int index, long time) {
        String result;
        switch (index) {
            case 0:
                result = mContext.getResources().getString(R.string.today);
                break;
            case GROUP_WEEK_AGO:
                result = mContext.getResources().getString(R.string.week_ago) + " - " + Utils.convertedTime(time, mDateFormat);
                break;
            case GROUP_OTHER:
                result = mContext.getResources().getString(R.string.other);
                break;
            default:
                result = Utils.convertedTime(time, mDateFormat);
                break;
        }

        String logString = String.format(Locale.US, "createText(%d, %d) => %s", index, time, result);
        GLog.d(TAG, logString);
        return result;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder();
        for (int i = 0; i < mDates.length; i++) {
            List<T> data = mDates[i];
            if (data == null || data.isEmpty()) {
                continue;
            }
            sb.append(i).append(": {");
            for (T d : data) {
                sb.append(d.toString());
                sb.append(",");
            }
            sb.append("}\n");
        }
        return sb.toString();
    }
}