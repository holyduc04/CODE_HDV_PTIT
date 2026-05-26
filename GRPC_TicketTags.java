package GRPC;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GRPC_TicketTags {

    private static final String EXAM_IP = "36.50.135.242";

    private static final int PORT = 2240;

    private static final String STUDENT_CODE = "B22DCCN226";

    private static final String QUESTION_ALIAS = "pBUIsyzb";

    public static void main(String[] args) {

        ManagedChannel channel = null;

        try {

            // CONNECT
            channel = ManagedChannelBuilder
                    .forAddress(EXAM_IP, PORT)
                    .usePlaintext()
                    .build();

            // STUB
            TypedJudgeServiceGrpc.TypedJudgeServiceBlockingStub stub =
                    TypedJudgeServiceGrpc.newBlockingStub(channel);

            // REQUEST
            TypedJudgeRequest request =
                    TypedJudgeRequest.newBuilder()
                            .setStudentCode(STUDENT_CODE)
                            .setQuestionAlias(QUESTION_ALIAS)
                            .build();

            // RESPONSE
            TypedJudgeResponse response =
                    stub.requestTyped(request);

            String requestId = response.getRequestId();

            System.out.println("Request ID: " + requestId);

            // DATA
            TextBatchData data =
                    response.getTextBatch();

            List<String> entries =
                    data.getEntriesList();

            int account = 0;
            int payment = 0;
            int refund = 0;
            int shipping = 0;

            // COUNT
            for (String s : entries) {

                String lower = s.toLowerCase();

                if (lower.contains("account")) {
                    account++;
                }

                if (lower.contains("payment")) {
                    payment++;
                }

                if (lower.contains("refund")) {
                    refund++;
                }

                if (lower.contains("shipping")) {
                    shipping++;
                }
            }

            // VALUES
            List<String> values = new ArrayList<>();

            Map<String, Integer> counts = new HashMap<>();

            // theo thứ tự alphabet
            if (account > 0) {
                values.add("account");
                counts.put("account", account);
            }

            if (payment > 0) {
                values.add("payment");
                counts.put("payment", payment);
            }

            if (refund > 0) {
                values.add("refund");
                counts.put("refund", refund);
            }

            if (shipping > 0) {
                values.add("shipping");
                counts.put("shipping", shipping);
            }

            // ANSWER
            TextBatchAnswer answer =
                    TextBatchAnswer.newBuilder()
                            .addAllValues(values)
                            .putAllCounts(counts)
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
//b. Server trả về request_id và text batch ở chế độ ticket_tags, gồm danh sách entries.
//
//c. Đếm số entry chứa từng nhãn account, payment, refund, shipping. So khớp không phân biệt hoa thường.
//
//d. Gọi TypedJudgeService.SubmitTyped với counts là map nhãn sang số lần xuất hiện và values là danh sách các nhãn có xuất hiện, theo thứ tự tăng dần theo tên nhãn.
//
//e. Không thêm nhãn có số lần xuất hiện bằng 0.