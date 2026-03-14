/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <iostream>
#include <memory>
#include <string>
#include <android/log.h>

#include "extnetdclient.h"

// -I vendor/meaa/Common/libmeaacommon/include/
// daemon: out/target/product/msm8996/vendor/bin/
#include "Socket.h"

// Dont use namespace as it does not work with JNI
// namespace com { namespace mitsubishielectric { namespace ahu {

static const char *SERVER_SOCKET_NAME{"efwextnetd"};
static const char *EXEC_OK{"OK"};
static const char *EXEC_FAIL{"FAIL"};
static const std::string CMD_PREFIX_GARBAGE{"0 "};
static const int RET_OK = 0;
static const int RET_FAIL = -1;
static const int RET_FAIL_SOCK = -2;

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_extnetservice_extnetdclient_CppClient_sendcommand(
    JNIEnv *env, jobject obj, jstring instring) {
    std::unique_ptr<com::mitsubishielectric::ahu::common::Socket> socket =
        std::make_unique<com::mitsubishielectric::ahu::common::Socket>();

    if (!socket->connect(SERVER_SOCKET_NAME)) {
        return RET_FAIL_SOCK;
    }

    const char *cname =
        env->GetStringUTFChars(instring, NULL); // Java String to C Style string
    std::string name = CMD_PREFIX_GARBAGE + std::string(cname);

    std::vector<std::uint8_t> request(name.cbegin(), name.cend());

    int written = socket->write(request);
    env->ReleaseStringUTFChars(instring, cname);

    if (written <= 0 || written < (int)name.length()) {
        socket->disconnect();
        return RET_FAIL_SOCK;
    }

    std::vector<std::uint8_t> retdata = socket->read();
    std::string retstring{std::string(retdata.begin(), retdata.end()).c_str()};

    int r = obj ? RET_OK : RET_FAIL_SOCK;
    if (retstring == EXEC_OK) {
        r = RET_OK;
    } else if (retstring == EXEC_FAIL) {
        r = RET_FAIL;
    } else {
        try {
            r = std::stoi(retstring);
        }
        catch (const std::exception& e) {
            static const char* PREFIX = "extnetdclient";
            __android_log_print(ANDROID_LOG_INFO, PREFIX, e.what(), NULL);
        }
    }

    socket->disconnect();

    return r;
}

// } } }
