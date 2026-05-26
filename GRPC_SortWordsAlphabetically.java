/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package GRPC;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.Arrays;

/**
 *
 * @author ASUS
 */
public class GRPC_SortWordsAlphabetically {
    
    private static final String EXAM_IP = "36.50.135.242";

    private static final int PORT = 2240;

    private static final String STUDENT_CODE = "B22DCCN226";

    private static final String QUESTION_ALIAS = "BiEgIY1b";

    public static void main(String[] args) {

        ManagedChannel channel = null;

        try {

            // CONNECT
            channel = ManagedChannelBuilder
                    .forAddress(EXAM_IP, PORT)
                    .usePlaintext()
                    .build();

            // STUB
            JudgeServiceGrpc.JudgeServiceBlockingStub stub =
                    JudgeServiceGrpc.newBlockingStub(channel);

            // REQUEST
            JudgeRequest request = JudgeRequest.newBuilder()
                    .setStudentCode(STUDENT_CODE)
                    .setQuestionAlias(QUESTION_ALIAS)
                    .build();

            // RESPONSE
            JudgeResponse response = stub.request(request);

            String requestId = response.getRequestId();

            String data = response.getData();

            System.out.println("Request ID: " + requestId);

            System.out.println("Data: " + data);

            // SPLIT
            String[] words = data.split(",");

            // SORT KHÔNG PHÂN BIỆT HOA THƯỜNG
            Arrays.sort(words, String.CASE_INSENSITIVE_ORDER);

            // JOIN
            String answer = String.join(",", words);

            System.out.println("Answer: " + answer);

            // SUBMIT
            SubmitRequest submitRequest =
                    SubmitRequest.newBuilder()
                            .setStudentCode(STUDENT_CODE)
                            .setQuestionAlias(QUESTION_ALIAS)
                            .setRequestId(requestId)
                            .setAnswer(answer)
                            .build();

            SubmitResponse submitResponse =
                    stub.submit(submitRequest);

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



//Một dịch vụ gRPC JudgeService được triển khai trên server tại <Exam_IP>:2240 để xử lý các bài toán về chuỗi và ký tự qua Protocol Buffers.
//
//Yêu cầu: Viết chương trình tại máy trạm (gRPC client, plaintext, không TLS) để giao tiếp với JudgeService và thực hiện các công việc sau.
//
//a. Tạo gRPC client plaintext tới cổng 2240 và gọi JudgeService.Request với mã sinh viên và alias runtime được giao.
//
//b. Server trả về request_id và data là chuỗi các từ phân tách bằng dấu phẩy.
//
//c. Tách danh sách từ và sắp xếp theo thứ tự từ điển không phân biệt hoa thường.
//
//d. Gọi JudgeService.Submit với answer là các từ đã sắp xếp, nối bằng dấu phẩy.
//
//e. Ví dụ: data="banana,apple,cherry" thì answer="apple,banana,cherry".
