package com.example.android.core.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.example.android.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Utility class for image operations: loading, resizing, cropping, converting
 */
public class ImagesUtils {

    private static final int DEFAULT_RADIUS = 16;
    private static final int QUALITY = 85;

    /**
     * Load image into ImageView using Glide
     */
    public static void loadImage(@NonNull ImageView imageView, String url) {
        if (url == null || url.isEmpty()) {
            imageView.setImageResource(R.drawable.ic_image_placeholder);
            return;
        }
        Glide.with(imageView.getContext())
                .load(url)
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_error)
                .into(imageView);
    }

    /**
     * Load image with custom placeholder
     */
    public static void loadImage(@NonNull ImageView imageView, String url, int placeholderRes) {
        if (url == null || url.isEmpty()) {
            imageView.setImageResource(placeholderRes);
            return;
        }
        Glide.with(imageView.getContext())
                .load(url)
                .placeholder(placeholderRes)
                .error(placeholderRes)
                .into(imageView);
    }

    /**
     * Load circular image
     */
    public static void loadCircleImage(@NonNull ImageView imageView, String url) {
        if (url == null || url.isEmpty()) {
            loadImage(imageView, url, R.drawable.ic_person);
            return;
        }
        Glide.with(imageView.getContext())
                .load(url)
                .placeholder(R.drawable.ic_person)
                .error(R.drawable.ic_person)
                .circleCrop()
                .into(imageView);
    }

    /**
     * Load circular image with custom placeholder
     */
    public static void loadCircleImage(@NonNull ImageView imageView, String url, int placeholderRes) {
        if (url == null || url.isEmpty()) {
            imageView.setImageResource(placeholderRes);
            return;
        }
        Glide.with(imageView.getContext())
                .load(url)
                .placeholder(placeholderRes)
                .error(placeholderRes)
                .circleCrop()
                .into(imageView);
    }

    /**
     * Load image with rounded corners
     */
    public static void loadRoundedImage(@NonNull ImageView imageView, String url, int radius) {
        if (url == null || url.isEmpty()) {
            imageView.setImageResource(R.drawable.ic_image_placeholder);
            return;
        }
        Glide.with(imageView.getContext())
                .load(url)
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .transform(new RoundedCorners(radius))
                .into(imageView);
    }

    /**
     * Load image with center crop
     */
    public static void loadCenterCropImage(@NonNull ImageView imageView, String url) {
        if (url == null || url.isEmpty()) {
            imageView.setImageResource(R.drawable.ic_image_placeholder);
            return;
        }
        Glide.with(imageView.getContext())
                .load(url)
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .apply(new RequestOptions().centerCrop())
                .into(imageView);
    }

    /**
     * Load image without cache
     */
    public static void loadImageNoCache(@NonNull ImageView imageView, String url) {
        if (url == null || url.isEmpty()) {
            imageView.setImageResource(R.drawable.ic_image_placeholder);
            return;
        }
        Glide.with(imageView.getContext())
                .load(url)
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .skipMemoryCache(true)
                .into(imageView);
    }

    /**
     * Clear image view
     */
    public static void clearImage(@NonNull ImageView imageView) {
        Glide.with(imageView.getContext()).clear(imageView);
    }

    /**
     * Create temporary file for camera capture
     */
    public static File createTempImageFile(Context context) throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = context.getCacheDir();
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    /**
     * Get URI for file using FileProvider
     */
    public static Uri getUriForFile(Context context, File file) {
        return FileProvider.getUriForFile(context,
                context.getPackageName() + ".fileprovider", file);
    }

    /**
     * Resize bitmap to specified width while maintaining aspect ratio
     */
    public static Bitmap resizeBitmap(Bitmap bitmap, int maxWidth) {
        if (bitmap == null) return null;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width <= maxWidth) return bitmap;

        float ratio = (float) maxWidth / width;
        int newHeight = (int) (height * ratio);
        return Bitmap.createScaledBitmap(bitmap, maxWidth, newHeight, true);
    }

    /**
     * Resize bitmap to specified dimensions
     */
    public static Bitmap resizeBitmap(Bitmap bitmap, int width, int height) {
        if (bitmap == null) return null;
        return Bitmap.createScaledBitmap(bitmap, width, height, true);
    }

    /**
     * Compress image and save to file
     */
    public static boolean compressImage(String imagePath, String outputPath, int quality) {
        try {
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
            FileOutputStream out = new FileOutputStream(outputPath);
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out);
            out.flush();
            out.close();
            bitmap.recycle();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Compress image from URI
     */
    public static boolean compressImage(Context context, Uri uri, String outputPath, int maxWidth) {
        try {
            InputStream input = context.getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(input);
            input.close();

            if (bitmap == null) return false;

            bitmap = resizeBitmap(bitmap, maxWidth);

            FileOutputStream out = new FileOutputStream(outputPath);
            bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, out);
            out.flush();
            out.close();
            bitmap.recycle();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get file size in MB
     */
    public static double getFileSizeMB(String filePath) {
        File file = new File(filePath);
        return file.length() / (1024.0 * 1024.0);
    }

    /**
     * Check if file size exceeds limit
     */
    public static boolean isFileSizeExceeded(String filePath, int maxSizeMB) {
        return getFileSizeMB(filePath) > maxSizeMB;
    }

    /**
     * Rotate bitmap based on EXIF orientation
     */
    public static Bitmap rotateBitmap(Bitmap bitmap, String imagePath) {
        try {
            ExifInterface exif = new ExifInterface(imagePath);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, 0);
            Matrix matrix = new Matrix();
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
                matrix.postRotate(90);
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
                matrix.postRotate(180);
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
                matrix.postRotate(270);
            }
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        } catch (IOException e) {
            e.printStackTrace();
            return bitmap;
        }
    }

    /**
     * Delete file
     */
    public static boolean deleteFile(String filePath) {
        File file = new File(filePath);
        return file.exists() && file.delete();
    }

    /**
     * Check if file exists
     */
    public static boolean fileExists(String filePath) {
        return new File(filePath).exists();
    }

    /**
     * Load drawable resource into ImageView
     */
    public static void loadResource(@NonNull ImageView imageView, int resourceId) {
        imageView.setImageResource(resourceId);
    }

    /**
     * Load drawable resource with rounded corners
     */
    public static void loadRoundedResource(@NonNull ImageView imageView, int resourceId, int radius) {
        Glide.with(imageView.getContext())
                .load(resourceId)
                .transform(new RoundedCorners(radius))
                .into(imageView);
    }

    /**
     * Check if URL is valid image
     */
    public static boolean isValidImageUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        return url.matches(".*\\.(jpg|jpeg|png|gif|webp|bmp)$") ||
               url.startsWith("http://") || url.startsWith("https://");
    }
}
