package SOAP;

import ptit.dblab.judge.network.server.soap.CharacterService;
import ptit.dblab.judge.network.server.soap.SoapCharacterService;

public class SOAP_Reverse_String {

    public static void main(String[] args) {

        // MSSV
        String studentCode = "B22DCCN226";

        // qCode đề bài
        String qCode = "Ei4hEh42";

        try {

            // Tạo service
            CharacterService service = new CharacterService();

            // Lấy SOAP port
            SoapCharacterService port = service.getSoapCharacterServicePort();

            // Nhận chuỗi từ server
            String str = port.requestString(studentCode, qCode);

            System.out.println("Chuoi nhan duoc:");
            System.out.println(str);

            // Đảo ngược chuỗi
            String reversed = new StringBuilder(str)
                    .reverse()
                    .toString();

            System.out.println("Chuoi sau khi dao nguoc:");
            System.out.println(reversed);

            // Submit kết quả
            port.submitString(studentCode, qCode, reversed);

            System.out.println("Da gui ket qua len server!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}



//Một dịch vụ SOAP CharacterService được triển khai trên server.
//
//WSDL: http://<Exam_IP>:2221/CharacterService?wsdl
//
//Yêu cầu: Viết chương trình Java (SOAP client) thực hiện các công việc sau:
//
//Tạo Web Service Client từ WSDL URL trên (dùng wsimport hoặc NetBeans/IntelliJ Web Service Client wizard).
//
//Gọi phương thức requestString(studentCode, qCode) với qCode = "<qCode trong đề bài>" để nhận về một chuỗi ký tự từ server.
//
//Ví dụ: Server trả về "HelloWorld".
//
//Đảo ngược chuỗi ký tự nhận được.
//
//Ví dụ: "HelloWorld" -> "dlroWolleH".
//
//Gọi phương thức submitString(studentCode, qCode, reversedString) để gửi kết quả trở lại server.
//
//Ví dụ: submitString("B21DCCN001", "<qCode trong đề bài>", "dlroWolleH").
//
//Kết thúc chương trình client. Server trả về status string ("AC" hoặc "WA").