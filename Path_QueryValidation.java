/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package REST;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 *
 * @author ASUS
 */
public class Path_QueryValidation {
    
    // =========================
    // CONFIG
    // =========================
    private static final String EXAM_IP = "36.50.135.242";
    
    private static final String STUDENT_CODE = "B22DCCN226";
    
    private static final String QCODE = "2Zy6IrCq";

    public static void main(String[] args) {
        try {

            HttpClient client = HttpClient.newHttpClient();

            // =========================
            // PHASE 1: GET INVOICE LIST
            // =========================
            String getUrl = "http://" + EXAM_IP
                    + ":2230/api/rest/path?studentCode="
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

            System.out.println("PHASE 1 HTTP Code: " + getResponse.statusCode());
            System.out.println("PHASE 1 Response: " + getResponse.body());

            JSONObject responseJson = new JSONObject(getResponse.body());

            String requestId = responseJson.getString("requestId");
            JSONArray invoices = responseJson.getJSONArray("data");

            // =========================
            // CHỌN 1 INVOICE HỢP LỆ
            // =========================
            JSONObject selectedInvoice = invoices.getJSONObject(0);

            int invoiceId = selectedInvoice.getInt("id");

            System.out.println("Selected Invoice ID: " + invoiceId);
            System.out.println("Request ID: " + requestId);

            // =========================
            // PHASE 2: PATH + QUERY
            // =========================
            String phase2Url = "http://" + EXAM_IP
                    + ":2230/api/rest/path/"
                    + invoiceId
                    + "?studentCode=" + STUDENT_CODE
                    + "&qCode=" + QCODE
                    + "&requestId=" + requestId
                    + "&currency=USD";

            System.out.println("PHASE 2 URL: " + phase2Url);

            HttpRequest phase2Request = HttpRequest.newBuilder()
                    .uri(URI.create(phase2Url))
                    .GET()
                    .header("Accept", "application/json")
                    .build();

            HttpResponse<String> phase2Response = client.send(
                    phase2Request,
                    HttpResponse.BodyHandlers.ofString()
            );

            System.out.println("PHASE 2 HTTP Code: " + phase2Response.statusCode());
            System.out.println("PHASE 2 Response: " + phase2Response.body());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}



//Bạn cần chọn invoice hợp lệ từ phase 1 rồi gọi phase 2 với path param và query param đúng chuẩn.
//
//Giao thức
//Bước 1 — Lấy danh sách invoice (GET):
//
//GET /api/rest/path?studentCode=<mã_sv>&qCode=<qAlias trong đề>
//Bước 2 — Truy vấn theo path + query (GET):
//
//GET /api/rest/path/{invoiceId}?studentCode=<mã_sv>&qCode=<qAlias>&requestId=<requestId phase1>&currency=USD
//Ví dụ:
//
//GET /api/rest/path/2?studentCode=B22DCCN001&qCode=z3Np8Rk1&requestId=p4Ks7n2Q&currency=USD
//Yêu cầu
//invoiceId phải nằm trong danh sách phase 1.
//currency phải là USD.
//Endpoint phase 2 chỉ chấp nhận GET.