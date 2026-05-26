/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package GRPC;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @author ASUS
 */
public class GRPC_PhanLoaiMucDoLog {
    
    private static final String EXAM_IP = "36.50.135.242";
    
    private static final int PORT = 2240;

    private static final String STUDENT_CODE = "B22DCCN226";
    
    private static final String QUESTION_ALIAS = "Sfi36mOz";

    public static void main(String[] args) {

        ManagedChannel channel = null;

        try {

            // CONNECT
            channel = ManagedChannelBuilder
                    .forAddress(EXAM_IP, PORT)
                    .usePlaintext()
                    .build();

            TypedJudgeServiceGrpc.TypedJudgeServiceBlockingStub stub =
                    TypedJudgeServiceGrpc.newBlockingStub(channel);

            // REQUEST
            TypedJudgeRequest request =
                    TypedJudgeRequest.newBuilder()
                            .setStudentCode(STUDENT_CODE)
                            .setQuestionAlias(QUESTION_ALIAS)
                            .build();

            TypedJudgeResponse response =
                    stub.requestTyped(request);

            String requestId = response.getRequestId();

            System.out.println("REQUEST ID: " + requestId);

            // DATA
            TextBatchData data = response.getTextBatch();

            List<String> entries = data.getEntriesList();

            // COUNT SEVERITY
            Map<String, Integer> counts = new HashMap<>();

            String firstErrorCode = "";

            Pattern pattern = Pattern.compile("code=([A-Za-z0-9_-]+)");

            for (String line : entries) {

                String upper = line.toUpperCase();

                // severity đầu dòng
                if (upper.startsWith("INFO")) {
                    counts.put("INFO",
                            counts.getOrDefault("INFO", 0) + 1);
                }
                else if (upper.startsWith("WARN")) {
                    counts.put("WARN",
                            counts.getOrDefault("WARN", 0) + 1);
                }
                else if (upper.startsWith("ERROR")) {
                    counts.put("ERROR",
                            counts.getOrDefault("ERROR", 0) + 1);
                }

                // tìm mã lỗi đầu tiên
                if (firstErrorCode.isEmpty()) {

                    Matcher matcher = pattern.matcher(line);

                    if (matcher.find()) {
                        firstErrorCode = matcher.group(1);
                    }
                }
            }

            // values chỉ chứa mã lỗi đầu tiên
            List<String> values = new ArrayList<>();

            if (!firstErrorCode.isEmpty()) {
                values.add(firstErrorCode);
            }

            // ANSWER
            TextBatchAnswer answer =
                    TextBatchAnswer.newBuilder()
                            .putAllCounts(counts)
                            .addAllValues(values)
                            .build();

            // SUBMIT
            TypedSubmitRequest submitRequest =
                    TypedSubmitRequest.newBuilder()
                            .setStudentCode(STUDENT_CODE)
                            .setQuestionAlias(QUESTION_ALIAS)
                            .setRequestId(requestId)
                            .setTextBatchAnswer(answer)
                            .build();

            TypedSubmitResponse submitResponse =
                    stub.submitTyped(submitRequest);

            System.out.println("STATUS: "
                    + submitResponse.getStatus());

            System.out.println("MESSAGE: "
                    + submitResponse.getMessage());

        } catch (Exception e) {

            e.printStackTrace();

        } finally {

            if (channel != null) {
                channel.shutdown();
            }
        }
    }
}



//Một dịch vụ gRPC TypedJudgeService được triển khai trên server tại <Exam_IP>:2240 để xử lý các bài toán về chuỗi và ký tự có cấu trúc qua Protocol Buffers.
//
//Yêu cầu: Viết chương trình tại máy trạm (gRPC client, plaintext, không TLS) để giao tiếp với TypedJudgeService và thực hiện các công việc sau.
//
//a. Tạo gRPC client plaintext tới cổng 2240 và gọi TypedJudgeService.RequestTyped với mã sinh viên và alias runtime được giao.
//
//b. Server trả về request_id và text batch ở chế độ severity_counts, gồm danh sách dòng log trong entries.
//
//c. Đếm số dòng theo severity đầu dòng, ví dụ INFO, WARN, ERROR.
//
//d. Tìm mã lỗi đầu tiên xuất hiện trong danh sách theo mẫu code=....
//
//e. Gọi TypedJudgeService.SubmitTyped với counts là số dòng theo severity và values chỉ chứa mã lỗi đầu tiên.