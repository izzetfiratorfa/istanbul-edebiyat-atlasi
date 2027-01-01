package com.norajans26a.edebiyatatlasi;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;

/** Paylaşılan kart görsellerini ve pasaport dosyasını başka uygulamalara okutur (yalnızca cache/paylas). */
public class PaylasSaglayici extends ContentProvider {
    File dosya(Uri u) throws FileNotFoundException {
        String ad = u.getLastPathSegment();
        if (ad == null || ad.contains("/") || ad.contains("..")) throw new FileNotFoundException();
        File f = new File(new File(getContext().getCacheDir(), "paylas"), ad);
        if (!f.exists()) throw new FileNotFoundException();
        return f;
    }
    @Override public boolean onCreate() { return true; }
    @Override public String getType(Uri u) {
        String ad = u.getLastPathSegment();
        return ad != null && ad.endsWith(".json") ? "application/json" : "image/png";
    }
    @Override public ParcelFileDescriptor openFile(Uri u, String mod) throws FileNotFoundException {
        return ParcelFileDescriptor.open(dosya(u), ParcelFileDescriptor.MODE_READ_ONLY);
    }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) {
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
