/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diaghmi;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import androidx.core.content.ContextCompat;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;

import com.mitsubishielectric.ahu.appservice.diagservice.R;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComResidentDataInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComUtil;
import com.mitsubishielectric.ahu.appservice.diagservice.diagsystem.UserInterface;

public class DiagHmi extends Activity {

    //DiagHmiインスタンス
    private static DiagHmi sThisInstance;

    //DiagHmiインスタンス取得
    public static DiagHmi getInstance() {
        return sThisInstance;
    }

    @SuppressWarnings("RedundantCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //インスタンス確保
        sThisInstance = this;

        //パラメータ取得
        Intent intent = getIntent();
        int layout = intent.getIntExtra("layout", 0xff);
        int pict = intent.getIntExtra("pict", 0xff);
        ComUtil.outputDebug("layout:" + layout + " pict:" + pict);

        switch (layout) {
            case ComDefine.COM_DIAG_HMI_LAYOUT_KIND_DISPLAY:        //diaghmi_display_screen.xml
                //diaghmi_display_screen(ボタン無)
                setContentView(R.layout.diaghmi_display_screen);
                //diaghmi_display_screenに表示する画像設定
                ImageView imageDisplay = (ImageView) findViewById(R.id.image_display);
                switch (pict) {
                    case ComDefine.COM_DIAG_HMI_PICT_KIND_WHITE_RASTER:
                        imageDisplay.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.white_raster));
                        break;
                    case ComDefine.COM_DIAG_HMI_PICT_KIND_BLACK_RASTER:
                        imageDisplay.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.black_raster));
                        break;
                    case ComDefine.COM_DIAG_HMI_PICT_KIND_TEN_STEP:
                        imageDisplay.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ten_step));
                        break;
                    case ComDefine.COM_DIAG_HMI_PICT_KIND_Y_RAMP:
                        imageDisplay.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.y_ramp));
                        break;
                    case ComDefine.COM_DIAG_HMI_PICT_KIND_ONE_DOT_OBLIQUE:
                        imageDisplay.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.one_dot_oblique));
                        break;
                    default:
                        //範囲外エラー
                        ComUtil.outputDebug("[Error]Illegal value. pict:" + pict);
                        finish();
                        break;
                }
                break;
            case ComDefine.COM_DIAG_HMI_LAYOUT_KIND_TOUCH:          //diaghmi_touch_screen.xml
                //diaghmi_touch_screen.xml(ボタン有)
                setContentView(R.layout.diaghmi_touch_screen);

                ImageButton leftBtn = (ImageButton)findViewById(R.id.button_left);

                //結果からボタン画像を設定
                //現在の状態を取得
                Byte leftResult = ComResidentDataInfo.getInstance().getDiagTouchScreenTestLeftPointResult();
                if (leftResult.equals(ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NOT_OK)) {
                    //状態が「NOT OK / Not pressed」
                    //画像を「one」に設定
                    leftBtn.setImageResource(R.drawable.one);
                } else {
                    //状態が「OK」
                    //画像を「chkmark」に設定
                    leftBtn.setImageResource(R.drawable.chkmark);
                }

                //noinspection Convert2Lambda
                leftBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ComUtil.outputDebug("Left Btn Touch!!");
                        //Serviceへタッチイベントを通知
                        UserInterface userInterface = UserInterface.getInstance();
                        if (userInterface != null) {
                            //インスタンス取得成功
                            //現在の状態を取得
                            Byte result = ComResidentDataInfo.getInstance().getDiagTouchScreenTestLeftPointResult();
                            //noinspection StatementWithEmptyBody
                            if (result.equals(ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NOT_OK)) {
                                //押下前の状態が「NOT OK / Not pressed」
                                //画像を「chkmark」に設定
                                leftBtn.setImageResource(R.drawable.chkmark);
                                //状態を「NOT OK / Not pressed」→「OK」に変更
                                result = ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_OK;
                            } else {
                                /*
                                //押下前の状態が「OK」
                                //画像を「one」に設定
                                leftBtn.setImageResource(R.drawable.one);
                                //状態を「OK」→「NOT OK / Not pressed」に変更
                                result = ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NOT_OK;
                                */
                                //画像および状態を変更しない
                            }

                            //DiagHMIボタン(Left)押下
                            userInterface.onClickChangeButtonLeft(result);
                        } else {
                            //インスタンス取得失敗
                            ComUtil.outputDebug("[Error]UserInterface getInstance failed[Left]");
                        }
                    }
                });

                ImageButton rightBtn = (ImageButton)findViewById(R.id.button_right);

                //結果からボタン画像を設定
                //現在の状態を取得
                Byte rightResult = ComResidentDataInfo.getInstance().getDiagTouchScreenTestLeftPointResult();
                if (rightResult.equals(ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NOT_OK)) {
                    //状態が「NOT OK / Not pressed」
                    //画像を「two」に設定
                    rightBtn.setImageResource(R.drawable.two);
                } else {
                    //状態が「OK」
                    //画像を「chkmark」に設定
                    rightBtn.setImageResource(R.drawable.chkmark);
                }

                //noinspection Convert2Lambda
                rightBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ComUtil.outputDebug("Right Btn Touch!!");
                        //Serviceへタッチイベントを通知
                        UserInterface userInterface = UserInterface.getInstance();
                        if (userInterface != null) {
                            //インスタンス取得成功
                            //現在の状態を取得
                            Byte result = ComResidentDataInfo.getInstance().getDiagTouchScreenTestRightPointResult();
                            //noinspection StatementWithEmptyBody
                            if (result.equals(ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NOT_OK)) {
                                //押下前の状態が「NOT OK / Not pressed」
                                //画像を「chkmark」に設定
                                rightBtn.setImageResource(R.drawable.chkmark);
                                //状態を「NOT OK / Not pressed」→「OK」に変更
                                result = ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_OK;
                            } else {
                                /*
                                //押下前の状態が「OK」
                                //画像を「two」に設定
                                rightBtn.setImageResource(R.drawable.two);
                                //状態を「OK」→「NOT OK / Not pressed」に変更
                                result = ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NOT_OK;
                                */
                                //画像および状態を変更しない
                            }

                            //DiagHMIボタン(Right)押下
                            userInterface.onClickChangeButtonRight(result);
                        } else {
                            //インスタンス取得失敗
                            ComUtil.outputDebug("[Error]UserInterface getInstance failed[Right]");
                        }
                    }
                });
                break;
            default:                                                    //上記以外
                //範囲外エラー
                ComUtil.outputDebug("[Error]Illegal value. layout:" + layout);
                finish();
                break;
        }

        //画面が新規作成の場合のみ、DiagHMI表示(起動)完了をServiceへ通知する
        if (savedInstanceState == null) {
            //DiagHMI表示(起動)完了
            //ServiceへDiagHMI表示(起動)完了を通知
            UserInterface userInterface = UserInterface.getInstance();
            if (userInterface != null) {
                userInterface.onHmiCreate();
            } else {
                ComUtil.outputDebug("[Error]UserInterface getInstance failed[HMI]");
            }
        }
    }

    @Override
    public void finish() {
        super.finish();

        ComUtil.outputDebug("DiagHMI finish");
        //インスタンス破棄
        sThisInstance = null;
    }

    /**
     * Method used to notify when focus gained in activity to update screen.
     *
     * @param hasFocus : Whether activity has focus.
     * @see            "-"
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        } else {
            ComUtil.outputDebug("No focus on activity");
        }
    }

}
