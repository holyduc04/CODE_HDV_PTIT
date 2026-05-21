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
public class CalculateFinalPrice {
   
    // Thay bằng IP server đề thi
    private static final String EXAM_IP = "36.50.135.242";

    // Mã sinh viên
    private static final String STUDENT_CODE = "B22DCCN226";

    // qCode được cấp
    private static final String QCODE = "AhEOJqlx";

    public static void main(String[] args) {
        try {
            // =========================
            // PHASE 1: GET DATA
            // =========================
            String getUrl = "http://" + EXAM_IP +
                    ":2230/api/rest/object?studentCode=" +
                    STUDENT_CODE + "&qCode=" + QCODE;

            String getResponse = sendGetRequest(getUrl);

            System.out.println("GET Response: " + getResponse);

            JSONObject responseJson = new JSONObject(getResponse);

            String requestId = responseJson.getString("requestId");
            JSONObject data = responseJson.getJSONObject("data");

            // Lấy dữ liệu object
            String name = data.getString("name");
            double price = data.getDouble("price");
            double taxRate = data.getDouble("taxRate");
            double discount = data.getDouble("discount");

            // =========================
            // CALCULATE FINAL PRICE
            // =========================
            double finalPrice = price *
                    (1 + taxRate / 100.0) *
                    (1 - discount / 100.0);

            // Làm tròn 2 chữ số
            finalPrice = round2(finalPrice);

            System.out.println("Name: " + name);
            System.out.println("Price: " + price);
            System.out.println("Tax Rate: " + taxRate);
            System.out.println("Discount: " + discount);
            System.out.println("Final Price: " + finalPrice);

            // =========================
            // PREPARE ANSWER JSON
            // =========================
            JSONObject answerJson = new JSONObject();
            answerJson.put("name", name);
            answerJson.put("price", price);
            answerJson.put("taxRate", taxRate);
            answerJson.put("discount", discount);
            answerJson.put("finalPrice", finalPrice);

            // =========================
            // SUBMIT
            // =========================
            JSONObject submitJson = new JSONObject();
            submitJson.put("studentCode", STUDENT_CODE);
            submitJson.put("qCode", QCODE);
            submitJson.put("requestId", requestId);
            submitJson.put("answer", answerJson);

            String postUrl = "http://" + EXAM_IP +
                    ":2230/api/rest/object/submit";

            String postResponse = sendPostRequest(postUrl, submitJson.toString());

            System.out.println("Server Response: " + postResponse);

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
    // SEND POST REQUEST
    // =========================
    private static String sendPostRequest(String urlString, String jsonInput) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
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

    // =========================
    // ROUND TO 2 DECIMALS
    // =========================
    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    } 
}



//Một dịch vụ REST được triển khai trên server tại URL http://<Exam_IP>:2230/api/rest/object để xử lý các bài toán với đối tượng.
//
//Yêu cầu: Viết chương trình Java (REST client) để giao tiếp với ObjectService và thực hiện các công việc sau:
//
//Gửi HTTP GET request tới /api/rest/object?studentCode=<mã_sv>&qCode=<qCode trong đề bài> để nhận về một đối tượng JSON từ server.
//
//Response JSON có dạng:
//
//{
//  "requestId": "m1n2o3p4",
//  "data": {
//    "name": "Laptop Pro",
//    "price": 100.0,
//    "taxRate": 10.0,
//    "discount": 5.0
//  }
//}
//Trong đó discount là phần trăm chiết khấu (%).
//
//Tính toán giá cuối cùng finalPrice theo công thức:
//
//finalPrice = price × (1 + taxRate / 100) × (1 - discount / 100)
//Gửi HTTP POST request tới /api/rest/object/submit với body JSON:
//
//{
//  "studentCode": "B21DCCN001",
//  "qCode": "<qCode trong đề bài>",
//  "requestId": "m1n2o3p4",
//  "answer": {
//    "name": "Laptop Pro",
//    "price": 100.0,
//    "taxRate": 10.0,
//    "discount": 5.0,
//    "finalPrice": 104.5
//  }
//}
//Trong body JSON trên, trường "requestId": "m1n2o3p4" là requestId nhận được ở bước 1.
//
//Ví dụ: price=100.0, taxRate=10.0, discount=5.0 -> finalPrice = 100 × 1.1 × 0.95 = 104.5
//
//Sai số cho phép: <= 0.01.
//
//Kết thúc chương trình client. Server trả về {"status":"AC"} hoặc {"status":"WA"}.
