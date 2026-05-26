/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package GRPC;

import GRPC.JudgeRequest;
import GRPC.JudgeResponse;
import GRPC.JudgeServiceGrpc;
import GRPC.SubmitRequest;
import GRPC.SubmitResponse;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

/**
 *
 * @author ASUS
 */
public class GRPC_SumOfIntegers {
    
    private static final String EXAM_IP = "36.50.135.242";
    
    private static final int PORT = 2240;

    private static final String STUDENT_CODE = "B22DCCN226";
    
    private static final String QUESTION_ALIAS = "ffgKxEw2";

    public static void main(String[] args) {

        ManagedChannel channel = null;

        try {

            channel = ManagedChannelBuilder
                    .forAddress(EXAM_IP, PORT)
                    .usePlaintext()
                    .build();

            JudgeServiceGrpc.JudgeServiceBlockingStub stub =
                    JudgeServiceGrpc.newBlockingStub(channel);

            // REQUEST
            JudgeRequest request = JudgeRequest.newBuilder()
                    .setStudentCode(STUDENT_CODE)
                    .setQuestionAlias(QUESTION_ALIAS)
                    .build();

            JudgeResponse response = stub.request(request);

            String requestId = response.getRequestId();
            String data = response.getData();

            System.out.println("Request ID: " + requestId);
            System.out.println("Data: " + data);

            // SUM
            String[] arr = data.split(",");

            long sum = 0;

            for (String s : arr) {
                sum += Integer.parseInt(s.trim());
            }

            System.out.println("SUM = " + sum);

            // SUBMIT
            SubmitRequest submitRequest = SubmitRequest.newBuilder()
                    .setStudentCode(STUDENT_CODE)
                    .setQuestionAlias(QUESTION_ALIAS)
                    .setRequestId(requestId)
                    .setAnswer(String.valueOf(sum))
                    .build();

            SubmitResponse submitResponse =
                    stub.submit(submitRequest);

            System.out.println("STATUS: " + submitResponse.getStatus());
            System.out.println("MESSAGE: " + submitResponse.getMessage());

        } catch (Exception e) {
            e.printStackTrace();
        } finally {

            if (channel != null) {
                channel.shutdown();
            }
        }
    }
}


//Một dịch vụ gRPC JudgeService được triển khai trên server tại <Exam_IP>:2240 để xử lý các bài toán với dữ liệu nguyên thủy qua Protocol Buffers.
//
//Yêu cầu: Viết chương trình tại máy trạm (gRPC client, plaintext, không TLS) để giao tiếp với JudgeService và thực hiện các công việc sau.
//
//a. Tạo gRPC client plaintext tới server trên cổng 2240 và gọi JudgeService.Request với student_code là mã sinh viên và question_alias là alias runtime được giao.
//
//b. Server trả về request_id và data là chuỗi số nguyên phân tách bằng dấu phẩy.
//
//c. Tách data thành các số nguyên và tính tổng.
//
//d. Gọi JudgeService.Submit với đúng student_code, question_alias, request_id và answer là tổng dạng chuỗi.
//
//e. Ví dụ: data="1,2,3,4" thì answer="10".