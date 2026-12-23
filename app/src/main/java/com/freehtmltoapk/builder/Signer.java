package com.freehtmltoapk.builder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.X509Certificate;

/* JADX INFO: loaded from: classes.dex */
class Signer {
    private static final int CHUNK = 1048576;
    private static final int RSA_SHA256 = 259;

    Signer() {
    }

    static void sign(File file, File file2, PrivateKey privateKey, X509Certificate x509Certificate) throws Exception {
        RandomAccessFile randomAccessFile = new RandomAccessFile(file, "r");
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            byte[] bArr = new byte[22];
            randomAccessFile.seek(randomAccessFile.length() - 22);
            randomAccessFile.readFully(bArr);
            ByteBuffer byteBufferLe = le(bArr);
            if (byteBufferLe.getInt(0) != 101010256) {
                throw new IOException("Bad zip");
            }
            int i = byteBufferLe.getInt(12);
            int i2 = byteBufferLe.getInt(16);
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr2 = new byte[CHUNK];
            int i3 = 0;
            for (long[] jArr : new long[][]{new long[]{0, i2}, new long[]{i2, i}, new long[]{i2 + i, 22}}) {
                randomAccessFile.seek(jArr[0]);
                long j = jArr[1];
                while (j > 0) {
                    int iMin = (int) Math.min(j, 1048576L);
                    randomAccessFile.readFully(bArr2, 0, iMin);
                    messageDigest.update((byte) -91);
                    messageDigest.update(int32(iMin));
                    messageDigest.update(bArr2, 0, iMin);
                    byteArrayOutputStream.write(messageDigest.digest());
                    j -= (long) iMin;
                    i3++;
                }
            }
            messageDigest.update((byte) 90);
            messageDigest.update(int32(i3));
            byte[] bArrCat = cat(lp(lp(cat(int32(RSA_SHA256), lp(messageDigest.digest(byteArrayOutputStream.toByteArray()))))), lp(lp(x509Certificate.getEncoded())), lp(new byte[0]));
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(privateKey);
            signature.update(bArrCat);
            byte[] bArrLp = lp(lp(cat(lp(bArrCat), lp(lp(cat(int32(RSA_SHA256), lp(signature.sign())))), lp(x509Certificate.getPublicKey().getEncoded()))));
            long length = bArrLp.length + 12 + 8 + 16;
            byte[] bArrCat2 = cat(int64(length), int64(bArrLp.length + 4), int32(1896449818), bArrLp, int64(length), "APK Sig Block 42".getBytes("US-ASCII"));
            randomAccessFile.seek(0L);
            long j2 = i2;
            while (j2 > 0) {
                int iMin2 = (int) Math.min(j2, 1048576L);
                randomAccessFile.readFully(bArr2, 0, iMin2);
                fileOutputStream.write(bArr2, 0, iMin2);
                j2 -= (long) iMin2;
            }
            fileOutputStream.write(bArrCat2);
            byte[] bArr3 = new byte[i];
            randomAccessFile.readFully(bArr3);
            fileOutputStream.write(bArr3);
            byteBufferLe.putInt(16, bArrCat2.length + i2);
            fileOutputStream.write(bArr);
            fileOutputStream.close();
            randomAccessFile.close();
        } catch (Throwable th) {
            try {
                randomAccessFile.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    private static ByteBuffer le(byte[] bArr) {
        return ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
    }

    private static byte[] int32(int i) {
        byte[] bArr = new byte[4];
        le(bArr).putInt(i);
        return bArr;
    }

    private static byte[] int64(long j) {
        byte[] bArr = new byte[8];
        le(bArr).putLong(j);
        return bArr;
    }

    private static byte[] lp(byte[] bArr) throws IOException {
        return cat(int32(bArr.length), bArr);
    }

    private static byte[] cat(byte[]... bArr) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        for (byte[] bArr2 : bArr) {
            byteArrayOutputStream.write(bArr2);
        }
        return byteArrayOutputStream.toByteArray();
    }
}
