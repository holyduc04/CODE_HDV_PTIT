/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package REST;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONObject;

public class SumOfIntegers {

    // Thay bằng IP server đề bài cung cấp
    private static final String EXAM_IP = "36.50.135.242";

    // Thay bằng mã sinh viên của bạn
    private static final String STUDENT_CODE = "B22DCCN226";

    // Thay bằng qCode đề bài cấp
    private static final String QCODE = "qtNpia3Y";

    public static void main(String[] args) {
        try {
            // STEP 1: GET dữ liệu
            String getUrl = "http://" + EXAM_IP + ":2230/api/rest/data?studentCode="
                    + STUDENT_CODE + "&qCode=" + QCODE;

            String getResponse = sendGetRequest(getUrl);

            JSONObject responseJson = new JSONObject(getResponse);

            String requestId = responseJson.getString("requestId");
            JSONArray dataArray = responseJson.getJSONArray("data");

            // STEP 2: Tính tổng
            long sum = 0;
            for (int i = 0; i < dataArray.length(); i++) {
                sum += dataArray.getInt(i);
            }

            System.out.println("Request ID: " + requestId);
            System.out.println("Calculated Sum: " + sum);

            // STEP 3: POST kết quả
            JSONObject submitJson = new JSONObject();
            submitJson.put("studentCode", STUDENT_CODE);
            submitJson.put("qCode", QCODE);
            submitJson.put("requestId", requestId);
            submitJson.put("answer", sum);

            String postUrl = "http://" + EXAM_IP + ":2230/api/rest/data/submit";

            String postResponse = sendPostRequest(postUrl, submitJson.toString());

            System.out.println("Server Response: " + postResponse);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Hàm gửi GET request
    private static String sendGetRequest(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");

        return readResponse(conn);
    }

    // Hàm gửi POST request
    private static String sendPostRequest(String urlString, String jsonInput) throws IOException {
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

    // Hàm đọc response từ server
    private static String readResponse(HttpURLConnection conn) throws IOException {
        InputStream inputStream;

        if (conn.getResponseCode() >= 200 && conn.getResponseCode() < 300) {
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




//Một dịch vụ REST được triển khai trên server tại URL http://<Exam_IP>:2230/api/rest/data để xử lý các bài toán với dữ liệu nguyên thủy.
//
//Yêu cầu: Viết chương trình Java (REST client) để giao tiếp với DataService và thực hiện các công việc sau:
//
//Gửi HTTP GET request tới /api/rest/data?studentCode=<mã_sv>&qCode=<qCode trong đề bài> để nhận về một đối tượng JSON từ server.
//
//Response JSON có dạng:
//
//{
//  "requestId": "a1b2c3d4",
//  "data": [7602, 9136, 1090, 3431, 7830, 6179]
//}
//Thực hiện tính tổng của tất cả các phần tử trong danh sách số nguyên nhận được.
//
//Gửi HTTP POST request tới /api/rest/data/submit với body JSON:
//
//{
//  "studentCode": "B21DCCN001",
//  "qCode": "<qCode trong đề bài>",
//  "requestId": "a1b2c3d4",
//  "answer": 35268
//}
//Trong body JSON trên, trường "requestId": "a1b2c3d4" là requestId nhận được ở bước 1.
//
//Ví dụ: Nếu danh sách số nguyên nhận được là [1, 2, 3, 4, 5], chương trình client tính tổng là 15 và gửi "answer": 15.
//
//Kết thúc chương trình client. Server trả về {"status":"AC"} hoặc {"status":"WA"}.
