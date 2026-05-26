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
public class GRPC_KiemTraDieuKienDangKiHocPhan {
    
    private static final String EXAM_IP = "36.50.135.242";

    private static final int PORT = 2240;

    private static final String STUDENT_CODE = "B22DCCN226";

    private static final String QUESTION_ALIAS = "qWAzSE4g";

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
            EnrollmentData data =
                    response.getEnrollment();

            List<String> completedCourses =
                    data.getCompletedCoursesList();

            List<String> requiredCourses =
                    data.getRequiredCoursesList();

            double gpa = data.getGpa();

            double minGpa = data.getMinGpa();

            // MISSING COURSES
            List<String> missingCourses =
                    new ArrayList<>();

            for (String course : requiredCourses) {

                if (!completedCourses.contains(course)) {

                    missingCourses.add(course);
                }
            }

            // SORT ASC
            Collections.sort(missingCourses);

            // GPA GAP
            double gpaGap =
                    Math.max(0, minGpa - gpa);

            // ROUND 2 DECIMALS
            gpaGap =
                    Math.round(gpaGap * 100.0) / 100.0;

            // ELIGIBLE
            boolean eligible =
                    missingCourses.isEmpty()
                    && gpaGap == 0;

            System.out.println("ELIGIBLE: "
                    + eligible);

            System.out.println("GPA GAP: "
                    + gpaGap);

            System.out.println("MISSING: "
                    + missingCourses);

            // ANSWER
            EnrollmentAnswer answer =
                    EnrollmentAnswer.newBuilder()
                            .setEligible(eligible)
                            .addAllMissingCourses(missingCourses)
                            .setGpaGap(gpaGap)
                            .build();

            // SUBMIT
            TypedSubmitRequest submitRequest =
                    TypedSubmitRequest.newBuilder()
                            .setStudentCode(STUDENT_CODE)
                            .setQuestionAlias(QUESTION_ALIAS)
                            .setRequestId(requestId)
                            .setEnrollmentAnswer(answer)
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



//Một dịch vụ gRPC TypedJudgeService được triển khai trên server tại <Exam_IP>:2240 để xử lý các bài toán với đối tượng có cấu trúc qua Protocol Buffers.
//
//Yêu cầu: Viết chương trình tại máy trạm (gRPC client, plaintext, không TLS) để giao tiếp với TypedJudgeService và thực hiện các công việc sau.
//
//a. Tạo gRPC client plaintext tới cổng 2240 và gọi TypedJudgeService.RequestTyped với mã sinh viên và alias runtime được giao.
//
//b. Server trả về request_id và dữ liệu xét điều kiện đăng ký gồm completed_courses, required_courses, gpa, min_gpa.
//
//c. Tính danh sách missing_courses là các môn bắt buộc chưa hoàn thành, sắp xếp tăng dần theo mã môn.
//
//d. Tính gpa_gap = max(0, min_gpa - gpa), làm tròn 2 chữ số thập phân. eligible đúng khi không thiếu môn và gpa_gap bằng 0.
//
//e. Gọi TypedJudgeService.SubmitTyped với eligible, missing_courses, gpa_gap.