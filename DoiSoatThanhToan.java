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
public class DoiSoatThanhToan {

    // Thay bằng IP server đề thi
    private static final String EXAM_IP = "36.50.135.242";

    // Mã sinh viên
    private static final String STUDENT_CODE = "B22DCCN226";

    // qCode đề bài cấp (KHÔNG dùng Q2012)
    private static final String QCODE = "OvVvPB57";

    public static void main(String[] args) {
        try {
            // =========================
            // PHASE 1: GET DATA
            // =========================
            String getUrl = "http://" + EXAM_IP +
                    ":2230/api/rest/data?studentCode=" + STUDENT_CODE + "&qCode=" + QCODE;

            String getResponse = sendGetRequest(getUrl);

            System.out.println("GET Response: " + getResponse);

            JSONObject responseJson = new JSONObject(getResponse);

            String requestId = responseJson.getString("requestId");
            JSONArray transactions = responseJson.getJSONArray("data");

            double capturedTotal = 0.0;
            double refundedTotal = 0.0;
            int failedCount = 0;

            // =========================
            // PROCESS DATA
            // =========================
            for (int i = 0; i < transactions.length(); i++) {
                JSONObject transaction = transactions.getJSONObject(i);

                double amount = transaction.getDouble("amount");
                String status = transaction.getString("status");

                switch (status) {
                    case "CAPTURED":
                        capturedTotal += amount;
                        break;

                    case "REFUNDED":
                        refundedTotal += amount;
                        break;

                    case "FAILED":
                        failedCount++;
                        break;

                    case "PENDING":
                        // Không xử lý
                        break;
                }
            }

            double netTotal = capturedTotal - refundedTotal;

            // Làm tròn 2 chữ số
            capturedTotal = round2(capturedTotal);
            refundedTotal = round2(refundedTotal);
            netTotal = round2(netTotal);

            System.out.println("Captured Total: " + capturedTotal);
            System.out.println("Refunded Total: " + refundedTotal);
            System.out.println("Net Total: " + netTotal);
            System.out.println("Failed Count: " + failedCount);

            // =========================
            // PHASE 2: SUBMIT
            // =========================
            JSONObject answerJson = new JSONObject();
            answerJson.put("capturedTotal", capturedTotal);
            answerJson.put("refundedTotal", refundedTotal);
            answerJson.put("netTotal", netTotal);
            answerJson.put("failedCount", failedCount);

            JSONObject submitJson = new JSONObject();
            submitJson.put("studentCode", STUDENT_CODE);
            submitJson.put("qCode", QCODE);
            submitJson.put("requestId", requestId);
            submitJson.put("answer", answerJson);

            String postUrl = "http://" + EXAM_IP + ":2230/api/rest/data/submit";

            String postResponse = sendPostRequest(postUrl, submitJson.toString());

            System.out.println("Server Response: " + postResponse);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================
    // GET REQUEST
    // =========================
    private static String sendGetRequest(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");

        return readResponse(conn);
    }

    // =========================
    // POST REQUEST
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
    // ROUND 2 DECIMALS
    // =========================
    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}



//Đối soát giao dịch thanh toán
//Bạn cần viết client REST thực hiện quy trình 2 phase để xử lý một danh sách giao dịch thanh toán được sinh ngẫu nhiên theo từng request.
//
//Phase 1 - Lấy dữ liệu
//GET /api/rest/data?studentCode=<mã_sv>&qCode=<qAlias trong đề>
//Server trả về requestId và data là mảng JSON các giao dịch. Mỗi giao dịch có transactionId, amount, currency, status. Status có thể là CAPTURED, REFUNDED, FAILED, PENDING.
//
//Yêu cầu xử lý
//capturedTotal: tổng amount của giao dịch CAPTURED.
//refundedTotal: tổng amount của giao dịch REFUNDED.
//netTotal: capturedTotal - refundedTotal.
//failedCount: số giao dịch FAILED.
//Các giá trị tiền làm tròn 2 chữ số thập phân.
//
//Phase 2 - Nộp kết quả
//POST /api/rest/data/submit
//{
//  "studentCode": "<mã_sv>",
//  "qCode": "<qAlias trong đề>",
//  "requestId": "<requestId phase 1>",
//  "answer": {"capturedTotal": 123.45, "refundedTotal": 20.00, "netTotal": 103.45, "failedCount": 2}
//}
//Không dùng mã chuẩn Q2012 làm qCode khi gọi server. Dữ liệu thay đổi theo mỗi request, vì vậy client phải parse response và tính động.