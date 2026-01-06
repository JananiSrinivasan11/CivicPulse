package com.example.cp;

import android.app.Service;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Binder;
import android.os.IBinder;
import android.provider.MediaStore;
import android.util.Log;

import java.io.OutputStream;


public class ImageUploadService extends Service {

    private final IBinder binder = new LocalBinder();

    public class LocalBinder extends Binder {
        public ImageUploadService getService() {
            return ImageUploadService.this;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    /**
     * Save a bitmap image to the MediaStore and return its Uri
     *
     * @param bitmap Bitmap image to be saved
     * @return Uri of the saved image or null if failed
     */
    public Uri saveImageToMediaStore(Bitmap bitmap) {
        try {
            String displayName = "IMG_" + System.currentTimeMillis() + ".jpg";

            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, displayName);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Complaints");

            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

            if (uri != null) {
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    if (out != null) {
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
                        out.flush();
                        return uri;
                    }
                }
            }
        } catch (Exception e) {
            Log.e("ImageUploadService", "Failed to save image: " + e.getMessage());
        }

        return null;
    }
}
