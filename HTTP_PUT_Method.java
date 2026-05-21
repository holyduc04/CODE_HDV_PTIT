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
public class HTTP_PUT_Method {
    
    // IP server đề thi
    private static final String EXAM_IP = "36.50.135.242";

    // Mã sinh viên
    private static final String STUDENT_CODE = "B22DCCN226";

    // qCode được cấp
    private static final String QCODE = "dvVtBBFw";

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

            int id = data.getInt("id");
            String title = data.getString("title");
            String status = data.getString("status");

            System.out.println("Task ID: " + id);
            System.out.println("Title: " + title);
            System.out.println("Current Status: " + status);

            // =========================
            // PREPARE ANSWER
            // =========================
            JSONObject answerJson = new JSONObject();
            answerJson.put("status", "done");

            JSONObject submitJson = new JSONObject();
            submitJson.put("studentCode", STUDENT_CODE);
            submitJson.put("qCode", QCODE);
            submitJson.put("answer", answerJson);

            // =========================
            // PHASE 2: PUT SUBMIT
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
//Bài tập này yêu cầu bạn sử dụng phương thức HTTP PUT để cập nhật dữ liệu một tài nguyên. Bạn sẽ nhận dữ liệu ban đầu qua GET và gửi cập nhật qua PUT.
//
//Giao thức
//Bước 1 — Lấy dữ liệu (GET):
//
//GET /api/rest/method?studentCode=<mã_sv>&qCode=<qAlias>
//Phản hồi:
//
//{
//  "requestId": "abc12345",
//  "data": {
//    "id": 512,
//    "title": "Update task #7",
//    "status": "pending"
//  }
//}
//Bước 2 — Gửi cập nhật (PUT):
//
//PUT /api/rest/method/{requestId}
//Body JSON:
//
//{
//  "studentCode": "<mã_sv>",
//  "qCode": "<qAlias>",
//  "answer": {
//    "status": "done"
//  }
//}
//Phản hồi khi đúng:
//
//{"status": "AC", "message": "..."}
//Yêu cầu
//Endpoint Phase 2 chỉ chấp nhận phương thức PUT — gửi GET/POST sẽ nhận lỗi 405.
//Trường answer.status phải có giá trị "done".