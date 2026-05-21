/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package REST;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONObject;

/**
 *
 * @author ASUS
 */
public class HeaderSignatureReplay_XChecksum {
    
    // =========================
    // CONFIG
    // =========================
    private static final String EXAM_IP = "36.50.135.242";
    
    private static final String STUDENT_CODE = "B22DCCN226";
    
    private static final String QCODE = "r5mkVafU";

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
            System.out.println("GET Response Body: " + getResponse.body());

            // Đọc header X-Checksum
            String checksum = getResponse.headers()
                    .firstValue("X-Checksum")
                    .orElse("");

            System.out.println("X-Checksum: " + checksum);

            // Parse JSON body
            JSONObject responseJson = new JSONObject(getResponse.body());
            String requestId = responseJson.getString("requestId");

            System.out.println("Request ID: " + requestId);

            // =========================
            // PHASE 2: PREPARE BODY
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
            // PHASE 2: POST SUBMIT
            // =========================
            HttpRequest postRequest = HttpRequest.newBuilder()
                    .uri(URI.create(postUrl))
                    .POST(HttpRequest.BodyPublishers.ofString(
                            submitJson.toString()
                    ))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")

                    // Header bắt buộc
                    .header("X-Checksum", checksum)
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
}



//Mô tả
//Bạn cần đọc chữ ký checksum từ response header ở phase 1 và gửi lại đúng trong request header ở phase 2.
//
//Giao thức
//Bước 1 — Lấy dữ liệu (GET):
//
//GET /api/rest/header?studentCode=<mã_sv>&qCode=<qAlias trong đề>
//Response header:
//
//X-Checksum: 8a3d8b4f9b4b77a90a0a9f9f43f2c43f2ce28f562e0b1726b5405c8c2512de67
//Bước 2 — Submit (POST):
//
//POST /api/rest/header/submit
//Header bắt buộc:
//
//X-Checksum: <giá trị đọc từ phase 1>
//Body JSON:
//
//{
//  "studentCode": "B22DCCN001",
//  "qCode": "k9T2uV5m",
//  "requestId": "x2Q8p4Lm"
//}
//Yêu cầu
//Đọc đúng và gửi lại đúng header X-Checksum.
//Body phải có đủ studentCode, qCode, requestId.
