/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <iostream>
#include <memory>
#include <string>

#include "cmsextnetdclient.h"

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

JNIEXPORT jlong JNICALL
Java_com_mitsubishielectric_ahu_efw_cms_networkcontroller_CppClient_create(
    JNIEnv*, jobject) {
    com::mitsubishielectric::ahu::common::Socket* socket
        = new com::mitsubishielectric::ahu::common::Socket();
    return (jlong)socket;
}

JNIEXPORT jboolean JNICALL
Java_com_mitsubishielectric_ahu_efw_cms_networkcontroller_CppClient_connect(
    JNIEnv*, jobject, jlong socketRef) {
    com::mitsubishielectric::ahu::common::Socket* socket
        = (com::mitsubishielectric::ahu::common::Socket*)socketRef;
    bool result = socket->connect(SERVER_SOCKET_NAME);
    return result;
 }

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_cms_networkcontroller_CppClient_disconnect(
    JNIEnv*, jobject, jlong socketRef) {
    com::mitsubishielectric::ahu::common::Socket* socket
            = (com::mitsubishielectric::ahu::common::Socket*)socketRef;
    socket->disconnect();
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_cms_networkcontroller_CppClient_delete(
    JNIEnv*, jobject, jlong socketRef) {
    com::mitsubishielectric::ahu::common::Socket* socket
            = (com::mitsubishielectric::ahu::common::Socket*)socketRef;
    delete socket;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_cms_networkcontroller_CppClient_sendcommand(
    JNIEnv* env, jobject obj, jlong socketRef, jstring instring) {
    com::mitsubishielectric::ahu::common::Socket* socket
        = (com::mitsubishielectric::ahu::common::Socket*)socketRef;

    const char *cname =
        env->GetStringUTFChars(instring, NULL);
    std::string name = CMD_PREFIX_GARBAGE + std::string(cname);

    std::vector<std::uint8_t> request(name.cbegin(), name.cend());
    int written = socket->write(request);
    env->ReleaseStringUTFChars(instring, cname);

    if (written <= 0 || written < (int)name.length()) {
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
        r = RET_FAIL_SOCK;
    }
    return r;
}

// } } }
