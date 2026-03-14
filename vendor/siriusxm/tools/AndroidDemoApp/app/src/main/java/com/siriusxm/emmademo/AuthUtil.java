package com.siriusxm.emmademo;

import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.UserCredentialsUsername;

public class AuthUtil {

    static void authenticate(ServiceManager serviceManager, AuthData authData) {
        UserCredentialsUsername userCredentialsUsername = new UserCredentialsUsername(authData.getUsername(), authData.getPassword());
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService != null) {
            userDataService.loginAccount(userCredentialsUsername);
        }
    }
}
