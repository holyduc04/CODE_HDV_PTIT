package GRPC;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.ArrayList;
import java.util.List;

public class GRPC_BatchDanhGiaRuiRoGiaoDich {

    private static final String EXAM_IP = "36.50.135.242";
    
    private static final int PORT = 2240;

    private static final String STUDENT_CODE = "B22DCCN226";
    
    private static final String QUESTION_ALIAS = "bIS5Kloz";

    public static void main(String[] args) {

        ManagedChannel channel = null;

        try {

            channel = ManagedChannelBuilder
                    .forAddress(EXAM_IP, PORT)
                    .usePlaintext()
                    .build();

            // Stub
            TypedJudgeServiceGrpc.TypedJudgeServiceBlockingStub stub =
                    TypedJudgeServiceGrpc.newBlockingStub(channel);

            // Request
            TypedJudgeRequest request =
                    TypedJudgeRequest.newBuilder()
                            .setStudentCode(STUDENT_CODE)
                            .setQuestionAlias(QUESTION_ALIAS)
                            .build();

            // Response
            TypedJudgeResponse response =
                    stub.requestTyped(request);

            String requestId = response.getRequestId();

            System.out.println("Request ID: " + requestId);

            // Lấy batch transactions
            TransactionRiskBatchData batch =
                    response.getTransactionRiskBatch();

            List<String> highRiskIds = new ArrayList<>();

            double totalAmount = 0;

            for (TransactionRecord t : batch.getTransactionsList()) {

                boolean risk = false;

                if (t.getAmount() >= 5000) {
                    risk = true;
                }

                if (t.getChargebackCount() >= 2) {
                    risk = true;
                }

                if (t.getNewDevice()
                        && !t.getCountry().equalsIgnoreCase("VN")) {

                    risk = true;
                }

                if (risk) {

                    highRiskIds.add(t.getTransactionId());

                    totalAmount += t.getAmount();
                }
            }

            int reviewCount = highRiskIds.size();

            totalAmount =
                    Math.round(totalAmount * 100.0) / 100.0;

            // Answer
            TransactionRiskAnswer answer =
                    TransactionRiskAnswer.newBuilder()
                            .addAllHighRiskTransactionIds(highRiskIds)
                            .setReviewCount(reviewCount)
                            .setTotalHighRiskAmount(totalAmount)
                            .build();

            // Submit request
            TypedSubmitRequest submitRequest =
                    TypedSubmitRequest.newBuilder()
                            .setStudentCode(STUDENT_CODE)
                            .setQuestionAlias(QUESTION_ALIAS)
                            .setRequestId(requestId)
                            .setTransactionRiskAnswer(answer)
                            .build();

            // Submit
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


//Một dịch vụ gRPC TypedJudgeService được triển khai trên server tại <Exam_IP>:2240 để xử lý các bài toán với dữ liệu có cấu trúc qua Protocol Buffers.
//
//Yêu cầu: Viết chương trình tại máy trạm (gRPC client, plaintext, không TLS) để giao tiếp với TypedJudgeService và thực hiện các công việc sau.
//
//a. Tạo gRPC client plaintext tới cổng 2240 và gọi TypedJudgeService.RequestTyped với mã sinh viên và alias runtime được giao.
//
//b. Server trả về request_id và batch giao dịch, mỗi giao dịch có transaction_id, amount, currency, country, chargeback_count, new_device.
//
//c. Một giao dịch cần review nếu amount >= 5000, hoặc chargeback_count >= 2, hoặc new_device=true và country khác VN.
//
//d. Gọi TypedJudgeService.SubmitTyped với answer gồm danh sách high_risk_transaction_ids theo thứ tự ban đầu, review_count -- số lượng giao dịch cần review (bằng độ dài high_risk_transaction_ids, và total_high_risk_amount làm tròn 2 chữ số thập phân.
//
//e. Không sắp xếp lại danh sách giao dịch rủi ro cao.