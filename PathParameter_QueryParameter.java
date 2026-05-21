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

/**
 *
 * @author ASUS
 */
public class PathParameter_QueryParameter {
    
    // IP server đề thi
    private static final String EXAM_IP = "36.50.135.242";

    // Mã sinh viên
    private static final String STUDENT_CODE = "B22DCCN226";

    // qCode được cấp
    private static final String QCODE = "3WcpgAP5";

    public static void main(String[] args) {
        try {
            // =========================
            // PHASE 1: GET PRODUCT LIST
            // =========================
            String getUrl = "http://" + EXAM_IP +
                    ":2230/api/rest/path?studentCode=" +
                    STUDENT_CODE + "&qCode=" + QCODE;

            String getResponse = sendGetRequest(getUrl);

            System.out.println("GET Product List Response: " + getResponse);

            JSONObject responseJson = new JSONObject(getResponse);

            String requestId = responseJson.getString("requestId");
            JSONArray products = responseJson.getJSONArray("data");

            // =========================
            // CHOOSE VALID PRODUCT ID
            // =========================
            // Chọn sản phẩm đầu tiên
            JSONObject selectedProduct = products.getJSONObject(0);

            int productId = selectedProduct.getInt("id");
            String productName = selectedProduct.getString("name");

            System.out.println("Selected Product:");
            System.out.println("ID: " + productId);
            System.out.println("Name: " + productName);

            // =========================
            // PHASE 2: GET PRODUCT BY PATH PARAM
            // =========================
            String phase2Url = "http://" + EXAM_IP +
                    ":2230/api/rest/path/" + productId +
                    "?studentCode=" + STUDENT_CODE +
                    "&qCode=" + QCODE +
                    "&requestId=" + requestId +
                    "&currency=USD";

            System.out.println("Phase 2 URL: " + phase2Url);

            String phase2Response = sendGetRequest(phase2Url);

            System.out.println("Server Response: " + phase2Response);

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
//Bài tập này yêu cầu bạn sử dụng path parameter và query parameter để truy vấn một tài nguyên cụ thể trong danh sách sản phẩm.
//
//Giao thức
//Bước 1 — Lấy danh sách sản phẩm (GET):
//
//GET /api/rest/path?studentCode=<mã_sv>&qCode=<qAlias>
//Phản hồi:
//
//{
//  "requestId": "ghi01234",
//  "data": [
//    {"id": 1, "name": "Laptop", "priceVND": 15000000},
//    {"id": 2, "name": "Smartphone", "priceVND": 8500000},
//    {"id": 3, "name": "Tablet", "priceVND": 6200000}
//  ]
//}
//Bước 2 — Truy vấn sản phẩm theo ID (GET):
//
//GET /api/rest/path/{productId}?studentCode=<mã_sv>&qCode=<qAlias>&requestId=ghi01234&currency=USD
//Ví dụ: truy vấn sản phẩm có id=2:
//
//GET /api/rest/path/2?studentCode=B22DCCN001&qCode=<qAlias>&requestId=ghi01234&currency=USD
//Phản hồi khi đúng:
//
//{"status": "AC", "message": "..."}
//Yêu cầu
//Chọn bất kỳ id hợp lệ từ danh sách Phase 1 rồi đưa vào path.
//Truyền requestId từ Phase 1 qua query parameter.
//Truyền currency=USD qua query parameter.
//Endpoint Phase 2 chỉ chấp nhận phương thức GET.
