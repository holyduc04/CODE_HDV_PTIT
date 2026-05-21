package SOAP;

import ptit.dblab.judge.network.server.soap.ObjectService;
import ptit.dblab.judge.network.server.soap.ProductY;
import ptit.dblab.judge.network.server.soap.SoapObjectService;

public class SOAP_CalculateFinalPrice {

    public static void main(String[] args) {

        String studentCode = "B22DCCN226";
        
        String qCode = "JkwoCzDF";

        try {

            ObjectService service = new ObjectService();
            SoapObjectService port = service.getSoapObjectServicePort();

            ProductY product = port.requestProductY(studentCode, qCode);

            // In dữ liệu (KHÔNG có name)
            System.out.println("Price: " + product.getPrice());
            System.out.println("TaxRate: " + product.getTaxRate());
            System.out.println("Discount: " + product.getDiscount());

            // Tính finalPrice
            float finalPrice =
                    product.getPrice()
                    * (1 + product.getTaxRate() / 100)
                    * (1 - product.getDiscount() / 100);

            // Gán lại
            product.setFinalPrice(finalPrice);

            System.out.println("FinalPrice = " + finalPrice);

            // Submit
            port.submitProductY(studentCode, qCode, product);

            System.out.println("DONE");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}



//Một dịch vụ SOAP ObjectService được triển khai trên server.
//
//WSDL: http://<Exam_IP>:2221/ObjectService?wsdl
//
//Yêu cầu: Viết chương trình Java (SOAP client) thực hiện các công việc sau:
//
//Tạo Web Service Client từ WSDL URL trên (dùng wsimport hoặc NetBeans/IntelliJ Web Service Client wizard).
//
//Gọi phương thức requestProductY(studentCode, qCode) với qCode = "<qCode trong đề bài>" để nhận về một đối tượng ProductY từ server, có các thuộc tính name, price, taxRate, discount và finalPrice.
//
//Ví dụ: ProductY{name="Laptop", price=1000.0, taxRate=10.0, discount=5.0, finalPrice=0.0}
//
//Tính giá cuối cùng theo công thức:
//
//finalPrice = price * (1 + taxRate / 100) * (1 - discount / 100)
//Ví dụ: price=1000, taxRate=10, discount=5 -> finalPrice = 1000 * 1.10 * 0.95 = 1045.0
//
//Gán finalPrice vào đối tượng ProductY, sau đó gọi submitProductY(studentCode, qCode, productY) để gửi trở lại server.
//
//Ví dụ: submitProductY("B21DCCN001", "<qCode trong đề bài>", updatedProductY).
//
//Kết thúc chương trình client. Server trả về status string ("AC" hoặc "WA").