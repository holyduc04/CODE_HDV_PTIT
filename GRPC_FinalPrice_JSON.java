package GRPC;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

public class GRPC_FinalPrice_JSON {

    private static final String EXAM_IP = "36.50.135.242";

    private static final int PORT = 2240;

    private static final String STUDENT_CODE = "B22DCCN226";

    private static final String QUESTION_ALIAS = "wQ4wttoc";

    public static void main(String[] args) {

        ManagedChannel channel = null;

        try {

            // CONNECT
            channel = ManagedChannelBuilder
                    .forAddress(EXAM_IP, PORT)
                    .usePlaintext()
                    .build();

            JudgeServiceGrpc.JudgeServiceBlockingStub stub =
                    JudgeServiceGrpc.newBlockingStub(channel);

            // REQUEST
            JudgeRequest request =
                    JudgeRequest.newBuilder()
                            .setStudentCode(STUDENT_CODE)
                            .setQuestionAlias(QUESTION_ALIAS)
                            .build();

            JudgeResponse response =
                    stub.request(request);

            String requestId = response.getRequestId();

            String data = response.getData();

            System.out.println("REQUEST ID: " + requestId);
            System.out.println("DATA: " + data);

            // JSON PARSE
            JsonObject obj =
                    JsonParser.parseString(data).getAsJsonObject();

            String name = obj.get("name").getAsString();

            double price = obj.get("price").getAsDouble();

            double taxRate = obj.get("taxRate").getAsDouble();

            double discount = obj.get("discount").getAsDouble();

            System.out.println("NAME: " + name);

            // FINAL PRICE
            double finalPrice =
                    price * (1 + taxRate / 100.0) - discount;

            // ROUND 2 DECIMALS
            finalPrice =
                    Math.round(finalPrice * 100.0) / 100.0;

            System.out.println("FINAL PRICE: " + finalPrice);

            // SUBMIT
            SubmitRequest submitRequest =
                    SubmitRequest.newBuilder()
                            .setStudentCode(STUDENT_CODE)
                            .setQuestionAlias(QUESTION_ALIAS)
                            .setRequestId(requestId)
                            .setAnswer(String.valueOf(finalPrice))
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



//Một dịch vụ gRPC JudgeService được triển khai trên server tại <Exam_IP>:2240 để xử lý các bài toán với đối tượng qua Protocol Buffers.
//
//Yêu cầu: Viết chương trình tại máy trạm (gRPC client, plaintext, không TLS) để giao tiếp với JudgeService và thực hiện các công việc sau.
//
//a. Tạo gRPC client plaintext tới cổng 2240 và gọi JudgeService.Request với mã sinh viên và alias runtime được giao.
//
//b. Server trả về request_id và data là chuỗi JSON sản phẩm gồm name, price, taxRate, discount.
//
//c. Tính finalPrice = price * (1 + taxRate / 100) - discount. Trong bài này discount là số tiền giảm trực tiếp, không phải phần trăm.
//
//d. Gọi JudgeService.Submit với answer là finalPrice dạng chuỗi, làm tròn 2 chữ số thập phân.
//
//e. Sai số chấp nhận tối đa 0.01.