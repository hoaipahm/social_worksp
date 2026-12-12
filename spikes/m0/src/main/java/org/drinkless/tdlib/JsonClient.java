package org.drinkless.tdlib;

/** JNI declarations matching the pinned TDLib JSONJava ABI. Loading is explicit. */
public final class JsonClient {
    private JsonClient() {}
    public static native int createClientId();
    public static native void send(int clientId, String request);
    public static native String receive(double timeout);
    public static native String execute(String request);
    public static native void setLogMessageHandler(int maxVerbosityLevel, LogMessageHandler handler);
    public interface LogMessageHandler {
        void onLogMessage(int verbosityLevel, String message);
    }
}
