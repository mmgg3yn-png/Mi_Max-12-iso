#include <jni.h>

// This bridge deliberately reports unavailable until a real QEMU system-emulation
// backend is built and linked. It must never claim that an ISO is running by itself.
extern "C" JNIEXPORT jboolean JNICALL
Java_com_mimax_xpplayer_MainActivity_nativeIsQemuReady(JNIEnv*, jclass) {
    return JNI_FALSE;
}
