package com.example.studysprint;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.net.Uri;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Resolves preset vector avatars and locally stored custom profile photos.
 */
public final class AvatarHelper {

    private static final int MAX_AVATAR_PX = 256;

    private AvatarHelper() {
    }

    public static void bindAvatar(Context context, ImageView imageView, String avatarValue) {
        if (avatarValue != null && avatarValue.startsWith("file:")) {
            String fileName = avatarValue.substring("file:".length());
            File file = new File(context.getFilesDir(), fileName);
            if (file.exists()) {
                Bitmap raw = BitmapFactory.decodeFile(file.getAbsolutePath());
                if (raw != null) {
                    imageView.setImageBitmap(toCircularBitmap(raw));
                    return;
                }
            }
        }
        imageView.setImageResource(getPresetDrawable(avatarValue));
    }

    public static int getPresetDrawable(String avatarValue) {
        if ("preset:bunny".equals(avatarValue)) {
            return R.drawable.ic_avatar_bunny;
        } else if ("preset:bear".equals(avatarValue)) {
            return R.drawable.ic_avatar_bear;
        } else if ("preset:frog".equals(avatarValue)) {
            return R.drawable.ic_avatar_frog;
        } else if ("preset:panda".equals(avatarValue)) {
            return R.drawable.ic_avatar_panda;
        }
        return R.drawable.ic_avatar_cat;
    }

    public static String saveUploadedAvatar(Context context, String email, Uri sourceUri) {
        try (InputStream boundsStream = context.getContentResolver().openInputStream(sourceUri)) {
            if (boundsStream == null) {
                return null;
            }
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(boundsStream, null, bounds);

            int sampleSize = 1;
            while (bounds.outWidth / sampleSize > MAX_AVATAR_PX * 2
                    || bounds.outHeight / sampleSize > MAX_AVATAR_PX * 2) {
                sampleSize *= 2;
            }

            try (InputStream decodeStream = context.getContentResolver().openInputStream(sourceUri)) {
                if (decodeStream == null) {
                    return null;
                }
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inSampleSize = sampleSize;
                Bitmap decoded = BitmapFactory.decodeStream(decodeStream, null, opts);
                if (decoded == null) {
                    return null;
                }

                Bitmap scaled = centerCropAndScale(decoded, MAX_AVATAR_PX);
                String safeEmail = email.trim().toLowerCase().replaceAll("[^a-z0-9]", "_");
                String fileName = "avatar_" + safeEmail + ".jpg";
                File outFile = new File(context.getFilesDir(), fileName);
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    scaled.compress(Bitmap.CompressFormat.JPEG, 88, fos);
                }
                return "file:" + fileName;
            }
        } catch (Exception e) {
            return null;
        }
    }

    private static Bitmap centerCropAndScale(Bitmap src, int size) {
        int dim = Math.min(src.getWidth(), src.getHeight());
        int x = (src.getWidth() - dim) / 2;
        int y = (src.getHeight() - dim) / 2;
        Bitmap square = Bitmap.createBitmap(src, x, y, dim, dim);
        return Bitmap.createScaledBitmap(square, size, size, true);
    }

    private static Bitmap toCircularBitmap(Bitmap src) {
        int size = Math.min(src.getWidth(), src.getHeight());
        Bitmap output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Rect rect = new Rect(0, 0, size, size);
        canvas.drawARGB(0, 0, 0, 0);
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(src, rect, rect, paint);
        return output;
    }
}
