/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package jp.co.omronsoft.openwnncn;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class Constants {

    // Character codes for Gesture inputting
    public static final String KEY_CODE_EMPTY      = "";
    public static final String KEY_CODE_ENTER      = "\r";
    public static final String KEY_CODE_BACK_SPACE = "\u0008";
    public static final String KEY_CODE_SPACE      = "\u0020";
    public static final String KEY_CODE_TAB        = "\u0009";
    // Split character for handwriting recognition character candidates
    public static final String CAND_CHARA_SPLIT_CODE = "\u0009";

    // Handwriting recognition mode : Horizontal Joining Writing
    public static final int HANDWRITING_MODE_SENTENCE = 2;
    // Handwriting recognition mode : Overlap Writing
    public static final int HANDWRITING_MODE_SENTENCE_OVERLAP = 3;

    public static final int MAX_CANDIDATES = 300;
}
