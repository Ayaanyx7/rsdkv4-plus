package com.decomp.rsdkv4;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;

import java.io.File;

import org.libsdl.app.*;


public class RSDKv4 extends SDLActivity {
    @Override
    protected void onStart() {
        super.onStart();
        checkStoragePermission();
        getBasePath();
    }

    //Idk what the hell "has multi window" is, but I do NOT have multiple windows and therefore DO wanna pause/resume these threads
    @Override
    protected void onPause() {
        super.onPause();
        
        if (mHasMultiWindow) {
            pauseNativeThread();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        
        if (mHasMultiWindow) {
            resumeNativeThread();
        }
    }

    private void checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                try {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                } catch (Exception e) {
                    startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
                }
            }
        } else {
            requestPermissions(new String[]{
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            }, 0);
        }
    }

    public String getBasePath() {
        File[] externalDirs = getExternalFilesDirs(null);
        String rootPath;

        if (externalDirs != null && externalDirs.length > 1 && externalDirs[1] != null) {
            String fullSdPath = externalDirs[1].getAbsolutePath();
            rootPath = fullSdPath.substring(0, fullSdPath.indexOf("/Android/data"));
        } else {
            rootPath = Environment.getExternalStorageDirectory().getAbsolutePath();
        }

        String p = rootPath + "/RSDK/s1f";
        new File(p).mkdirs();
        return p + "/";
    }
}
