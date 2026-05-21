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
public class ChonBaoGiaVanChuyenSLA {
    
    // IP server đề thi
    private static final String EXAM_IP = "36.50.135.242";

    // Mã sinh viên
    private static final String STUDENT_CODE = "B22DCCN226";

    // qCode được cấp
    private static final String QCODE = "Ztue8yg0";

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

            String orderId = data.getString("orderId");
            double weightKg = data.getDouble("weightKg");
            int maxEtaDays = data.getInt("maxEtaDays");
            JSONArray quotes = data.getJSONArray("quotes");

            // =========================
            // FIND BEST QUOTE
            // =========================
            String bestCarrier = "";
            double bestTotalFee = Double.MAX_VALUE;
            int bestEtaDays = Integer.MAX_VALUE;
            double bestReliability = -1;

            for (int i = 0; i < quotes.length(); i++) {
                JSONObject quote = quotes.getJSONObject(i);

                String carrier = quote.getString("carrier");
                double baseFee = quote.getDouble("baseFee");
                double perKgFee = quote.getDouble("perKgFee");
                int etaDays = quote.getInt("etaDays");
                double reliability = quote.getDouble("reliability");

                // Chỉ xét SLA hợp lệ
                if (etaDays <= maxEtaDays) {

                    double totalFee = baseFee + (weightKg * perKgFee);
                    totalFee = round2(totalFee);

                    // Chọn phí thấp nhất
                    if (totalFee < bestTotalFee ||
                            (totalFee == bestTotalFee && reliability > bestReliability)) {

                        bestCarrier = carrier;
                        bestTotalFee = totalFee;
                        bestEtaDays = etaDays;
                        bestReliability = reliability;
                    }
                }
            }

            System.out.println("Order ID: " + orderId);
            System.out.println("Best Carrier: " + bestCarrier);
            System.out.println("Best Total Fee: " + bestTotalFee);
            System.out.println("ETA Days: " + bestEtaDays);

            // =========================
            // PREPARE ANSWER
            // =========================
            JSONObject answerJson = new JSONObject();
            answerJson.put("carrier", bestCarrier);
            answerJson.put("totalFee", bestTotalFee);
            answerJson.put("etaDays", bestEtaDays);

            // =========================
            // PHASE 2: SUBMIT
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



//Chọn báo giá vận chuyển phù hợp SLA
//Bạn cần chọn hãng vận chuyển tốt nhất cho một đơn hàng dựa trên dữ liệu JSON object được sinh ngẫu nhiên.
//
//Phase 1 - Lấy dữ liệu
//GET /api/rest/object?studentCode=<mã_sv>&qCode=<qAlias trong đề>
//Server trả về orderId, weightKg, maxEtaDays và danh sách quotes. Mỗi quote có carrier, baseFee, perKgFee, etaDays, reliability.
//
//Yêu cầu xử lý
//Chỉ xét quote có etaDays <= maxEtaDays.
//Tính totalFee = baseFee + weightKg * perKgFee, làm tròn 2 chữ số thập phân.
//Chọn quote có totalFee nhỏ nhất; nếu bằng nhau, chọn quote có reliability cao hơn.
//Phase 2 - Nộp kết quả
//POST /api/rest/object/submit
//{"studentCode":"<mã_sv>","qCode":"<qAlias trong đề>","requestId":"<requestId phase 1>","answer":{"carrier":"GHN","totalFee":12.34,"etaDays":3}}
