/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package REST;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import org.json.JSONObject;

/**
 *
 * @author ASUS
 */

public class CheDuLieuNhayCamTrongLog {
   
    // IP server đề thi
    private static final String EXAM_IP = "36.50.135.242";

    // Mã sinh viên
    private static final String STUDENT_CODE = "B22DCCN226";

    // qCode được cấp
    private static final String QCODE = "T6jruRFJ";

    // Regex patterns
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("\\b0\\d{9}\\b");

    private static final Pattern TOKEN_PATTERN =
            Pattern.compile("token=[^\\s|]+");

    public static void main(String[] args) {
        try {
            // =========================
            // PHASE 1: GET DATA
            // =========================
            String getUrl = "http://" + EXAM_IP +
                    ":2230/api/rest/character?studentCode=" +
                    STUDENT_CODE + "&qCode=" + QCODE;

            String getResponse = sendGetRequest(getUrl);

            System.out.println("GET Response: " + getResponse);

            JSONObject responseJson = new JSONObject(getResponse);

            String requestId = responseJson.getString("requestId");
            String data = responseJson.getString("data");

            System.out.println("Original Data:");
            System.out.println(data);

            // =========================
            // PROCESS LOGS
            // =========================
            String[] logs = data.split("\\|\\|");

            for (int i = 0; i < logs.length; i++) {
                String line = logs[i];

                // Mask email
                line = EMAIL_PATTERN.matcher(line).replaceAll("[EMAIL]");

                // Mask phone
                line = PHONE_PATTERN.matcher(line).replaceAll("[PHONE]");

                // Mask token
                line = TOKEN_PATTERN.matcher(line).replaceAll("token=[TOKEN]");

                logs[i] = line;
            }

            // Ghép lại bằng ||
            String maskedResult = String.join("||", logs);

            System.out.println("Masked Result:");
            System.out.println(maskedResult);

            // =========================
            // PHASE 2: SUBMIT
            // =========================
            JSONObject submitJson = new JSONObject();
            submitJson.put("studentCode", STUDENT_CODE);
            submitJson.put("qCode", QCODE);
            submitJson.put("requestId", requestId);
            submitJson.put("answer", maskedResult);

            String postUrl = "http://" + EXAM_IP +
                    ":2230/api/rest/character/submit";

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
}



//Che dữ liệu nhạy cảm trong log sản xuất
//Bạn cần xử lý chuỗi log sinh ngẫu nhiên và che các thông tin nhạy cảm trước khi nộp lại cho judge.
//
//Phase 1 - Lấy dữ liệu
//GET /api/rest/character?studentCode=<mã_sv>&qCode=<qAlias trong đề>
//Server trả về data là nhiều dòng log nối với nhau bằng dấu ||. Mỗi dòng có thể chứa email, số điện thoại Việt Nam 10 chữ số bắt đầu bằng 0, và token dạng token=<giá_trị>.
//
//Yêu cầu xử lý
//Thay mọi email bằng [EMAIL].
//Thay mọi số điện thoại khớp mẫu 0xxxxxxxxx bằng [PHONE].
//Thay mọi token bằng token=[TOKEN].
//Giữ nguyên thứ tự các dòng log, nối kết quả bằng ||.
//Phase 2 - Nộp kết quả
//POST /api/rest/character/submit
//{"studentCode":"<mã_sv>","qCode":"<qAlias trong đề>","requestId":"<requestId phase 1>","answer":"INFO user=[EMAIL] phone=[PHONE] token=[TOKEN] action=checkout-10||..."}
//Không hardcode kết quả vì số dòng, nội dung email, số điện thoại, token và thứ tự log đều thay đổi theo từng request.
