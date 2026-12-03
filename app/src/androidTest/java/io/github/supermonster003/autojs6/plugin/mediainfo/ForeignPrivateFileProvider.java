package io.github.supermonster003.autojs6.plugin.mediainfo;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.regex.Pattern;

/**
 * Serves files from the test APK's own private directory.
 * <p>
 * Android runs this provider in the test APK's process under the test APK's own uid, not in the
 * instrumented plugin process. A descriptor returned here is therefore readable by the plugin, but its
 * {@code /proc/self/fd} path cannot be opened again by the plugin, just like a file in a private
 * directory of the AutoJs6 host (SELinux denies {@code open} across apps). Files are made readable
 * for everyone before reading, so a permission check on the path alone still succeeds, as it does for
 * the host files that exposed the problem.
 * <p>
 * Written in Java so that the test APK process does not depend on the Kotlin runtime.
 */
public final class ForeignPrivateFileProvider extends ContentProvider {

    private static final Pattern SAFE_FILE_NAME = Pattern.compile("[A-Za-z0-9._-]{1,64}");

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File file = resolve(uri);
        if (!"r".equals(mode)) {
            return ParcelFileDescriptor.open(file, ParcelFileDescriptor.parseMode(mode));
        }
        if (!file.isFile() || !file.setReadable(true, false)) {
            throw new FileNotFoundException("Cannot share " + file.getName() + " for reading");
        }
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return resolve(uri).delete() ? 1 : 0;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }

    private File resolve(Uri uri) {
        String name = uri.getLastPathSegment();
        if (name == null || !SAFE_FILE_NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("Unsupported file name: " + uri);
        }
        return new File(getContext().getFilesDir(), name);
    }
}
