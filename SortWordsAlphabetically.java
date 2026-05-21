/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package REST;

import java.io.*;
import java.util.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

/**
 *
 * @author ASUS
 */
public class SortWordsAlphabetically {
    private static final String EXAM_IP = "36.50.135.242";
    
    private static final String STUDENT_CODE = "B22DCCN226";
    
    private static final String QCODE = "pA9upaPs";
    
    public static void main(String[] args){
        try{
            //STEP 1: Gui request lay du lieu
            String getUrl = "http://" + EXAM_IP + ":2230/api/rest/character?studentCode=" + STUDENT_CODE + "&qCode=" + QCODE;
            
            String getResponse = sendGetRequest(getUrl);
            
            //Parse JSON response
            JSONObject responseJSON = new JSONObject(getResponse);
            
            String requestId = responseJSON.getString("requestId");
            String data = responseJSON.getString("data");
            
            System.out.println("Request ID: " + requestId);
            System.out.println("Data: " + data);
            
            //STEP 2: Tach tu va sap xep theo thu tu tu dien
            String[] words = data.split("\\s+");
            Arrays.sort(words);
            
            //Ghep lai chuoi
            String  sortedResult = String.join(" ", words);
            
            System.out.println("SortedResult: " + sortedResult);
            
            //STEP 3: Tao JSON va gui POST
            JSONObject sumitJSON = new JSONObject();
            sumitJSON.put("studentCode", STUDENT_CODE);
            sumitJSON.put("qCode", QCODE);
            sumitJSON.put("requestId", requestId);
            sumitJSON.put("answer", sortedResult);
            
            String postUrl = "http://" + EXAM_IP + ":2230/api/rest/character/submit";
            
            String postResponse = sendPostRequest(postUrl, sumitJSON.toString());
            
            System.out.println("Server Response " + postResponse);
            
        } catch (Exception e){
            e.printStackTrace();
        }
    }
    
    //Ham gui GET request
    private static String sendGetRequest(String urlString) throws IOException, Exception{
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        
        return readResponse(conn);
    }
    
    //Ham gui REST request
    private static String sendPostRequest(String urlString, String jsonInput) throws Exception{
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        
        try (OutputStream os = conn.getOutputStream()){
                byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
        }
        
        return readResponse(conn);
        
    }
    
    //Ham doc response tu Server
    private static String readResponse(HttpURLConnection conn) throws Exception{
        InputStream inputStream;
        
        if(conn.getResponseCode() >= 200 && conn.getResponseCode() < 300){
            inputStream = conn.getInputStream();
        }
        else{
            inputStream = conn.getErrorStream();
        }
        
        try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))){
            StringBuffer response = new StringBuffer();
            String line;
            
            while((line = br.readLine()) != null){
                response.append(line.trim());
            }            
            return response.toString();
        }                    
    }
}



//Một dịch vụ REST được triển khai trên server tại URL http://<Exam_IP>:2230/api/rest/character để xử lý các bài toán về chuỗi và ký tự.
//
//Yêu cầu: Viết chương trình Java (REST client) để giao tiếp với CharacterService và thực hiện các công việc sau:
//
//Gửi HTTP GET request tới /api/rest/character?studentCode=<mã_sv>&qCode=<qCode trong đề bài> để nhận về một đối tượng JSON từ server.
//
//Response JSON có dạng:
//
//{
//  "requestId": "x1y2z3w4",
//  "data": "banana apple cherry date elderberry"
//}
//Tách chuỗi thành các từ dựa trên khoảng trắng, sau đó sắp xếp các từ theo thứ tự từ điển (alphabetical order, phân biệt hoa thường - case-sensitive).
//
//Gửi HTTP POST request tới /api/rest/character/submit với body JSON:
//
//{
//  "studentCode": "B21DCCN001",
//  "qCode": "<qCode trong đề bài>",
//  "requestId": "x1y2z3w4",
//  "answer": "apple banana cherry date elderberry"
//}
//Trong body JSON trên, trường "requestId": "x1y2z3w4" là requestId nhận được ở bước 1.
//
//Các từ nối lại bằng dấu cách đơn.
//
//Ví dụ 1: "banana apple cherry" -> sắp xếp -> "apple banana cherry"
//
//Ví dụ 2 (case-sensitive): "Cherry apple Banana" -> sắp xếp theo thứ tự từ điển -> "Banana Cherry apple" (chữ hoa đứng trước chữ thường trong ASCII)
//
//Kết thúc chương trình client. Server trả về {"status":"AC"} hoặc {"status":"WA"}.
