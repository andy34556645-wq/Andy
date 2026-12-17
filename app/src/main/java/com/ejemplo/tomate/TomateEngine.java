package com.ejemplo.tomate;

final class TomateEngine {
    static {
        System.loadLibrary("tomate_engine");
    }

    private long handle = nativeCreate();
    private final float[] frame = new float[4];

    float[] frame(float seconds, boolean talking) {
        if (handle != 0) nativeFrame(handle, seconds, talking, frame);
        return frame;
    }

    void close() {
        if (handle != 0) {
            nativeDestroy(handle);
            handle = 0;
        }
    }

    private static native long nativeCreate();
    private static native void nativeDestroy(long handle);
    private static native void nativeFrame(long handle, float seconds, boolean talking, float[] out);
}
