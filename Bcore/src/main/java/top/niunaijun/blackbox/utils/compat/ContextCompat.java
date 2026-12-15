package top.niunaijun.blackbox.utils.compat;

import android.content.Context;
import android.content.ContextWrapper;
import android.util.*;

import black.android.app.BRContextImpl;
import black.android.app.BRContextImplKitkat;
import black.android.content.AttributionSourceStateContext;
import black.android.content.BRAttributionSource;
import black.android.content.BRAttributionSourceState;
import black.android.content.BRContentResolver;
import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.app.BActivityThread;
import top.niunaijun.blackbox.utils.Slog;


public class ContextCompat {
    public static final String TAG = "ContextCompat";

    public static void fixAttributionSourceState(Object obj, int uid) {
        Object mAttributionSourceState;
        if (obj != null && BRAttributionSource.get(obj)._check_mAttributionSourceState() != null) {
            mAttributionSourceState = BRAttributionSource.get(obj).mAttributionSourceState();

            AttributionSourceStateContext attributionSourceStateContext = BRAttributionSourceState.get(mAttributionSourceState);
            attributionSourceStateContext._set_packageName(BlackBoxCore.getHostPkg());
            attributionSourceStateContext._set_uid(uid);
            fixAttributionSourceState(BRAttributionSource.get(obj).getNext(), uid);
        }
    }

    /**
     * CameraService on Android 12+ receives the ContextImpl AttributionSource.
     * Use the host application's real AttributionSource (including its registered token)
     * rather than mutating a virtual package/UID pair while retaining the old token.
     */
    private static void fixContextAttributionSource(Context virtualContext) {
        try {
            Context hostContext = BlackBoxCore.getContext();
            if (hostContext == null || virtualContext == null) {
                Slog.w(TAG, "Cannot fix AttributionSource: host or virtual context is null");
                return;
            }

            while (hostContext instanceof ContextWrapper) {
                hostContext = ((ContextWrapper) hostContext).getBaseContext();
            }
            while (virtualContext instanceof ContextWrapper) {
                virtualContext = ((ContextWrapper) virtualContext).getBaseContext();
            }

            if (hostContext == null || virtualContext == null || hostContext == virtualContext) {
                return;
            }

            Object hostAttributionSource = BRContextImpl.get(hostContext).getAttributionSource();
            if (hostAttributionSource == null) {
                Slog.w(TAG, "Host ContextImpl returned a null AttributionSource");
                return;
            }

            BRContextImpl.get(virtualContext)._set_mAttributionSource(hostAttributionSource);

            Object installedAttributionSource = BRContextImpl.get(virtualContext).getAttributionSource();
            if (installedAttributionSource == hostAttributionSource) {
                Slog.i(TAG, "Camera AttributionSource mapped to host identity: "
                        + BlackBoxCore.getHostPkg() + " uid=" + BlackBoxCore.getHostUid());
            } else {
                Slog.w(TAG, "AttributionSource replacement could not be verified; applying field fallback");
                fixAttributionSourceState(installedAttributionSource, BlackBoxCore.getHostUid());
            }
        } catch (Throwable e) {
            Slog.w(TAG, "Failed to replace ContextImpl AttributionSource: " + e.getMessage());
            try {
                fixAttributionSourceState(BRContextImpl.get(virtualContext).getAttributionSource(),
                        BlackBoxCore.getHostUid());
            } catch (Throwable fallbackError) {
                Slog.w(TAG, "AttributionSource fallback also failed: " + fallbackError.getMessage());
            }
        }
    }

    public static void fix(Context context) {
        try {
            
            if (context == null) {
                Slog.w(TAG, "Context is null, skipping ContextCompat.fix");
                return;
            }
            
            int deep = 0;
            while (context instanceof ContextWrapper) {
                context = ((ContextWrapper) context).getBaseContext();
                deep++;
                if (deep >= 10) {
                    return;
                }
            }
            
            
            if (context == null) {
                Slog.w(TAG, "Base context is null after unwrapping, skipping ContextCompat.fix");
                return;
            }
            
            BRContextImpl.get(context)._set_mPackageManager(null);
            try {
                context.getPackageManager();
            } catch (Throwable e) {
                e.printStackTrace();
            }

            BRContextImpl.get(context)._set_mBasePackageName(BlackBoxCore.getHostPkg());
            BRContextImplKitkat.get(context)._set_mOpPackageName(BlackBoxCore.getHostPkg());
            
            try {
                BRContentResolver.get(context.getContentResolver())._set_mPackageName(BlackBoxCore.getHostPkg());
            } catch (Exception e) {
                Slog.w(TAG, "Failed to fix content resolver: " + e.getMessage());
            }

            if (BuildCompat.isS()) {
                fixContextAttributionSource(context);
            }
        } catch (Exception e) {
            Slog.e(TAG, "Error in ContextCompat.fix: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
