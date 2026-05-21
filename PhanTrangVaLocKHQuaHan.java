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
public class PhanTrangVaLocKHQuaHan {
    
    // =========================
    // CONFIG
    // =========================
    private static final String EXAM_IP = "36.50.135.242";
    
    private static final String STUDENT_CODE = "B22DCCN226";
    
    private static final String QCODE = "h142YC02";

    public static void main(String[] args) {
        try {

            HttpClient client = HttpClient.newHttpClient();

            // =========================
            // PHASE 1: GET CUSTOMER LIST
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
            JSONArray customers = responseJson.getJSONArray("data");

            // =========================
            // FIND MAX OVERDUE CUSTOMER
            // =========================
            JSONObject selectedCustomer = null;
            double maxOverdue = -1;

            for (int i = 0; i < customers.length(); i++) {
                JSONObject customer = customers.getJSONObject(i);

                String status = customer.getString("status");

                if ("OVERDUE".equals(status)) {
                    double overdueAmount = customer.getDouble("overdueAmount");

                    if (overdueAmount > maxOverdue) {
                        maxOverdue = overdueAmount;
                        selectedCustomer = customer;
                    }
                }
            }

            if (selectedCustomer == null) {
                System.out.println("No OVERDUE customer found.");
                return;
            }

            String customerId = selectedCustomer.getString("customerId");
            int page = selectedCustomer.getInt("page");

            System.out.println("Selected Customer ID: " + customerId);
            System.out.println("Max Overdue Amount: " + maxOverdue);
            System.out.println("Page: " + page);
            System.out.println("Request ID: " + requestId);

            // =========================
            // PHASE 2: PATH + QUERY
            // =========================
            String phase2Url = "http://" + EXAM_IP
                    + ":2230/api/rest/path/"
                    + customerId
                    + "?studentCode=" + STUDENT_CODE
                    + "&qCode=" + QCODE
                    + "&requestId=" + requestId
                    + "&status=OVERDUE"
                    + "&page=" + page;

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


//Chọn khách hàng quá hạn lớn nhất và submit qua path/query
//Bạn cần parse danh sách khách hàng, chọn bản ghi phù hợp, rồi gọi endpoint phase 2 bằng path parameter và query parameter.
//
//Phase 1 - Lấy dữ liệu
//GET /api/rest/path?studentCode=<mã_sv>&qCode=<qAlias trong đề>
//Server trả về mảng JSON gồm customerId, status, page, overdueAmount.
//
//Yêu cầu xử lý
//Chỉ xét khách hàng có status=OVERDUE.
//Chọn khách hàng có overdueAmount lớn nhất.
//Dùng customerId của khách hàng đó làm path parameter.
//Gửi đúng status=OVERDUE và page của khách hàng đó qua query string.
//Phase 2 - Nộp bằng GET path/query
//GET /api/rest/path/{customerId}?studentCode=<mã_sv>&qCode=<qAlias>&requestId=<requestId>&status=OVERDUE&page=<page>
