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
public class HTTP_Header_X_Checksum {
    
    // IP server đề thi
    private static final String EXAM_IP = "36.50.135.242";

    // Mã sinh viên
    private static final String STUDENT_CODE = "B22DCCN226";

    // qCode được cấp
    private static final String QCODE = "Zi0fuh7Q";

    public static void main(String[] args) {
        try {
            // =========================
            // PHASE 1: GET DATA
            // =========================
            String getUrl = "http://" + EXAM_IP +
                    ":2230/api/rest/header?studentCode=" +
                    STUDENT_CODE + "&qCode=" + QCODE;

            HttpURLConnection getConn = createConnection(getUrl, "GET");

            // Đọc body
            String getResponse = readResponse(getConn);

            // Đọc header X-Checksum
            String checksum = getConn.getHeaderField("X-Checksum");

            System.out.println("GET Response: " + getResponse);
            System.out.println("X-Checksum: " + checksum);

            JSONObject responseJson = new JSONObject(getResponse);

            String requestId = responseJson.getString("requestId");

            // =========================
            // PREPARE SUBMIT JSON
            // =========================
            JSONObject submitJson = new JSONObject();
            submitJson.put("studentCode", STUDENT_CODE);
            submitJson.put("qCode", QCODE);
            submitJson.put("requestId", requestId);

            // =========================
            // PHASE 2: POST SUBMIT
            // =========================
            String postUrl = "http://" + EXAM_IP +
                    ":2230/api/rest/header/submit";

            String postResponse = sendPostWithHeader(
                    postUrl,
                    submitJson.toString(),
                    checksum
            );

            System.out.println("Server Response: " + postResponse);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================
    // CREATE CONNECTION
    // =========================
    private static HttpURLConnection createConnection(String urlString, String method) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod(method);
        conn.setRequestProperty("Accept", "application/json");

        return conn;
    }

    // =========================
    // SEND POST WITH HEADER
    // =========================
    private static String sendPostWithHeader(String urlString, String jsonInput, String checksum) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");

        // Gửi lại header bắt buộc
        conn.setRequestProperty("X-Checksum", checksum);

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


//
//Mô tả
//Bài tập này yêu cầu bạn đọc một custom HTTP response header (X-Checksum) từ phản hồi Phase 1 và gửi lại giá trị đó trong request header ở Phase 2.
//
//Giao thức
//Bước 1 — Lấy dữ liệu (GET):
//
//GET /api/rest/header?studentCode=<mã_sv>&qCode=<qAlias>
//Phản hồi (body):
//
//{
//  "requestId": "def56789",
//  "data": [3421, 7890, 1234, 5678, 9012, 3456]
//}
//Phản hồi (header):
//
//X-Checksum: a3f2c1...  (SHA-256 của danh sách số)
//Bước 2 — Gửi đáp án (POST):
//
//POST /api/rest/header/submit
//Body JSON:
//
//{
//  "studentCode": "<mã_sv>",
//  "qCode": "<qAlias>",
//  "requestId": "def56789"
//}
//Request header bắt buộc:
//
//X-Checksum: a3f2c1...  (giá trị đọc từ Phase 1)
//Phản hồi khi đúng:
//
//{"status": "AC", "message": "..."}
//Yêu cầu
//Đọc giá trị header X-Checksum từ phản hồi Phase 1.
//Gửi lại đúng giá trị đó trong request header X-Checksum ở Phase 2.
//Không cần tính SHA-256 thủ công — chỉ cần truyền lại giá trị đã nhận.