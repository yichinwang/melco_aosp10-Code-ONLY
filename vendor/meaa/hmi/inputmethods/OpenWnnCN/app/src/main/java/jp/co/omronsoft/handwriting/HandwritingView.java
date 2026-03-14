/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package jp.co.omronsoft.handwriting;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Handler;
import android.os.Message;
import androidx.annotation.Nullable;
import android.util.AttributeSet;
import android.view.MotionEvent;

import java.util.ArrayList;

import jp.co.omronsoft.openwnncn.OpenWnnZHCN;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */

public class HandwritingView extends androidx.appcompat.widget.AppCompatImageView {

    // Threshold interval time to start recognition
    // (interval time to judge that the drawing for a character has finished)
    private static final int DETERMINE_BREAK_INTERVAL = 500;

    private static final int STROKE_WIDTH = 8;

    private static final int MSG_INPUT_FINISH = 0;

    private float mBeforeX;
    private float mBeforeY;
    private Path mPath;
    private Paint mPaint;

    // Flag to distinguish whether to do handwriting inputting or to clear the canvas
    private boolean mViewFlag;

    // Trace data about handwriting
    private ArrayList<Short> mEventCoordinate;



    public HandwritingView(Context context) {
        this(context, null);
    }

    public HandwritingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        mEventCoordinate = new ArrayList<>();
        init();
    }


    /* Initialize Path and Paint instance which are used for drawing the handwriting trace */
    private void init() {
        mPath = new Path();
        mPaint = new Paint();
        mPaint.setColor(Color.WHITE);
        mPaint.setAntiAlias(true);
        mPaint.setStyle(Paint.Style.STROKE);
        mPaint.setStrokeJoin(Paint.Join.ROUND);
        mPaint.setStrokeCap(Paint.Cap.ROUND);
        mPaint.setStrokeWidth(STROKE_WIDTH);
    }

    /* To clear the canvas */
    public void clear() {
        mViewFlag = false;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (mViewFlag) {
            // Drawing the handwriting trace
            canvas.drawPath(mPath, mPaint);
        } else {
            // To clear the inputting canvas
            init();
            mViewFlag = true;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        mViewFlag = true;
        // To remove existing messages to reset,
        // because it is judged that user continues inputting
        //  (drawing a path, or start drawing new path, or finish drawing a path).
        removeMessage(MSG_INPUT_FINISH);

        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                mEventCoordinate.add((short) x);
                mEventCoordinate.add((short) y);
                mPath.moveTo(x, y);
                mBeforeX = event.getX();
                mBeforeY = event.getY();
                invalidate();
                break;
            case MotionEvent.ACTION_MOVE:
                mEventCoordinate.add((short) x);
                mEventCoordinate.add((short) y);
                float endX = (mBeforeX + event.getX()) / 2;
                float endY = (mBeforeY + event.getY()) / 2;
                mPath.quadTo(mBeforeX, mBeforeY, endX, endY);
                mBeforeX = event.getX();
                mBeforeY = event.getY();
                invalidate();
                break;
            case MotionEvent.ACTION_UP:
                // To add [-1,0] into the trace data for each one path inputting
                mEventCoordinate.add((short) -1);
                mEventCoordinate.add((short) 0);
                mPath.lineTo(x, y);
                invalidate();
                // To start a timer to start recognition
                mHandler.sendEmptyMessageDelayed(MSG_INPUT_FINISH, DETERMINE_BREAK_INTERVAL);
                break;
        }
        return true;
    }

    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case MSG_INPUT_FINISH:
                    // To add [-1,-1,0,0] into the trace data for each one character inputting
                    mEventCoordinate.add((short) -1);
                    mEventCoordinate.add((short) -1);
                    mEventCoordinate.add((short) 0);
                    mEventCoordinate.add((short) 0);

                    short[] input = toShortArray(mEventCoordinate);
                    // To set the trace data of inputting
                    OpenWnnZHCN.getInstance().setInputCoordinate(input);

                    mEventCoordinate.clear();

                    // To clear the canvas
                    mViewFlag = false;
                    invalidate();
                    break;
                default:
                    break;
            }
        }
    };

    /* To convert 'Short[]' to 'short[]' */
    private short[] toShortArray(ArrayList<Short> list) {
        short[] result = new short[list.size()];

        for (int i = 0; i < list.size(); i++) {
            result[i] = list.get(i);
        }

        return result;
    }

    public void removeMessage(int what) {
        mHandler.removeMessages(what);
    }
}
