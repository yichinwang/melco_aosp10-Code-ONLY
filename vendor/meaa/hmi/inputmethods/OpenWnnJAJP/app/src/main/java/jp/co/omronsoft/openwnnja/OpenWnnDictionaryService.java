package jp.co.omronsoft.openwnnja;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

/**
 * The class is Service class that performs IME dictionary operations.
 * When the service is bound, the dictionary operations API is called through IOpenWnnDictionaryService.
 */
public class OpenWnnDictionaryService extends Service {

    private WnnDictionary mWnnDictionary;

    /** Error code from jni when registering same word in the dictionary. */
    private static final int ERROR_ADD_SAME_WORD = -11;

    /** Error code from jni when registering more than the maximum in the dictionary. */
    private static final int ERROR_ADD_MAX_WORDS = -12;

    private IOpenWnnDictionaryService.Stub mStub = new IOpenWnnDictionaryService.Stub() {
        @Override
        public int addWord(int dicType, String reading, String word) throws RemoteException {
            /* Check if it is a defined dictionary. */
            if (dicType != IOpenWnnDictionaryService.WNN_DIC_TYPE_MEDIA && dicType != IOpenWnnDictionaryService.WNN_DIC_TYPE_PHONEBOOK) {
                return IOpenWnnDictionaryService.WNN_ERROR_INVALID_DICTYPE;
            }

            if (reading == null || reading.equals("")) {
                return IOpenWnnDictionaryService.WNN_ERROR_INVALID_READING;
            }

            if (word == null || word.equals("")) {
                return IOpenWnnDictionaryService.WNN_ERROR_INVALID_WORD;
            }

            OpenWnnJAJP openWnnJAJP = OpenWnnJAJP.getInstance();
            if (openWnnJAJP != null) {
                openWnnJAJP.closeDictionary();
                openWnnJAJP.requestHideSelf(0);
            }

            /* To add word to user dictionary.. */
            int result = mWnnDictionary.addWord(dicType, reading, word);
            switch (result) {
                case 0:
                    /* Successful word registration. */
                    break;
                case ERROR_ADD_SAME_WORD:
                    result = IOpenWnnDictionaryService.WNN_ERROR_ADD_SAME_WORD;
                    break;
                case ERROR_ADD_MAX_WORDS:
                    result = IOpenWnnDictionaryService.WNN_ERROR_ADD_MAX;
                    break;
                default:
                    result = IOpenWnnDictionaryService.WNN_ERROR_ADD_OTHER;
                    break;
            }
            return result;
        }

        @Override
        public int deleteWord(int dicType, String reading, String word) throws RemoteException {
            /* Check if it is a defined dictionary. */
            if (dicType != IOpenWnnDictionaryService.WNN_DIC_TYPE_MEDIA && dicType != IOpenWnnDictionaryService.WNN_DIC_TYPE_PHONEBOOK) {
                return IOpenWnnDictionaryService.WNN_ERROR_INVALID_DICTYPE;
            }

            if (reading == null || reading.equals("")) {
                return IOpenWnnDictionaryService.WNN_ERROR_INVALID_READING;
            }

            if (word == null || word.equals("")) {
                return IOpenWnnDictionaryService.WNN_ERROR_INVALID_WORD;
            }

            OpenWnnJAJP openWnnJAJP = OpenWnnJAJP.getInstance();
            if (openWnnJAJP != null) {
                openWnnJAJP.closeDictionary();
                openWnnJAJP.requestHideSelf(0);
            }

            /* To delete word from user dictionary. */
            int result = mWnnDictionary.deleteWord(dicType, reading, word);
            switch (result) {
                case 0:
                case IOpenWnnDictionaryService.WNN_ERROR_DELETE_UNREGISTERD:
                    /* Successful deletion of registered word or the word is not registered. */
                    break;
                default:
                    result = IOpenWnnDictionaryService.WNN_ERROR_DELETE_OTHER;
            }
            return result;
        }

        @Override
        public int deleteAllWord(int dicType) throws RemoteException {
            /* Check if it is a defined dictionary. */
            if (dicType != IOpenWnnDictionaryService.WNN_DIC_TYPE_MEDIA && dicType != IOpenWnnDictionaryService.WNN_DIC_TYPE_PHONEBOOK) {
                return IOpenWnnDictionaryService.WNN_ERROR_INVALID_DICTYPE;
            }

            OpenWnnJAJP openWnnJAJP = OpenWnnJAJP.getInstance();
            if (openWnnJAJP != null) {
                openWnnJAJP.closeDictionary();
                openWnnJAJP.requestHideSelf(0);
            }

            /* To delete all words of user dictionary. */
            int result = mWnnDictionary.deleteAllWord(dicType);
            switch (result) {
                case 0:
                    /* Successful deletion of all words. */
                    break;
                default:
                    result = IOpenWnnDictionaryService.WNN_ERROR_DELETE_ALL_OTHER;
            }
            return result;
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        if (mWnnDictionary == null) {
            mWnnDictionary = new OpenWnnDictionaryImpl();
        }

        /* To start OpenWnn dictionary. */
        mWnnDictionary.startUp(getApplicationContext());
        return mStub;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        /* To close OpenWnn dictionary. */
        mWnnDictionary.close();
        mWnnDictionary = null;
        return super.onUnbind(intent);
    }
}
