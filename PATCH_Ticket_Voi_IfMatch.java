/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package REST;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONObject;

/**
 *
 * @author ASUS
 */
public class PATCH_Ticket_Voi_IfMatch {
    
    private static final String EXAM_IP = "36.50.135.242";
    private static final String STUDENT_CODE = "B22DCCN226";
    private static final String QCODE = "k8uNV9OD";

    public static void main(String[] args) {
        try {

            HttpClient client = HttpClient.newHttpClient();

            // =========================
            // PHASE 1: GET
            // =========================
            String getUrl = "http://" + EXAM_IP
                    + ":2230/api/rest/method?studentCode="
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

            System.out.println("HTTP Code: " + getResponse.statusCode());
            System.out.println("GET Response: " + getResponse.body());

            JSONObject responseJson = new JSONObject(getResponse.body());

            String requestId = responseJson.getString("requestId");
            JSONObject data = responseJson.getJSONObject("data");

            String etag = data.getString("etag");

            System.out.println("Request ID: " + requestId);
            System.out.println("Ticket ID: " + data.getString("ticketId"));
            System.out.println("Current Status: " + data.getString("status"));
            System.out.println("Target Status: " + data.getString("targetStatus"));
            System.out.println("ETag: " + etag);

            // =========================
            // PHASE 2: PATCH BODY
            // =========================
            JSONObject answerJson = new JSONObject();
            answerJson.put("status", "RESOLVED");

            JSONObject submitJson = new JSONObject();
            submitJson.put("studentCode", STUDENT_CODE);
            submitJson.put("qCode", QCODE);
            submitJson.put("answer", answerJson);

            String patchUrl = "http://" + EXAM_IP
                    + ":2230/api/rest/method/"
                    + requestId;

            System.out.println("PATCH URL: " + patchUrl);
            System.out.println("PATCH BODY: " + submitJson.toString());

            // =========================
            // PATCH REQUEST
            // =========================
            HttpRequest patchRequest = HttpRequest.newBuilder()
                    .uri(URI.create(patchUrl))
                    .method("PATCH",
                            HttpRequest.BodyPublishers.ofString(
                                    submitJson.toString()
                            ))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("If-Match", etag)
                    .build();

            HttpResponse<String> patchResponse = client.send(
                    patchRequest,
                    HttpResponse.BodyHandlers.ofString()
            );

            System.out.println("PATCH HTTP Code: " + patchResponse.statusCode());
            System.out.println("PATCH Response: " + patchResponse.body());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


//Cập nhật ticket bằng PATCH và kiểm tra ETag
//Bạn cần dùng đúng HTTP method và header điều kiện để chuyển trạng thái ticket.
//
//Phase 1 - Lấy ticket
//GET /api/rest/method?studentCode=<mã_sv>&qCode=<qAlias trong đề>
//Server trả về ticket có ticketId, status=IN_REVIEW, targetStatus=RESOLVED, version và etag.
//
//Phase 2 - PATCH ticket
//PATCH /api/rest/method/{requestId}
//Header bắt buộc:
//
//If-Match: <etag nhận được ở phase 1>
//{"studentCode":"<mã_sv>","qCode":"<qAlias trong đề>","answer":{"status":"RESOLVED"}}
//Yêu cầu
//Phase 2 phải dùng HTTP PATCH, không dùng PUT/POST.
//If-Match phải trùng chính xác với etag của phase 1.
//answer.status phải là RESOLVED.
