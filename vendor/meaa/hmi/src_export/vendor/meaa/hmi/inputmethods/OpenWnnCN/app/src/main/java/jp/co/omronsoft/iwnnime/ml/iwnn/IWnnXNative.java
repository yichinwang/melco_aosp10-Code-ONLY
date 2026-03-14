/*
 * Copyright (c) 2009 Sony Ericsson Mobile Communications AB. All rights reserved
 */
package jp.co.omronsoft.iwnnime.ml.iwnn;

/**
 * iWnn Native Interface Class IWnnXNative
 *
 * @author OMRON SOFTWARE Co., Ltd.
 */
public class IWnnXNative {
    public final static native long getInfo();
    public final static native int setActiveLang(long handle, int no, int gijitype);
    public final static native int setBookshelf(long handle, int no);
    public final static native int unmountDics(long handle, boolean writeoutdic);
    public final static native void destroy(long handle);
    public final static native int setInput(long handle, String str);
    public final static native String getInput(long handle);
    public final static native int setdicByConf(long handle, String conf_file, int conf_type, int input_type, String read_dic_dir_path, int enable_add_dic, Object asset);
    public final static native int setdicByConfApp(long handle, String conf_file, int conf_type, int input_type, String read_dic_dir_path, int enable_add_dic, Object iwnn_asset, Object app_asset);
    public final static native int setdicByConfHand(long handle, String conf_file, String bin_file, int language, int mode, int range, String wildcard, int enable_add_dic, Object iwnn_asset);
    public final static native int setHandwriteSetting(long handle, String bin_file, int language, int mode, int range, String wildcard);
    public final static native int init(long handle, String dirPath);
    public final static native int getState(long handle);
    public final static native int setState(long handle);
    public final static native void setStateSystem(long handle, int situation, int bias);
    public final static native int forecast(long handle, int minLen, int maxLen, int headConv, int multiSegConv);
    public final static native int select(long handle, int segment, int cand, int mode);
    public final static native int searchWord(long handle, int method, int order);
    public final static native String getWord(long handle, int index, int type);
    public final static native int addWord(long handle, String yomi, String repr, int pos, int dtype, int con, int mode);
    public final static native int deleteWord(long handle, int index);
    public final static native int deleteSearchWord(long handle, int index);
    public final static native int conv(long handle, int divide_pos);
    public final static native int noconv(long handle);
    public final static native String getWordStroke(long handle, int segment, int cand);
    public final static native String getWordString(long handle, int segment, int cand);
    public final static native String getSegmentStroke(long handle, int segment);
    public final static native String getSegmentString(long handle, int segment);
    public final static native int deleteDictionary(long handle, int type, int conf_type, int dictionary);
    public final static native int resetExtendedInfo(long handle, String fileName);
    public final static native int setFlexibleCharset(long handle, int charset, int keytype);
    public final static native int WriteOutDictionary(long handle, int dictype);
    public final static native int isLearnDictionary(long handle, int index);
    public final static native int isGijiResult(long handle, int index);
    public final static native int getCorrectDiff(long handle, int index);
    public final static native int getLengthInputCharacters(long handle, int index);
    public final static native int undo(long handle, int count);
    public final static native void emojiFilter(long handle, int enabled);
    public final static native void emailAddressFilter(long handle, int enabled);
    public final static native void splitWord(long handle, String input, int[] result);
    public final static native void getMorphemeWord(long handle, int index, String[] word);
    public final static native short getMorphemeHinsi(long handle, int index);
    public final static native void getMorphemeYomi(long handle, int index, String[] yomi);
    public final static native int deleteAdditionalDictionary(long handle, int type);
    public final static native int createAdditionalDictionary(long handle, int type);
    public final static native int saveAdditionalDictionary(long handle, int type);
    public final static native int deleteAutoLearningDictionary(long handle, int type);
    public final static native int createAutoLearningDictionary(long handle, int type);
    public final static native int saveAutoLearningDictionary(long handle, int type);
    public final static native void setDownloadDictionary(long handle, int index, String name,
            String file, int convertHigh, int convertBase, int predictHigh, int predictBase,
            int morphoHigh, int morphoBase, boolean cache, int limit);
    public final static native int refreshConfFile(long handle);
    public final static native int setServicePackageName(long handle, String packageName, String password);

    public final static native void decoemojiFilter(long handle, int enabled);
    public final static native int hasNonSupportCharacters(long handle, String str);
    public final static native void controlDecoEmojiDictionary(long handle, String id, String yomi, int hinsi, int control_flag);
    public final static native int checkDecoEmojiDictionary(long handle);
    public final static native int resetDecoEmojiDictionary(long handle);
    public final static native int checkDecoemojiDicset(long handle);
    public final static native int getgijistr(long handle, int devide_pos, int type);
    public final static native int deleteLearnDicDecoEmojiWord(long handle);
    public final static native int setGijiFilter(long handle, int[] type);
    public final static native int deleteDictionaryFile(String file);
    public final static native void nonSupportCharactersFilter(long handle, int enabled);
    public final static native int checkNameLength(String file, String name);
    public final static native int unmountLangDics(long handle, int conf_type, boolean writeout);
    public final static native int setCorrectionOptions(long handle, int correct_type, String fileName, Object asset);
    public final static native int setFlexibleSearchDefine(long handle, String fileName);
    public final static native int setFuzzyPinyinState(long handle, int state);
    public final static native int getWordSeparatePos(long handle, int cand, int[] separatePos);

	public final static native String recognizeHandwriting(long handle, short[] trace, String str);

    /**
     * Default constructor
     */
    public IWnnXNative() {
        super();
    }
}
