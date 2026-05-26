/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package GRPC;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

/**
 *
 * @author ASUS
 */
public class GRPC_ChonBaoGiaVanChuyen {
    
    private static final String EXAM_IP = "36.50.135.242";

    private static final int PORT = 2240;

    private static final String STUDENT_CODE = "B22DCCN226";

    private static final String QUESTION_ALIAS = "uzbiMbhU";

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
            ShippingQuoteData data =
                    response.getShippingQuote();

            double weightKg = data.getWeightKg();

            int maxEtaDays = data.getMaxEtaDays();

            System.out.println("WEIGHT: " + weightKg);
            System.out.println("MAX ETA: " + maxEtaDays);

            // BEST QUOTE
            String bestCarrier = "";

            double bestFee = Double.MAX_VALUE;

            int bestEta = 0;

            double bestReliability = -1;

            for (CarrierQuote quote : data.getQuotesList()) {

                // Chỉ xét ETA hợp lệ
                if (quote.getEtaDays() <= maxEtaDays) {

                    double totalFee =
                            quote.getBaseFee()
                            + weightKg * quote.getPerKgFee();

                    // ROUND 2 DECIMALS
                    totalFee =
                            Math.round(totalFee * 100.0) / 100.0;

                    // chọn phí nhỏ nhất
                    // nếu bằng nhau -> reliability cao hơn
                    if (totalFee < bestFee
                            || (totalFee == bestFee
                            && quote.getReliability()
                            > bestReliability)) {

                        bestFee = totalFee;

                        bestCarrier = quote.getCarrier();

                        bestEta = quote.getEtaDays();

                        bestReliability =
                                quote.getReliability();
                    }
                }
            }

            System.out.println("BEST CARRIER: "
                    + bestCarrier);

            System.out.println("BEST FEE: "
                    + bestFee);

            // ANSWER
            ShippingQuoteAnswer answer =
                    ShippingQuoteAnswer.newBuilder()
                            .setCarrier(bestCarrier)
                            .setTotalFee(bestFee)
                            .setEtaDays(bestEta)
                            .build();

            // SUBMIT
            TypedSubmitRequest submitRequest =
                    TypedSubmitRequest.newBuilder()
                            .setStudentCode(STUDENT_CODE)
                            .setQuestionAlias(QUESTION_ALIAS)
                            .setRequestId(requestId)
                            .setShippingQuoteAnswer(answer)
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
