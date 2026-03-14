package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.common;

/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

import android.content.Context;
import android.os.AsyncTask;
import android.text.StaticLayout;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.vehicle.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class LicenseDividerTask extends AsyncTask<Void, Void, Void> {
    private static final int MAX_SYMBOLS_PER_HOLDER = 2000;
    private final List<String> mLicenseParts = new ArrayList<>();
    private final String mLicensesPage;
    private final OnCompleteTaskListener mOnCompleteTaskListener;
    private final StaticLayout.Builder mBuilder;

    /**
     * Constructor LicenseDividerTask
     */
    public LicenseDividerTask(Context context, RecyclerView parent, String licensesPage,
                              OnCompleteTaskListener onCompleteTaskListener) {
        mLicensesPage = licensesPage;
        mOnCompleteTaskListener = onCompleteTaskListener;

        LayoutInflater layoutInflater = LayoutInflater.from(context);
        View view = layoutInflater.inflate(R.layout.item_license, parent, false);
        TextView text = view.findViewById(R.id.license);

        mBuilder = StaticLayout.Builder.obtain(licensesPage, 0, licensesPage.length(),
                text.getPaint(), parent.getWidth());
    }

    @Override
    protected Void doInBackground(Void[] voids) {
        StaticLayout myStaticLayout = mBuilder.build();
        int lineCount = myStaticLayout.getLineCount();
        int startIndex = -1;

        int symbolsCollectedCount = 0;
        for (int i = 0; i < lineCount; i++) {
            int lineStart = myStaticLayout.getLineStart(i);
            if (startIndex == -1) {
                startIndex = lineStart;
            }
            int lineEnd = myStaticLayout.getLineEnd(i);
            int symbolCount = lineEnd - lineStart;
            symbolsCollectedCount = symbolsCollectedCount + symbolCount;

            if (symbolsCollectedCount > MAX_SYMBOLS_PER_HOLDER || i == lineCount - 1) {
                String licensePart = mLicensesPage.substring(startIndex, lineEnd);
                if (!licensePart.isEmpty()
                        && licensePart.charAt(licensePart.length() - 1) == '\n') {
                    licensePart = licensePart.substring(0, licensePart.length() - 1);
                }
                mLicenseParts.add(licensePart);
                startIndex = -1;
                symbolsCollectedCount = 0;
            }
        }
        return null;
    }


    @Override
    protected void onPostExecute(Void aVoid) {
        super.onPostExecute(aVoid);
        mOnCompleteTaskListener.onComplete(mLicenseParts);
    }

    public interface OnCompleteTaskListener {
        void onComplete(List<String> licenseParts);
    }
}