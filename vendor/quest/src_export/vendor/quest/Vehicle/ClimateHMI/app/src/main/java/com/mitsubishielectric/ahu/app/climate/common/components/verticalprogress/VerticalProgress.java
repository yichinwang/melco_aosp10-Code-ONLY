/**
 * @file       VerticalProgress.java
 * @brief      VerticalProgress class to provide the progress view.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.common.components.verticalprogress;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewTreeObserver;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class to provide the vertical progress bar
 *        XML attributes for VerticalProgress view.
 * @attr ref android.R.styleable#VerticalProgress_vpFirstColor
 * @attr ref android.R.styleable#VerticalProgress_vpSecondColor
 * @attr ref android.R.styleable#VerticalProgress_vpProgressWidt
 * @attr ref android.R.styleable#VerticalProgress_vpPadding
 * @attr ref android.R.styleable#VerticalProgress_vpDuration
 * @attr ref android.R.styleable#VerticalProgress_vpMax
 * @attr ref android.R.styleable#VerticalProgress_vpThumb
 * @attr ref android.R.styleable#VerticalProgress_vpProgressBg
 */
public class VerticalProgress extends View implements Default, ProgressUpdater,
        View.OnTouchListener {

    /**
     * Instance of the value.
     */
    protected PointPosition mThumbPosition;

    /**
     * Instance of the value.
     */
    protected PointPosition mThumbTopEndPosition;
    /**
     * Instance of the value.
     */
    protected PointPosition mThumbBottomEndPosition;

    /**
     * Instance of the value.
     */
    protected int mProgress;
    /**
     * Instance of the value.
     */
    protected double mCenterWidth;

    /**
     * Instance of the value.
     */
    protected double mCanvasTopEnd;

    /**
     * Instance of the value.
     */
    protected double mCanvasBottomEnd;

    /**
     * Instance of the value.
     */
    protected double mThumbCurrentY;

    /**
     * Instance of the value.
     */
    protected double mThumbTouchDiffY;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of the value.
     */
    private boolean mIsDragging;

    /**
     * Instance of the value.
     */
    private boolean mIsScrollparent;

    /**
     * Instance of the value.
     */
    private boolean mIsThumbClicked;

    /**
     * Instance of the value.
     */
    private boolean mIsClickAction;

    /**
     * Instance of the value.
     */
    private boolean mIsUpdateRequired;

    /**
     * Instance of the value.
     */
    private double mCenterHeight;

    /**
     * Instance of the value.
     */
    private Paint mRectPaint;

    /**
     * Instance of the value.
     */
    private double mProgressWidth;

    /**
     * Instance of the value.
     */
    private double mPadding;

    /**
     * Instance of the value.
     */
    private ProgressListener mProgressListener;

    /**
     * Instance of the value.
     */
    private int mMaxProgressValue;

    /**
     * Instance of the value.
     */
    private long mAnimDuration;

    /**
     * Instance of the value.
     */
    private PointPosition mClickedPosition;

    /**
     * Instance of the value.
     */
    private Shader mBarShader;

    /**
     * Instance of the value.
     */
    private Bitmap mBitmap;

    /**
     * Instance of the value.
     */
    private Drawable mThumbDrawable;

    /**
     * Instance of the value.
     */
    private int mWidth;

    /**
     * Instance of the value.
     */
    private int mHeight;

    /**
     * Instance of the value.
     */
    private Drawable mProgressBg;

    /**
     * Instance of the value.
     */
    private int mThumbTouchArc;

    /**
     * Instance of the value.
     */
    private int mThumbArcFactor;

    /**
     * Instance of the value.
     */
    private boolean mIsMovedIn;

    /**
     * Instance of the value.
     */
    private Rect mRect;

    /**
     * Instance of the value.
     */
    private boolean mIsEnable = true;

    /**
     * Instance of the value.
     */
    private int mScaledTouchSlop;

    /**
     * @breif Default constructor*/
    public VerticalProgress(Context context) {
        super(context);
        init(null);
    }

    /**
     * @breif Default constructor*/
    public VerticalProgress(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(attrs);
    }

    /**
     * @breif Default constructor*/
    public VerticalProgress(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs);
    }

    /**
     * @breif Default constructor*/
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public VerticalProgress(Context context, @Nullable AttributeSet attrs,
                            int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(attrs);
    }

    /**
     * @breif Default init method to update.*/
    private void init(AttributeSet attrs) {
        mScaledTouchSlop = ViewConfiguration.get(getContext())
                .getScaledTouchSlop();
        mIsClickAction = CLICK_ACTION_DISABLE;
        mIsMovedIn = FINGER_MOVED_IN;
        mThumbPosition = new PointPosition();
        mThumbTopEndPosition = new PointPosition();
        mThumbBottomEndPosition = new PointPosition();
        mClickedPosition = new PointPosition();
        mBitmap = null;
        mThumbDrawable = null;
        mWidth = DEFAULT_MIN;
        mHeight = DEFAULT_MIN;
        mThumbArcFactor = THUMB_ARC_FACTOR;
        mThumbTouchArc = THUMB_ARC_TOUCH_FACTOR;
        mRectPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);

        setOnTouchListener(this);

        if (attrs != null) {
            extractAttribute(attrs);
        } else {
            collectDefault();
        }

        mCenterWidth = getWidth();
        mCenterHeight = getHeight();
        getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    public void onGlobalLayout() {
                        getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        mCenterHeight = getHeight();
                        mCenterWidth = getWidth();
                    }
                }
        );
    }

    /**
     * @breif Method to update the data from the view given by user.
     * @param attrs Attribute instance.
     */
    private void extractAttribute(AttributeSet attrs) {
        TypedArray attribute = getContext().obtainStyledAttributes(attrs, R.styleable.VerticalProgress);
        int firstColor = attribute.getColor(R.styleable.VerticalProgress_vpFirstColor,
                FIRST_DEFAULT_COLOR);
        int secondColor = attribute.getColor(R.styleable.VerticalProgress_vpSecondColor,
                SECOND_DEFAULT_COLOR);
        createDefaultShader(firstColor, secondColor);

        mProgressWidth = attribute.getDimension(R.styleable.VerticalProgress_vpProgressWidth,
                DEFAULT_PROGRESS_WIDTH);
        mPadding = attribute.getDimension(R.styleable.VerticalProgress_vpPadding,
                DEFAULT_PADDING);
        mAnimDuration = attribute.getInteger(R.styleable.VerticalProgress_vpDuration,
                DEFAULT_ANIM_DURATION);
        mMaxProgressValue = attribute.getInteger(R.styleable.VerticalProgress_vpMax, DEFAULT_MAX);
        mThumbDrawable = attribute.getDrawable(R.styleable.VerticalProgress_vpThumb);
        mProgressBg = attribute.getDrawable(R.styleable.VerticalProgress_vpProgressBg);
        attribute.recycle();
    }

    /**
     * @breif Method to collect the default value.
     */
    private void collectDefault() {
        mProgressWidth = DEFAULT_PROGRESS_WIDTH;
        mPadding = DEFAULT_PADDING;
        mAnimDuration = DEFAULT_ANIM_DURATION;
        mMaxProgressValue = DEFAULT_MAX;
        createDefaultShader(FIRST_DEFAULT_COLOR, SECOND_DEFAULT_COLOR);
    }

    /**
     * @breif Method to create teh shader from the given color.
     * @param firstColor Start shader color.
     * @param secondColor Second shader color.
     */
    private void createDefaultShader(int firstColor, int secondColor) {
        mBarShader = new LinearGradient(DEFAULT_VALUE, DEFAULT_VALUE, DEFAULT_VALUE, (float) mCenterHeight,
                new int[]{firstColor, secondColor}, null, Shader.TileMode.CLAMP);
    }

    /**
     * @breif Method to set enable method.
     * @param enabled Enable or not.
     */
    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        mIsEnable = enabled;
        invalidate();
    }

    /**
     * @breif View default draw method.
     * @param canvas Current view canvas.
     */
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (mBitmap == null && mThumbDrawable == null) {
            mCanvasTopEnd = mPadding;
            mCanvasBottomEnd = mCenterHeight - mPadding;
            addVersicleMetter(canvas);
            createEndPosition();
            drawThumb(canvas);
        } else {
            if (mThumbDrawable != null) {
                mBitmap = drawableToBitmap(mThumbDrawable);
            }
            int imgMid = mBitmap.getHeight() / DEFAULT_DIVIDER;
            if (mPadding < imgMid) {
                mCanvasTopEnd = imgMid;
                mCanvasBottomEnd = mCenterHeight - imgMid;
            } else {
                mCanvasTopEnd = mPadding;
                mCanvasBottomEnd = mCenterHeight - mPadding;
            }
            addVersicleMetter(canvas);
            createThumbImgEndPosition();
            drawThumb(mBitmap, canvas);
            if (mIsUpdateRequired) {
                mIsUpdateRequired = false;
                calculateYPosition(mProgress);
            }
        }
    }

    /**
     * @breif Method to create the vertical progress.
     * @param canvas Current canvas.
     */
    private void addVersicleMetter(Canvas canvas) {
        if (mRect == null) {
            mRect = new Rect();
            int left = (int) ((mCenterWidth / DEFAULT_DIVIDER) - mProgressWidth);
            int top = (int) mCanvasTopEnd;
            int right = (int) ((mCenterWidth / DEFAULT_DIVIDER) +  mProgressWidth);
            int end = (int) mCanvasBottomEnd;
            mRect.set(left, top, right, end);
        }

        if (mProgressBg != null) {
            if (mIsEnable) {
                mProgressBg.setState(new int[]{android.R.attr.state_enabled});
            } else {
                mProgressBg.setState(new int[]{-android.R.attr.state_enabled});
            }
            final int saveCount = canvas.save();
            mProgressBg.setBounds(mRect);
            mProgressBg.draw(canvas);
            canvas.restoreToCount(saveCount);
        } else {
            mRectPaint.setShader(mBarShader);
            canvas.drawRect(mRect, mRectPaint);
        }
    }

    /**
     * @breif Method to calculate the end position for image thumb.
     */
    private void createThumbImgEndPosition() {
        int thumbMid = mBitmap.getHeight() / DEFAULT_DIVIDER;
        double maxTop;
        double maxBottom;
        if (mPadding > thumbMid) {
            maxTop = mPadding - thumbMid;
            maxBottom = mCanvasBottomEnd - thumbMid;
        } else {
            maxTop = DEFAULT_MIN;
            maxBottom = mCanvasBottomEnd - (thumbMid + THUMB_ARC_TOUCH_FACTOR);
        }
        mThumbTopEndPosition.setX((mCenterWidth / DEFAULT_DIVIDER)
                - (mProgressWidth / DEFAULT_DIVIDER));
        mThumbTopEndPosition.setY(maxTop);
        mThumbBottomEndPosition.setX((mCenterWidth / DEFAULT_DIVIDER)
                - (mProgressWidth / DEFAULT_DIVIDER));
        mThumbBottomEndPosition.setY(maxBottom);
        mThumbArcFactor = thumbMid;
        mThumbTouchArc = thumbMid;
    }

    /**
     * @brief Method to create the end points.
     */
    private void createEndPosition() {
        double maxTop = mPadding;
        double maxBottom = mCenterHeight - (mPadding + DEFAULT_INDEX_VALUE);
        mThumbTopEndPosition.setX((mCenterWidth / DEFAULT_DIVIDER)
                - (mProgressWidth / DEFAULT_DIVIDER));
        mThumbTopEndPosition.setY(maxTop);
        mThumbBottomEndPosition.setY(maxBottom);
        mThumbBottomEndPosition.setX((mCenterWidth / DEFAULT_DIVIDER)
                - (mProgressWidth / DEFAULT_DIVIDER));
    }

    /**
     * @breif Method to update the draw default thumb.
     * @param canvas Current canvas.
     */
    private void drawThumb(Canvas canvas) {
        mThumbPosition.setX(mCenterWidth / DEFAULT_DIVIDER);
        if (mThumbCurrentY > mThumbBottomEndPosition.getY()) {
            mThumbPosition.setY(mCanvasBottomEnd);
        } else if (mThumbCurrentY < mThumbTopEndPosition.getY()) {
            mThumbPosition.setY(mCanvasTopEnd);
        } else {
            double y = mThumbCurrentY - mThumbTopEndPosition.getY();
            mThumbPosition.setY(y);
        }
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        double cx = mCenterWidth / DEFAULT_DIVIDER;
        double radius = mProgressWidth * mThumbArcFactor;
        canvas.drawCircle((float) cx, (float) mThumbPosition.getY(),
                (float) radius, paint);
    }

    /**
     * @breif Method to update the default thumb given by user.
     * @param bitmap Current thumb bitmap.
     * @param canvas Current canvas.
     */
    protected void drawThumb(Bitmap bitmap, Canvas canvas) {
        mThumbPosition.setX(mCenterWidth / DEFAULT_DIVIDER);
        if (mThumbCurrentY > mThumbBottomEndPosition.getY()) {
            mThumbPosition.setY(mThumbBottomEndPosition.getY());
        } else if (mThumbCurrentY < mThumbTopEndPosition.getY()) {
            mThumbPosition.setY(mThumbTopEndPosition.getY());
        } else {
            double y = mThumbCurrentY - (mThumbTopEndPosition.getY() + mThumbTouchDiffY);
            mThumbPosition.setY(y);
        }

        double width = bitmap.getWidth() / DEFAULT_DIVIDER;
        double thumbX = mCenterWidth / DEFAULT_DIVIDER - width;

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        canvas.drawBitmap(bitmap, (float) thumbX, (float) mThumbPosition.getY(), paint);
    }

    /**
     * @breif Method called when ui got updated.
     * @param widthMeasureSpec height measure.
     * @param heightMeasureSpec weight measure.
     */
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        mCenterWidth = getWidth();
        mCenterHeight = getHeight();
        post(() -> {
            mRect = null;
        });
    }

    /**
     * @breif Method to update the perform clicked.
     * @return Clicked or not.
     */
    @Override
    public boolean performClick() {
        return super.performClick();
    }

    /**
     * @breif Method to listen the user touch view.
     * @param v Touched view.
     * @param event Current touch action event.
     * @return Handled or not.
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        boolean value;
        if (isEnabled()) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    mClickedPosition.setX(event.getX());
                    mClickedPosition.setY(event.getY());
                    mIsScrollparent = isScrollContainer();
                    if (!mIsScrollparent) {
                        mIsMovedIn = FINGER_MOVED_IN;
                        startDrag(event);
                    }

                    break;
                case MotionEvent.ACTION_MOVE:
                    if (mIsDragging && mIsMovedIn) {
                        trackTouchEvent(event, true);
                    } else {
                        final float x = event.getX();
                        if (Math.abs(x - mClickedPosition.getX()) > mScaledTouchSlop) {
                            //No need to handle for x drag
                        } else {
                            mIsMovedIn = FINGER_MOVED_IN;
                            startDrag(event);
                        }
                    }
                    break;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (mIsDragging) {
                        setPressed(false);
                        getParent().requestDisallowInterceptTouchEvent(false);
                        if (mIsMovedIn) {
                            releaseTouchEvent(event);
                        }
                    } else {
                        if (!checkXOutScope(event.getX())
                                && !checkOutScope(event.getY())) {
                            releaseTouchEvent(event);
                        }
                    }
                    onStopTrackingTouch();
                    break;
                default:
                    //Need to check.
            }
            value = true;
        } else {
            value = false;
        }
        return  value;

    }

    /**
     * Method update start drag.
     * @param event current event.
     */
    private void startDrag(MotionEvent event) {
        setPressed(true);
        if (mProgressListener != null) {
            mProgressListener.onPressed();
        }
        onStartTrackingTouch();
        trackTouchEvent(event, false);
        attemptClaimDrag();
    }

    /**
     * Tries to claim the user's drag motion, and requests disallowing any
     * ancestors from stealing events in the drag.
     */
    private void attemptClaimDrag() {
        if (getParent() != null) {
            getParent().requestDisallowInterceptTouchEvent(true);
        }
    }

    /**
     * This is called when the user has started touching this widget.
     */
    void onStartTrackingTouch() {
        mIsDragging = true;
    }

    /**
     * This is called when the user either releases his touch or the touch is
     * canceled.
     */
    void onStopTrackingTouch() {
        mIsDragging = false;
        mIsMovedIn = false;
    }

    /**
     * Method to update track touch event.
     * @param event Current event.
     * @param required Is Update required.
     */
    private void trackTouchEvent(MotionEvent event, boolean required) {
        final int x = Math.round(event.getX());
        final int y = Math.round(event.getY());
        if (checkXOutScope(x)) {
            invalidate();
            mIsMovedIn = FINGER_MOVED_OUT;
            if (required) {
                //Update last progress
                updateRelease(mProgress);
            }
        } else if (checkOutScope(y)) {
            invalidate();
        } else {
            mThumbCurrentY = y;
            mProgress = calculateProgress();
            invalidate();
            if (required) {
                changedProgress(mProgress);
            }
        }
    }

    /**
     * Method to update release event.
     * @param event Current event.
     */
    private void releaseTouchEvent(MotionEvent event) {
        mThumbCurrentY = Math.round(event.getY());
        mProgress = calculateProgress();
        invalidate();
        updateRelease(mProgress);
    }

    /**
     * Method to update progress event.
     * @param progress Current event.
     */
    private void changedProgress(int progress) {
        if (mProgressListener != null) {
            mProgressListener.onProgress(progress);
        }
    }

    /**
     * Method to update release event.
     * @param progress Current event.
     */
    private void updateRelease(int progress) {
        if (mProgressListener != null) {
            mProgressListener.onReleased(progress);
        }
    }

    /**
     * @breif Method gets called on the screen width height changed.
     * @param w Current width.
     * @param h Current height.
     * @param oldw Old width.
     * @param oldh Old height.
     */
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        mCenterWidth = getWidth();
        mCenterHeight = getHeight();
    }

    /**
     * @breif : Method to calculate the current progress.
     * @return Method to give current progress.
     */
    private int calculateProgress() {
        double topEnd = mThumbTopEndPosition.getY();
        double bottomEnd = mThumbBottomEndPosition.getY();
        int mTrackLength = (int) (bottomEnd - topEnd);
        int mDistanceTravel = (int) (bottomEnd - mThumbCurrentY);
        int progress = (mDistanceTravel * (mMaxProgressValue + 1)) / mTrackLength;
        if (progress >= mMaxProgressValue) {
            progress = mMaxProgressValue;
        } else if (progress < DEFAULT_MIN) {
            progress = DEFAULT_MIN;
        } else {
            TraceLog.log(Log.DEBUG, TAG, "Not valid progress value");
        }
        String logString = "calculateProgress : topEnd : " + topEnd
                + " bottomEnd : " + bottomEnd + " mTrackLength : " + mTrackLength
                + " mDistanceTravel : " + mDistanceTravel + " mThumbCurrentY : " + mThumbCurrentY
                + "progress : " +  progress;
        TraceLog.log(Log.WARN, TAG, logString);
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_TEMPERATURE_CALCULATION, logString);
        return progress;
    }

    /**
     * @breif Click action event or user dragged.
     * @param event Current release user event.
     * @return is a clicked action.
     */
    private boolean isClickAction(MotionEvent event) {
        double differenceX = Math.abs(mClickedPosition.getX() - event.getX());
        double differenceY = Math.abs(mClickedPosition.getY() - event.getY());
        return !(differenceX > CLICKED_THRESHOLD
                || differenceY > CLICKED_THRESHOLD);
    }

    /**
     * @breif : Method to calculate the current progress.
     * @return Method to give current progress.
     */
    private int calculateClickedProgress(float y) {
        double topEnd = mCanvasTopEnd;
        double bottomEnd = mThumbBottomEndPosition.getY();
        int mTrackLength = (int) (bottomEnd - topEnd);
        int mDistanceTravel = (int) (bottomEnd - y);
        int progress = (mDistanceTravel * mMaxProgressValue) / mTrackLength;
        if (progress >= mMaxProgressValue) {
            progress = mMaxProgressValue;
        } else if (progress < DEFAULT_MIN) {
            progress = DEFAULT_MIN;
        } else {
            TraceLog.log(Log.DEBUG, TAG, "Not valid progress value");
        }
        String logString = "calculateClickedProgress : topEnd : " + topEnd
                + " bottomEnd : " + bottomEnd + " mTrackLength : " + mTrackLength
                + " mDistanceTravel : " + mDistanceTravel + " mThumbCurrentY : " + mThumbCurrentY
                + "progress : " +  progress;
        TraceLog.log(Log.WARN, TAG, logString);
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_TEMPERATURE_CALCULATION, logString);
        return progress;
    }

    /**
     * @breif : Method to calculate the current progress.
     * @return Method to give current progress.
     */
    private void calculateYPosition(int progress) {
        TraceLog.entryLog();
        double topEnd = mThumbTopEndPosition.getY();
        double bottomEnd = mThumbBottomEndPosition.getY();
        int mTrackLength = (int) (bottomEnd - topEnd);
        int mDistanceTravel = (progress * mTrackLength) / mMaxProgressValue;
        mThumbCurrentY = (int) (bottomEnd - mDistanceTravel);
        if (bottomEnd == DEFAULT_MIN) {
            mIsUpdateRequired = true;
        }
        if (progress >= mMaxProgressValue) {
            progress = mMaxProgressValue;
        } else if (progress < DEFAULT_MIN) {
            progress = DEFAULT_MIN;
        } else {
            TraceLog.log(Log.DEBUG, TAG, "Not valid progress value");
        }
        mProgress = progress;
        String logString = "calculateYPosition : topEnd : " + topEnd
                + " bottomEnd : " + bottomEnd + " mTrackLength : " + mTrackLength
                + " mDistanceTravel : " + mDistanceTravel + " mThumbCurrentY : " + mThumbCurrentY
                + "progress : " +  progress;
        TraceLog.log(Log.WARN, TAG, logString);
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_TEMPERATURE_CALCULATION, logString);
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_TEMPERATURE_PROGRESS_VIEW, progress);
        invalidate();
        TraceLog.exitLog();
    }

    /**
     * @brief : checked user clicked in thumb positon.
     * @param event User motion event.
     * @return Touched in thumb or not.
     */
    private boolean isThumbTouched(MotionEvent event) {
        boolean isInCircle;
        if (!isEnabled()) {
            isInCircle = false;
        } else {
            if (mBitmap != null) {
                int xMid = mBitmap.getWidth() / DEFAULT_DIVIDER;
                double yTouchScope = (mThumbPosition.getY() + mBitmap.getHeight());
                double xTouchMinScope = mThumbPosition.getX() - xMid;
                double xTouchMaxScope = mThumbPosition.getX() + xMid;
                if (event.getX() > xTouchMinScope && event.getX() < xTouchMaxScope
                        && event.getY() > mThumbPosition.getY() && event.getY() < yTouchScope) {
                    isInCircle = true;
                    mThumbTouchDiffY = mThumbPosition.getY() - event.getY();
                    if (mThumbTouchDiffY < DEFAULT_MIN) {
                        mThumbTouchDiffY = DEFAULT_MIN;
                    }
                } else {
                    isInCircle = false;
                    mThumbTouchDiffY = DEFAULT_MIN;
                }
            } else {
                double result = Math.sqrt((mThumbPosition.getX() - event.getX())
                        * (mThumbPosition.getX() - event.getX())
                        + (mThumbPosition.getY() - event.getY())
                        * (mThumbPosition.getY() - event.getY()));
                isInCircle =  result < (mProgressWidth * mThumbTouchArc);
            }
        }
        return isInCircle;
    }

    /**
     * @breif Method to click the functionality to check weather user is selected for click
     *        functionality.
     * @param event Current motion event.
     * @return return eather it is a click request.
     */
    private boolean isClick(MotionEvent event) {
        boolean isInProgress;
        if (!isEnabled()) {
            isInProgress = false;
        } else {
            boolean isYOut = checkOutScope(event.getY());
            boolean isXOut;
            if (mBitmap != null) {
                int xMid = mBitmap.getWidth() / DEFAULT_DIVIDER;
                double xTouchMinScope = mThumbPosition.getX() - xMid;
                double xTouchMaxScope = mThumbPosition.getX() + xMid;
                if (event.getX() > xTouchMinScope && event.getX() < xTouchMaxScope) {
                    isXOut = false;
                } else {
                    isXOut = true;
                }
            } else {
                double arcDistance = mProgressWidth + mThumbTouchArc;
                double xTouchMinScope = (mCenterWidth / DEFAULT_DIVIDER) - arcDistance;
                double xTouchMaxScope = (mCenterWidth / DEFAULT_DIVIDER) + arcDistance;
                if (event.getX() > xTouchMinScope && event.getX() < xTouchMaxScope) {
                    isXOut = false;
                } else {
                    isXOut = true;
                }
            }
            isInProgress = !(isYOut && isXOut);
        }
        return isInProgress;
    }

    /**
     * @brief : Method to check the y position is out of scope.
     * @param y Y position user is in.
     * @return In scope or not.
     */
    private boolean checkOutScope(double y) {
        boolean isOut;
        double topEnd = mThumbTopEndPosition.getY();
        double bottomEnd = mThumbBottomEndPosition.getY();
        final double yResult = y - mThumbTouchDiffY;
        isOut = yResult < topEnd || yResult > bottomEnd;
        return isOut;
    }

    /**
     * @brief : Method to check the y position is out of scope.
     * @param x X position user is in.
     * @return In scope or not.
     */
    private boolean checkXOutScope(float x) {
        boolean isOut;
        int divider = DEFAULT_DIVIDER * DEFAULT_DIVIDER;
        double touchArc = mCenterWidth / divider;
        if (mBitmap != null) {
            int xMid = mBitmap.getWidth() / DEFAULT_DIVIDER;
            if (touchArc <  xMid) {
                touchArc = xMid;
            }
        }
        double xTouchMinScope = mThumbPosition.getX() - touchArc;
        double xTouchMaxScope = mThumbPosition.getX() + touchArc;
        isOut = x < xTouchMinScope || x > xTouchMaxScope;
        return isOut;
    }

    /**
     * @breif Method to set thumb view details.
     * @param view  View to set as thumb
     */
    @Override
    public void setThumb(View view) {
        if (view != null) {
            mBitmap = getViewBitmap(view);
            invalidate();
        }
    }


    /**
     * @breif Method to set thumb view details.
     * @param bitmap  Bitmap to set as thumb
     */
    @Override
    public void setThumb(Bitmap bitmap) {
        if (bitmap != null) {
            mBitmap = bitmap;
            invalidate();
        }
    }

    /**
     * @breif Method to set thumb view details.
     * @param drawable  Bitmap to set as thumb
     */
    @Override
    public void setThumb(Drawable drawable) {
        if (drawable != null) {
            mThumbDrawable = drawable;
            invalidate();
        }
    }

    /**
     * @breif Method to set thumb view details.
     * @param drawable  Bitmap to set as thumb
     */
    @Override
    public void setThumb(Drawable drawable, int width, int height) {
        if (drawable != null) {
            mThumbDrawable = drawable;
            mWidth = width;
            mHeight = height;
            invalidate();
        }
    }

    /**
     * @breif Method to set progress bar background.
     * @param drawable  to set background
     */
    @Override
    public void setProgressBg(Drawable drawable) {
        if (drawable != null && !mIsDragging) {
            mProgressBg = drawable;
            invalidate();
        }
    }

    /**
     * @breif Method to set progress bar color.
     * @param color progress color.
     */
    @Override
    public void setProgressColor(int color) {
        if (!mIsDragging) {
            mBarShader = new LinearGradient(DEFAULT_VALUE, DEFAULT_VALUE, DEFAULT_VALUE,
                    (float) mCenterHeight,
                    new int[]{color, color}, null, Shader.TileMode.CLAMP);
            invalidate();
        }
    }

    /**
     * @breif Method to add the top and bottom padding of progress.
     * @param padding int padding value.
     */
    @Override
    public void setPadding(int padding) {
        if (!mIsDragging) {
            if (mPadding >= DEFAULT_VALUE) {
                mPadding = padding;
                invalidate();
            }
        }
    }

    /**
     * @breif Method to set the update listener.
     * @param listener ProgressListener listener reference.
     */
    @Override
    public void setListener(ProgressListener listener) {
        this.mProgressListener = listener;
    }

    /**
     * @brief Method to provide the gradient color  shader for progress bar.
     * @param shader Shader instance.
     */
    @Override
    public void setShader(Shader shader) {
        if (shader != null) {
            mBarShader = shader;
            invalidate();
        }
    }

    /**
     * @breif Method to update the progress.
     * @param progress Current progress to be set.
     */
    @Override
    public void updateProgress(int progress) {
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_TEMPERATURE_PROGRESS_VIEW, progress);
        if (!mIsDragging) {
            if (progress >= DEFAULT_VALUE && progress <= mMaxProgressValue) {
                calculateYPosition(progress);
            }
        }
    }

    /**
     * @breif Interface class to notify the data details.
     */
    public interface ProgressListener {
        /**
         * @breif Method to update the on pressed.
         */
        void onPressed();

        /**
         * @breif Method to update the progress value.
         */
        void onProgress(int value);

        /**
         * @breif Method to update the on release.
         */
        void onReleased(int value);
    }

    /**
     * @breif Method to get the bitmap from the view.
     * @param v View index of the view.
     * @return Bitmap.
     */
    public Bitmap getViewBitmap(View v) {
        v.setDrawingCacheEnabled(true);
        v.measure(MeasureSpec.makeMeasureSpec(DEFAULT_INDEX_VALUE,
                MeasureSpec.UNSPECIFIED),
                MeasureSpec.makeMeasureSpec(DEFAULT_INDEX_VALUE,
                        MeasureSpec.UNSPECIFIED));
        v.layout(DEFAULT_INDEX_VALUE, DEFAULT_INDEX_VALUE,
                v.getMeasuredWidth(), v.getMeasuredHeight());
        v.buildDrawingCache(true);
        Bitmap b = Bitmap.createBitmap(v.getDrawingCache());
        v.setDrawingCacheEnabled(false);
        return b;
    }

    /**
     * @brief Method to get the bitmap object from drawable.
     * @param drawable Current drawable.
     * @return Bitmap object.
     */
    private Bitmap drawableToBitmap(Drawable drawable) {
        Bitmap bitmap;
        if (drawable == null) {
            bitmap = null;
        } else if (drawable instanceof BitmapDrawable) {
            bitmap = ((BitmapDrawable) drawable).getBitmap();
        } else {
            bitmap = writeToBitmap(drawable);
        }
        return bitmap;
    }

    /**
     * @brief Method to get the bitmap object from drawable.
     * @param drawable Current drawable.
     * @return Bitmap object.
     */
    private Bitmap writeToBitmap(Drawable drawable) {
        Bitmap bitmap;
        int width;
        int height;
        if (mWidth != DEFAULT_MIN && mHeight != DEFAULT_MIN) {
            width = mWidth;
            height = mHeight;
        } else {
            width = drawable.getIntrinsicWidth();
            width = width > 0 ? width : 1;
            height = drawable.getIntrinsicHeight();
            height = height > 0 ? height : 1;
        }
        bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        if (mIsEnable) {
            drawable.setState(new int[] {android.R.attr.state_enabled});
        } else {
            drawable.setState(new int[]{});
        }
        final int saveCount = canvas.save();
        drawable.draw(canvas);
        canvas.restoreToCount(saveCount);
        return bitmap;
    }
}
