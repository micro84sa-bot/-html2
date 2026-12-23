package com.freehtmltoapk.builder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/* JADX INFO: loaded from: classes.dex */
public class Builder {
    static final long LIMIT = 104857600;

    public static void build(InputStream inputStream, File file, boolean z, String str, PrivateKey privateKey, X509Certificate x509Certificate, File file2, File file3, Properties properties, byte[] bArr) throws Exception {
        File file4 = new File(file2, "unsigned.apk");
        HashMap map = new HashMap();
        ZipInputStream zipInputStream = new ZipInputStream(inputStream);
        while (true) {
            try {
                ZipEntry nextEntry = zipInputStream.getNextEntry();
                if (nextEntry == null) {
                    break;
                }
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                copy(zipInputStream, byteArrayOutputStream, LIMIT);
                map.put(nextEntry.getName(), byteArrayOutputStream.toByteArray());
            } catch (Throwable th) {
                try {
                    zipInputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        }
        zipInputStream.close();
        ZipOutputStream zipOutputStream = new ZipOutputStream(new FileOutputStream(file4));
        try {
            byte[] bArr2 = (byte[]) map.get("resources.arsc");
            if (bArr2 != null) {
                ZipEntry zipEntry = new ZipEntry("resources.arsc");
                CRC32 crc32 = new CRC32();
                crc32.update(bArr2);
                zipEntry.setMethod(0);
                zipEntry.setSize(bArr2.length);
                zipEntry.setCrc(crc32.getValue());
                zipOutputStream.putNextEntry(zipEntry);
                zipOutputStream.write(bArr2);
            }
            HashMap map2 = new HashMap();
            map2.put("tmpl.pkg.name", packageName(str));
            map2.put("TMPL_LABEL", str);
            put(zipOutputStream, "AndroidManifest.xml", patch((byte[]) map.get("AndroidManifest.xml"), map2));
            for (Object obj : map.keySet()) {
                if (((String) obj).startsWith("res/")) {
                    put(zipOutputStream, (String) obj, bArr);
                }
            }
            put(zipOutputStream, "classes.dex", (byte[]) map.get("classes.dex"));
            ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream();
            properties.store(byteArrayOutputStream2, (String) null);
            put(zipOutputStream, "assets/_app.cfg", byteArrayOutputStream2.toByteArray());
            if (z) {
                addSite(zipOutputStream, file);
            } else {
                zipOutputStream.putNextEntry(new ZipEntry("assets/index.html"));
                FileInputStream fileInputStream = new FileInputStream(file);
                copy(fileInputStream, zipOutputStream, LIMIT);
                fileInputStream.close();
            }
            zipOutputStream.close();
            Signer.sign(file4, file3, privateKey, x509Certificate);
            file4.delete();
        } catch (Throwable th3) {
            try {
                zipOutputStream.close();
            } catch (Throwable th4) {
                th3.addSuppressed(th4);
            }
            throw th3;
        }
    }

    static String packageName(String str) {
        String strReplaceAll = str.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
        return "com.htmlapp.a" + Integer.toHexString(str.hashCode()) + (strReplaceAll.isEmpty() ? "" : ".a" + strReplaceAll);
    }

    private static void addSite(ZipOutputStream zipOutputStream, File file) throws IOException {
        ZipFile zipFile = new ZipFile(file);
        String str = null;
        try {
            Iterator it = Collections.list(zipFile.entries()).iterator();
            while (it.hasNext()) {
                String name = ((ZipEntry) it.next()).getName();
                if (name.startsWith("__MACOSX/") || name.indexOf(47) != name.lastIndexOf(47)) {
                    name = str;
                } else {
                    String strSubstring = name.substring(name.indexOf(47) + 1);
                    if ((!strSubstring.equals("index.html") && !strSubstring.equals("index.htm")) || (str != null && name.indexOf(47) >= 0)) {
                        name = str;
                    }
                }
                str = name;
            }
            if (str == null) {
                throw new IOException("No index.html found. Put it at the ZIP root or one folder down.");
            }
            String strSubstring2 = str.substring(0, str.lastIndexOf(47) + 1);
            long jCopy = 0;
            for (ZipEntry zipEntry : Collections.list(zipFile.entries())) {
                String name2 = zipEntry.getName();
                if (!zipEntry.isDirectory() && name2.startsWith(strSubstring2) && !name2.startsWith("__MACOSX/")) {
                    String strSubstring3 = name2.equals(str) ? "index.html" : name2.substring(strSubstring2.length());
                    if (strSubstring3.startsWith("/") || ("/" + strSubstring3 + "/").contains("/../")) {
                        throw new IOException("Unsafe path in ZIP: " + name2);
                    }
                    if (name2.equals(str) || !strSubstring3.equals("index.html")) {
                        zipOutputStream.putNextEntry(new ZipEntry("assets/" + strSubstring3));
                        InputStream inputStream = zipFile.getInputStream(zipEntry);
                        jCopy += copy(inputStream, zipOutputStream, LIMIT - jCopy);
                        if (inputStream != null) {
                            inputStream.close();
                        }
                    }
                }
            }
            zipFile.close();
        } catch (Throwable th) {
            try {
                zipFile.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    static void unpack(File file, File file2) throws IOException {
        File file3 = new File(file2, "_site.zip");
        ZipOutputStream zipOutputStream = new ZipOutputStream(new FileOutputStream(file3));
        try {
            addSite(zipOutputStream, file);
            zipOutputStream.close();
            ZipFile zipFile = new ZipFile(file3);
            try {
                for (ZipEntry zipEntry : Collections.list(zipFile.entries())) {
                    File file4 = new File(file2, zipEntry.getName().substring("assets/".length()));
                    file4.getParentFile().mkdirs();
                    InputStream inputStream = zipFile.getInputStream(zipEntry);
                    try {
                        FileOutputStream fileOutputStream = new FileOutputStream(file4);
                        try {
                            copy(inputStream, fileOutputStream, LIMIT);
                            fileOutputStream.close();
                            if (inputStream != null) {
                                inputStream.close();
                            }
                        } catch (Throwable th) {
                            try {
                                fileOutputStream.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                            throw th;
                        }
                    } catch (Throwable th3) {
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            } catch (Throwable th4) {
                                th3.addSuppressed(th4);
                            }
                        }
                        throw th3;
                    }
                }
                zipFile.close();
                file3.delete();
            } catch (Throwable th5) {
                try {
                    zipFile.close();
                } catch (Throwable th6) {
                    th5.addSuppressed(th6);
                }
                throw th5;
            }
        } catch (Throwable th7) {
            try {
                zipOutputStream.close();
            } catch (Throwable th8) {
                th7.addSuppressed(th8);
            }
            throw th7;
        }
    }

    static long copy(InputStream inputStream, OutputStream outputStream, long j) throws IOException {
        byte[] bArr = new byte[65536];
        long j2 = 0;
        while (true) {
            int i = inputStream.read(bArr);
            if (i > 0) {
                j2 += (long) i;
                if (j2 > j) {
                    throw new IOException("Website is larger than 100 MB.");
                }
                outputStream.write(bArr, 0, i);
            } else {
                return j2;
            }
        }
    }

    private static void put(ZipOutputStream zipOutputStream, String str, byte[] bArr) throws IOException {
        zipOutputStream.putNextEntry(new ZipEntry(str));
        zipOutputStream.write(bArr);
    }

    static byte[] patch(byte[] bArr, Map<String, String> map) throws IOException {
        ByteBuffer byteBufferOrder = ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
        int i = byteBufferOrder.getInt(12);
        int i2 = byteBufferOrder.getInt(16);
        if ((byteBufferOrder.getInt(24) & 256) == 0 && byteBufferOrder.getInt(20) == 0) {
            int i3 = byteBufferOrder.getInt(28) + 8;
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            int[] iArr = new int[i2];
            for (int i4 = 0; i4 < i2; i4++) {
                int i5 = i3 + byteBufferOrder.getInt((i4 * 4) + 36);
                String str = new String(bArr, i5 + 2, (byteBufferOrder.getShort(i5) & 65535) * 2, "UTF-16LE");
                if (map.containsKey(str)) {
                    str = map.get(str);
                }
                iArr[i4] = byteArrayOutputStream.size();
                byteArrayOutputStream.write(str.length() & 255);
                byteArrayOutputStream.write(str.length() >> 8);
                byteArrayOutputStream.write(str.getBytes("UTF-16LE"));
                byteArrayOutputStream.write(0);
                byteArrayOutputStream.write(0);
            }
            while (byteArrayOutputStream.size() % 4 != 0) {
                byteArrayOutputStream.write(0);
            }
            int size = (i2 * 4) + 28 + byteArrayOutputStream.size();
            ByteBuffer byteBufferOrder2 = ByteBuffer.allocate((bArr.length - i) + size).order(ByteOrder.LITTLE_ENDIAN);
            byteBufferOrder2.put(bArr, 0, 36);
            byteBufferOrder2.putInt(4, byteBufferOrder2.capacity());
            byteBufferOrder2.putInt(12, size);
            byteBufferOrder2.putInt(28, (i2 * 4) + 28);
            for (int i6 : iArr) {
                byteBufferOrder2.putInt(i6);
            }
            byteBufferOrder2.put(byteArrayOutputStream.toByteArray());
            byteBufferOrder2.put(bArr, i + 8, (bArr.length - 8) - i);
            return byteBufferOrder2.array();
        }
        throw new IOException("Unexpected template manifest format");
    }
}
