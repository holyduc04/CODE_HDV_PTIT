/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package GRPC;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author ASUS
 */
public class GRPC_CuaSoTeleCamBien {
    
    private static final String EXAM_IP = "36.50.135.242";

    private static final int PORT = 2240;

    private static final String STUDENT_CODE = "B22DCCN226";

    private static final String QUESTION_ALIAS = "Z6R4p8d6";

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

            // GET DATA
            SensorTelemetryData data =
                    response.getSensorTelemetry();

            double threshold = data.getThreshold();

            List<SensorReading> readings =
                    data.getReadingsList();

            // CALCULATE
            double sum = 0;

            int anomalyCount = 0;

            List<Double> values = new ArrayList<>();

            for (SensorReading r : readings) {

                double value = r.getValue();

                sum += value;

                values.add(value);

                if (value > threshold) {
                    anomalyCount++;
                }
            }

            // AVERAGE
            double average = sum / readings.size();

            // SORT FOR P95
            Collections.sort(values);

            int n = values.size();

            int index = (int) Math.ceil(n * 0.95) - 1;

            double p95 = values.get(index);

            // ROUND 2 DECIMALS
            average = Math.round(average * 100.0) / 100.0;

            p95 = Math.round(p95 * 100.0) / 100.0;

            // PRINT
            System.out.println("Average = " + average);

            System.out.println("P95 = " + p95);

            System.out.println("Anomaly Count = " + anomalyCount);

            // ANSWER
            SensorTelemetryAnswer answer =
                    SensorTelemetryAnswer.newBuilder()
                            .setAverage(average)
                            .setP95(p95)
                            .setAnomalyCount(anomalyCount)
                            .build();

            // SUBMIT REQUEST
            TypedSubmitRequest submitRequest =
                    TypedSubmitRequest.newBuilder()
                            .setStudentCode(STUDENT_CODE)
                            .setQuestionAlias(QUESTION_ALIAS)
                            .setRequestId(requestId)
                            .setSensorTelemetryAnswer(answer)
                            .build();

            // SUBMIT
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
//b. Server trả về request_id và dữ liệu telemetry gồm threshold và danh sách readings, mỗi reading có sensor_id, timestamp, value.
//
//c. Tính average của tất cả value, p95 là phần tử tại vị trí ceil(n * 0.95) - 1 sau khi sắp xếp tăng dần, và anomaly_count là số reading có value > threshold.
//
//d. Gọi TypedJudgeService.SubmitTyped với average, p95, anomaly_count. Các giá trị số thực làm tròn 2 chữ số thập phân.
//
//e. Tính toán trên toàn bộ danh sách server trả về, không bỏ phần tử đầu hoặc cuối.
