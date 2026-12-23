package com.freehtmltoapk.builder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
class Ai {
    private static final String ENDPOINT = "https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions";
    private static final String[] MODELS = {"Qwen3-Coder-30B-A3B-Instruct", "gpt-oss-120b", "Meta-Llama-3_3-70B-Instruct", "gpt-oss-20b"};
    private static final String SYSTEM = "You build complete, polished mobile-first web apps from the user's description. Return exactly one complete HTML document with inline CSS and JavaScript, and no Markdown fences or explanation. Implement every requested interaction so buttons and forms actually work. Use accessible semantic HTML, readable responsive styling, touch-friendly controls, and sensible empty/error states. Keep the app self-contained and functional offline; do not use external libraries, services, or network requests unless the user explicitly asks for online functionality.";

    Ai() {
    }

    static String generate(String str) throws Exception {
        String str2;
        String[] strArr = MODELS;
        int length = strArr.length;
        int i = 0;
        String str3 = "";
        while (i < length) {
            JSONObject jSONObjectPut = new JSONObject().put("model", strArr[i]).put("max_tokens", 8000).put("messages", new JSONArray().put(new JSONObject().put("role", "system").put("content", SYSTEM)).put(new JSONObject().put("role", "user").put("content", str)));
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(ENDPOINT).openConnection();
            try {
                httpURLConnection.setConnectTimeout(20000);
                httpURLConnection.setReadTimeout(240000);
                httpURLConnection.setDoOutput(true);
                httpURLConnection.setRequestProperty("Content-Type", "application/json");
                OutputStream outputStream = httpURLConnection.getOutputStream();
                try {
                    outputStream.write(jSONObjectPut.toString().getBytes("UTF-8"));
                    if (outputStream != null) {
                        outputStream.close();
                    }
                    int responseCode = httpURLConnection.getResponseCode();
                    if (responseCode != 200) {
                        str2 = responseCode == 429 ? "The free AI is busy. Wait a minute and try again." : "The free AI returned error " + responseCode + ".";
                        httpURLConnection.disconnect();
                    } else {
                        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                        InputStream inputStream = httpURLConnection.getInputStream();
                        try {
                            Builder.copy(inputStream, byteArrayOutputStream, 5000000L);
                            if (inputStream != null) {
                                inputStream.close();
                            }
                            String strExtract = extract(new JSONObject(byteArrayOutputStream.toString("UTF-8")).getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content"));
                            if (strExtract != null) {
                                httpURLConnection.disconnect();
                                return strExtract;
                            }
                            str2 = "The AI did not return a complete app. Try a shorter, simpler description.";
                            httpURLConnection.disconnect();
                        } catch (Throwable th) {
                            if (inputStream != null) {
                                try {
                                    inputStream.close();
                                } catch (Throwable th2) {
                                    th.addSuppressed(th2);
                                }
                            }
                            throw th;
                        }
                    }
                    i++;
                    str3 = str2;
                } catch (Throwable th3) {
                    if (outputStream != null) {
                        try {
                            outputStream.close();
                        } catch (Throwable th4) {
                            th3.addSuppressed(th4);
                        }
                    }
                    throw th3;
                }
            } catch (Throwable th5) {
                httpURLConnection.disconnect();
                throw th5;
            }
        }
        throw new IOException(str3);
    }

    static String extract(String str) {
        String lowerCase = str.toLowerCase(Locale.ROOT);
        int iIndexOf = lowerCase.indexOf("<!doctype html");
        if (iIndexOf < 0) {
            iIndexOf = lowerCase.indexOf("<html");
        }
        int iLastIndexOf = lowerCase.lastIndexOf("</html>");
        if (iIndexOf < 0 || iLastIndexOf < iIndexOf) {
            return null;
        }
        return str.substring(iIndexOf, iLastIndexOf + 7);
    }
}
