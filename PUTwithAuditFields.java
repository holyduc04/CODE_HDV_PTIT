/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package REST;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

/**
 *
 * @author ASUS
 */
public class PUTwithAuditFields {
    
    // IP server đề thi
    private static final String EXAM_IP = "36.50.135.242";

    // Mã sinh viên
    private static final String STUDENT_CODE = "B22DCCN226";

    // qCode được cấp
    private static final String QCODE = "QIYuwZCZ";

    public static void main(String[] args) {
        try {
            // =========================
            // PHASE 1: GET DATA
            // =========================
            String getUrl = "http://" + EXAM_IP +
                    ":2230/api/rest/method?studentCode=" +
                    STUDENT_CODE + "&qCode=" + QCODE;

            String getResponse = sendGetRequest(getUrl);

            System.out.println("GET Response: " + getResponse);

            JSONObject responseJson = new JSONObject(getResponse);

            String requestId = responseJson.getString("requestId");
            JSONObject data = responseJson.getJSONObject("data");

            System.out.println("Request ID: " + requestId);
            System.out.println("Original Data: " + data.toString());

            // =========================
            // PREPARE ANSWER
            // =========================
            JSONObject answerJson = new JSONObject();
            answerJson.put("status", "ACTIVE");
            answerJson.put("activatedBy", STUDENT_CODE);
            answerJson.put("auditNote", "manual-review-ok");

            JSONObject submitJson = new JSONObject();
            submitJson.put("studentCode", STUDENT_CODE);
            submitJson.put("qCode", QCODE);
            submitJson.put("answer", answerJson);

            // =========================
            // PHASE 2: PUT UPDATE
            // =========================
            String putUrl = "http://" + EXAM_IP +
                    ":2230/api/rest/method/" + requestId;

            String putResponse = sendPutRequest(putUrl, submitJson.toString());

            System.out.println("Server Response: " + putResponse);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================
    // SEND GET REQUEST
    // =========================
    private static String sendGetRequest(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");

        return readResponse(conn);
    }

    // =========================
    // SEND PUT REQUEST
    // =========================
    private static String sendPutRequest(String urlString, String jsonInput) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("PUT");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        return readResponse(conn);
    }

    // =========================
    // READ RESPONSE
    // =========================
    private static String readResponse(HttpURLConnection conn) throws Exception {
        InputStream inputStream;

        int responseCode = conn.getResponseCode();
        System.out.println("HTTP Response Code: " + responseCode);

        if (responseCode >= 200 && responseCode < 300) {
            inputStream = conn.getInputStream();
        } else {
            inputStream = conn.getErrorStream();
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                response.append(line.trim());
            }

            return response.toString();
        }
    }
}



//Mô tả
//Bạn cần xử lý bài toán cập nhật trạng thái tài khoản theo mô hình 2 phase và gửi đủ thông tin audit.
//
//Giao thức
//Bước 1 — Lấy dữ liệu (GET):
//
//GET /api/rest/method?studentCode=<mã_sv>&qCode=<qAlias trong đề>
//Bước 2 — Cập nhật (PUT):
//
//PUT /api/rest/method/{requestId}
//Body JSON:
//
//{
//  "studentCode": "B22DCCN001",
//  "qCode": "a7Lm2Pq9",
//  "answer": {
//    "status": "ACTIVE",
//    "activatedBy": "B22DCCN001",
//    "auditNote": "manual-review-ok"
//  }
//}
//Yêu cầu
//Phase 2 chỉ chấp nhận HTTP PUT.
//answer.status phải là ACTIVE.
//answer.activatedBy phải trùng với studentCode.
