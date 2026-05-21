/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package REST;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 *
 * @author ASUS
 */
public class ChuKyHMACrequest {
    
    // =========================
    // CONFIG
    // =========================
    private static final String EXAM_IP = "36.50.135.242";
    
    private static final String STUDENT_CODE = "B22DCCN226";
    
    private static final String QCODE = "WSw5vetF";

    public static void main(String[] args) {
        try {

            HttpClient client = HttpClient.newHttpClient();

            // =========================
            // PHASE 1: GET
            // =========================
            String getUrl = "http://" + EXAM_IP
                    + ":2230/api/rest/header?studentCode="
                    + STUDENT_CODE
                    + "&qCode="
                    + QCODE;

            HttpRequest getRequest = HttpRequest.newBuilder()
                    .uri(URI.create(getUrl))
                    .GET()
                    .header("Accept", "application/json")
                    .build();

            HttpResponse<String> getResponse = client.send(
                    getRequest,
                    HttpResponse.BodyHandlers.ofString()
            );

            System.out.println("GET HTTP Code: " + getResponse.statusCode());
            System.out.println("GET Response: " + getResponse.body());

            JSONObject responseJson = new JSONObject(getResponse.body());

            String requestId = responseJson.getString("requestId");
            JSONObject data = responseJson.getJSONObject("data");

            String nonce = data.getString("nonce");
            String signingKey = data.getString("signingKey");
            JSONArray events = data.getJSONArray("events");

            // =========================
            // BUILD EVENTS STRING
            // =========================
            StringBuilder eventsBuilder = new StringBuilder();

            for (int i = 0; i < events.length(); i++) {
                if (i > 0) {
                    eventsBuilder.append("|");
                }
                eventsBuilder.append(events.getString(i));
            }

            String eventsString = eventsBuilder.toString();

            // =========================
            // BUILD PAYLOAD
            // =========================
            String payload = nonce
                    + ":"
                    + eventsString
                    + ":"
                    + STUDENT_CODE.toUpperCase();

            System.out.println("Payload: " + payload);

            // =========================
            // HMAC SHA256
            // =========================
            String signature = hmacSha256(signingKey, payload);

            System.out.println("X-Signature: " + signature);

            // =========================
            // PHASE 2: SUBMIT BODY
            // =========================
            JSONObject submitJson = new JSONObject();
            submitJson.put("studentCode", STUDENT_CODE);
            submitJson.put("qCode", QCODE);
            submitJson.put("requestId", requestId);

            String postUrl = "http://" + EXAM_IP
                    + ":2230/api/rest/header/submit";

            System.out.println("POST URL: " + postUrl);
            System.out.println("POST BODY: " + submitJson.toString());

            // =========================
            // PHASE 2: POST
            // =========================
            HttpRequest postRequest = HttpRequest.newBuilder()
                    .uri(URI.create(postUrl))
                    .POST(HttpRequest.BodyPublishers.ofString(
                            submitJson.toString()
                    ))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")

                    // Header bắt buộc
                    .header("X-Signature", signature)
                    .build();

            HttpResponse<String> postResponse = client.send(
                    postRequest,
                    HttpResponse.BodyHandlers.ofString()
            );

            System.out.println("POST HTTP Code: " + postResponse.statusCode());
            System.out.println("POST Response: " + postResponse.body());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================
    // HMAC SHA256 FUNCTION
    // =========================
    private static String hmacSha256(String key, String data) throws Exception {

        Mac sha256Hmac = Mac.getInstance("HmacSHA256");

        SecretKeySpec secretKey = new SecretKeySpec(
                key.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );

        sha256Hmac.init(secretKey);

        byte[] hashBytes = sha256Hmac.doFinal(
                data.getBytes(StandardCharsets.UTF_8)
        );

        StringBuilder hexString = new StringBuilder();

        for (byte b : hashBytes) {
            String hex = Integer.toHexString(0xff & b);

            if (hex.length() == 1) {
                hexString.append('0');
            }

            hexString.append(hex);
        }

        return hexString.toString();
    }
}


//Tính và gửi chữ ký HMAC-SHA256 qua header
//Bạn cần tạo chữ ký từ dữ liệu phase 1 và gửi chữ ký đó qua custom header khi submit.
//
//Phase 1 - Lấy dữ liệu ký
//GET /api/rest/header?studentCode=<mã_sv>&qCode=<qAlias trong đề>
//Server trả về nonce, signingKey và danh sách events.
//
//Yêu cầu xử lý
//Tạo payload theo đúng công thức:
//
//<nonce>:<event1>|<event2>|...|<eventN>:<STUDENT_CODE_IN_HOA>
//Tính chữ ký dạng hex lowercase bằng HmacSHA256(signingKey, payload).
//
//Phase 2 - Nộp chữ ký
//POST /api/rest/header/submit
//Header bắt buộc:
//
//X-Signature: <hmac_hex>
//{"studentCode":"<mã_sv>","qCode":"<qAlias trong đề>","requestId":"<requestId phase 1>"}
//Không dùng lại chữ ký của request khác vì nonce, signingKey và events thay đổi theo từng request.
