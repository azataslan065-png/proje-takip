package tr.azat.projepanosu;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;

/**
 * İndirilen APK'yı Android'in kurulum ekranına salt okunur verir.
 * Yalnız uygulamanın kendi indirme klasöründeki .apk dosyalarını açar; dışa kapalıdır,
 * kurulum ekranı geçici okuma izniyle erişir.
 */
public class ApkDosyasi extends ContentProvider {
    File dosya(Uri u) throws FileNotFoundException {
        String ad = u.getLastPathSegment();
        if (ad == null || ad.contains("/") || ad.contains("..") || !ad.toLowerCase().endsWith(".apk")) throw new FileNotFoundException();
        File f = new File(getContext().getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), ad);
        if (!f.exists()) throw new FileNotFoundException(ad);
        return f;
    }
    @Override public boolean onCreate() { return true; }
    @Override public String getType(Uri u) { return "application/vnd.android.package-archive"; }
    @Override public ParcelFileDescriptor openFile(Uri u, String mod) throws FileNotFoundException {
        return ParcelFileDescriptor.open(dosya(u), ParcelFileDescriptor.MODE_READ_ONLY);
    }
    @Override public Cursor query(Uri u, String[] sut, String s, String[] a, String sira) {
        try {
            File f = dosya(u);
            MatrixCursor c = new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE});
            c.addRow(new Object[]{f.getName(), f.length()});
            return c;
        } catch (FileNotFoundException e) { return null; }
    }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
