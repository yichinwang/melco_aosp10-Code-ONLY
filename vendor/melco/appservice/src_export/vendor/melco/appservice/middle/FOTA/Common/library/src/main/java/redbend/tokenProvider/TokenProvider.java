/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.redbend.tokenProvider;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class TokenProvider {
    private Context mContext;

    // Default tokens which will be used if no token file is available.
    // Current tokens provided with RedBend delivery with
    // dl_tokens.txt, dm_tokens.txt, and data_upload_tokens.txt files
    private final String DEFAULT_DM_TOKEN = "Bearer eyJraWQiOiJLZXlJZCIsImFsZyI6IkhTMjU2In0.eyJzdWIiOiJTV00gUmVzb3VyY2UiLCJhdWQiOiJTV00tU2VydmVyIiwic2NwIjoic2MxIiwidmVyIjoiMSIsImlzcyI6Ik1CQiIsImNjaCI6IlZFSElDTEUiLCJ2aW4iOiIwOTg3NjUiLCJ0bnQiOiJBdWRpLERFIiwiZXhwIjoiMTU4ODQyNTQxNCIsImlhdCI6IjE1MDIwMjU0MTQiLCJzdHlwIjoiQVQifQ.kHFuugzKbRX9o0PBgahvycvHJB49l_zGQAFTadwKHjg";

    private final String DEFAULT_DL_TOKEN = "Bearer eyJraWQiOiJLZXlJZCIsImFsZyI6IkhTMjU2In0.eyJzdWIiOiJTV00gUmVzb3VyY2UiLCJhdWQiOiJTV00tU2VydmVyIiwic2NwIjoic2MxIiwidmVyIjoiMSIsImlzcyI6Ik1CQiIsImNjaCI6IlZFSElDTEUiLCJ2aW4iOiIwOTg3NjUiLCJ0bnQiOiJBdWRpLERFIiwiZXhwIjoiMTU4ODQyNTQxNCIsImlhdCI6IjE1MDIwMjU0MTQiLCJzdHlwIjoiQVQifQ.kHFuugzKbRX9o0PBgahvycvHJB49l_zGQAFTadwKHjg";

    private final String DEFAULT_DATA_UPLOAD_TOKEN = "Bearer eyJraWQiOiJLZXlJZCIsImFsZyI6IkhTMjU2In0.eyJzdWIiOiJTV00gUmVzb3VyY2UiLCJhdWQiOiJTV00tU2VydmVyIiwic2NwIjoic2MxIiwidmVyIjoiMSIsImlzcyI6Ik1CQiIsImNjaCI6IlZFSElDTEUiLCJ2aW4iOiIwOTg3NjUiLCJ0bnQiOiJBdWRpLERFIiwiZXhwIjoiMTU4ODQyNTQxNCIsImlhdCI6IjE1MDIwMjU0MTQiLCJzdHlwIjoiQVQifQ.kHFuugzKbRX9o0PBgahvycvHJB49l_zGQAFTadwKHjg";

    private final int DM_SESSION = 0;
    private final int DL_SESSION = 1;
    private final int DATA_UPLOAD_SESSION = 2;

    private final String DM_TOKEN_FILE = "dm_tokens.txt";
    private final String DL_TOKEN_FILE = "dl_tokens.txt";
    private final String DATA_UPLOAD_TOKEN_FILE = "data_upload_tokens.txt";

    private final int ETP_SUCCESS = 0;
    private final int ETP_ERROR = 4;

    private static final String TOKEN_ERROR_TAG = "error";

    private Map<Integer, String> mFileNamesMap = new HashMap<Integer, String>() {
            {
                put(DM_SESSION, DM_TOKEN_FILE);
                put(DL_SESSION, DL_TOKEN_FILE);
                put(DATA_UPLOAD_SESSION, DATA_UPLOAD_TOKEN_FILE);
            }
        };

    private Map<Integer, String> mDefaultTokensMap = new HashMap<Integer, String>() {
            {
                put(DM_SESSION, DEFAULT_DM_TOKEN);
                put(DL_SESSION, DEFAULT_DL_TOKEN);
                put(DATA_UPLOAD_SESSION, DEFAULT_DATA_UPLOAD_TOKEN);
            }
        };

    public TokenProvider(Context ctx) {
        mContext = ctx;
    }

    public void notify(int notificationType, int sessionType) {
    }

    public TokenProviderResponse tokenRequest(String id, int sessionType) {
        TokenProviderResponse response;

        response = generateToken(id, sessionType);

        return response;
    }

    private TokenProviderResponse generateToken(String id, int sessionType) {
        TokenProviderResponse tokenProviderResponse = new TokenProviderResponse();
        tokenProviderResponse.setResult(ETP_ERROR);

        String filesDir = MelcoPL.getFilesDir(mContext).toString();
        File tokenFile = new File(filesDir, mFileNamesMap.get(sessionType));

        // Return default token if token file does not exist
        if (!tokenFile.exists() || !tokenFile.canRead()) {
            return setDefaultToken(tokenProviderResponse, sessionType);
        }

        try (BufferedReader br =
             new BufferedReader(new FileReader(tokenFile))) {

            String rawToken;

            if ((rawToken = br.readLine()) != null) {
                if (rawToken.startsWith(TOKEN_ERROR_TAG)) {
                    String[] errors = rawToken.split(" ");
                    if (errors.length > 0) {
                        try {
                            int result = Integer.parseInt(errors[1]);
                            tokenProviderResponse.setResult(result);
                        } catch (NumberFormatException e) {
                        }
                        if (errors.length >= 2) {
                            try {
                                int sleep = Integer.parseInt(errors[2]);
                                Thread.sleep(sleep);
                            } catch (NumberFormatException e)  {
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        }
                    }
                } else {
                    tokenProviderResponse.setToken(rawToken);
                    tokenProviderResponse.setResult(ETP_SUCCESS);
                }
            }
        } catch (IOException e) {
        }

         // Set default token if any error has occurred
        if (tokenProviderResponse.getResult() != ETP_SUCCESS) {
            setDefaultToken(tokenProviderResponse, sessionType);
        }

        return tokenProviderResponse;
    }

    private TokenProviderResponse setDefaultToken(TokenProviderResponse tpr, int sessionType) {
        tpr.setResult(ETP_SUCCESS);
        tpr.setToken(mDefaultTokensMap.get(sessionType));
        return tpr;
    }
}
