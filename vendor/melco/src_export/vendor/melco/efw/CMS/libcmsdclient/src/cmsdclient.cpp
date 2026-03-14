/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "cmsdclient.h"
#include "Socket.h"
#include <thread>
#include <memory>

using Socket = com::mitsubishielectric::ahu::common::Socket;

static const char *SERVER_SOCKET_NAME{"meaacmsd"};
static std::shared_ptr<Socket> socket_ = nullptr;

static std::shared_ptr<Socket> getSocket()
{
    if (socket_ == nullptr) {
        socket_ = std::make_shared<Socket>();
        socket_->connect(SERVER_SOCKET_NAME);
    }
    return socket_;
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_cms_cmsdclient_JniCallWrapperImpl_writeRawMessage(
    JNIEnv *env,
    jobject,
    jbyteArray buffer)
{
    std::shared_ptr<Socket> socket = getSocket();
    if (socket->valid()) {
        jbyte *rawArray = env->GetByteArrayElements(buffer, NULL);
        jint messageSize = env->GetArrayLength(buffer);
        std::vector<std::uint8_t> request(rawArray, rawArray + messageSize);
        socket->write(request);
        env->ReleaseByteArrayElements(buffer, rawArray, JNI_ABORT);
    }
}

JNIEXPORT jbyteArray JNICALL
Java_com_mitsubishielectric_ahu_efw_cms_cmsdclient_JniCallWrapperImpl_readRawMessage
(
    JNIEnv *env,
    jobject)
{
    std::shared_ptr<Socket> socket = getSocket();
    jbyteArray ret;
    if (!socket->valid()) {
        ret = env->NewByteArray(0);

    }
    else {
        std::vector<std::uint8_t> socketData = socket->read();
        jbyte rawArray[socketData.size()];
        std::copy(socketData.begin(), socketData.end(), rawArray);
        ret = env->NewByteArray(socketData.size());
        env->SetByteArrayRegion(ret, 0, socketData.size(), &rawArray[0]);
    }
    return ret;
}
