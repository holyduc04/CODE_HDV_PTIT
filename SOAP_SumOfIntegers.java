package SOAP;

import java.util.List;

import ptit.dblab.judge.network.server.soap.DataService;
import ptit.dblab.judge.network.server.soap.SoapDataService;

public class SOAP_SumOfIntegers {

    public static void main(String[] args) {

        // MSSV
        String studentCode = "B22DCCN226";

        // qCode của đề
        String qCode = "i2JOBH35";

        try {

            // Tạo service
            DataService service = new DataService();

            // Lấy SOAP port
            SoapDataService port = service.getSoapDataServicePort();

            // Gọi server lấy dữ liệu
            List<Integer> list = port.getData(studentCode, qCode);

            // In danh sách
            System.out.println("Danh sach nhan duoc:");
            System.out.println(list);

            // Tính tổng
            int sum = 0;

            for (Integer x : list) {
                sum += x;
            }

            // In tổng
            System.out.println("Tong = " + sum);

            // Submit kết quả
            port.submitDataInt(studentCode, qCode, sum);

            System.out.println("Da gui ket qua len server!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


//Một dịch vụ SOAP DataService được triển khai trên server.
//
//WSDL: http://<Exam_IP>:2221/DataService?wsdl
//
//Yêu cầu: Viết chương trình Java (SOAP client) thực hiện các công việc sau:
//
//Tạo Web Service Client từ WSDL URL trên (dùng wsimport hoặc NetBeans/IntelliJ Web Service Client wizard).
//
//Gọi phương thức getData(studentCode, qCode) với qCode = "<qCode trong đề bài>" để nhận về danh sách số nguyên List<Integer> từ server.
//
//Ví dụ: Server trả về [12, 45, 88, 3, 210, 50].
//
//Tính tổng tất cả các phần tử trong danh sách nhận được.
//
//Gọi phương thức submitDataInt(studentCode, qCode, sum) để gửi kết quả tổng trở lại server.
//
//Ví dụ: Nếu danh sách là [1, 2, 3, 4, 5], tổng = 15 -> gọi submitDataInt("B21DCCN001", "<qCode trong đề bài>", 15).
//
//Kết thúc chương trình client. Server trả về status string ("AC" hoặc "WA").