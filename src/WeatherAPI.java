import jdk.swing.interop.SwingInterOpUtils;

import java.sql.SQLOutput;
import java.util.Scanner;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;





public class WeatherAPI {
    public static void main(String[] args){

        //welcome
        System.out.println("Welcome to the Java Weather API.");

        //declare scanner
        Scanner input = new Scanner(System.in);

        //prompt user and get choice
        System.out.println("Choose a location:");
        System.out.println("1. West Bend, Wisconsin");
        System.out.println("2. Milwaukee, Wisconsin");
        System.out.println("3. Chicago, Illinois");
        System.out.println("Enter your choice: ");

        int choice = input.nextInt();

        //assign val based on choice, assume 1 if invalid
        String locationName;
        double latitude;
        double longitude;
        if (choice == 2) {
            locationName = "Milwaukee, Wisconsin";
            latitude = 43.0389;
            longitude = -87.9065;
        }else if (choice == 3){
            locationName = "Chicago, Illinois";
            latitude = 41.8781;
            longitude = -87.6298;
        }else {
            locationName = "West Bend, Wisconsin";
            latitude = 43.4253;
            longitude = -88.1384;
        }

        //build url, notify user

        String apiUrl = buildWeatherUrl(latitude, longitude);
        System.out.println();
        System.out.println("Location: " +locationName);
        System.out.println("Attempting to connect to API...");
        System.out.println();


        //send api call
        try{

            //raw api response
            String response = getApiResponse(apiUrl);
            System.out.println("Raw: \n"+response);
            System.out.println();
            //print weather sum
            System.out.println();
            System.out.println("Simple weather summary:");

            String time = extractTextValue(response, "time");
            String temperature = extractNumberValue(response, "temperature_2m");
            String windSpeed = extractNumberValue(response, "wind_speed_10m");

            System.out.println("Current Time: "+ time);
            System.out.println("Current Temp: "+ temperature +" deg. F.");
            System.out.println("Current Wind speed: "+ windSpeed + " MPH.");


            System.out.println();
            System.out.println("Weather Data successfully retrieved.");
        }catch (IOException e){
            System.out.println("Network or File Error: "+e.getMessage());

        }catch (InterruptedException e){
            System.out.println("The request was interrupted :(");
            Thread.currentThread().interrupt();
        }catch (Exception e){
            System.out.println("An unexpected error has occured: " +e.getMessage());
        }


    }

    //string method to build api url
    public static String buildWeatherUrl(double latitude, double longitude){
        return "https://api.open-meteo.com/v1/forecast"
                + "?latitude=" + latitude
                + "&longitude=" + longitude
                + "&current=temperature_2m,wind_speed_10m"
                + "&temperature_unit=fahrenheit"
                + "&wind_speed_unit=mph";
    }

    //method to get weather api info
    public static String getApiResponse(String apiUrl) throws IOException, InterruptedException{
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200){
            throw new IOException("API request failed with "+response.statusCode());
        }


        return response.body();

    }

    public static String extractTextValue(String json, String key){
        int currentIndex = json.indexOf("\"current\":{");

        if (currentIndex == -1){
            return "Not Found";
        }

        String searchText = "\"" + key + "\":\"";
        int startIndex = json.indexOf(searchText, currentIndex);

        if (startIndex==-1){
            return "Not Found";
        }

        startIndex += searchText.length();
        int endIndex=json.indexOf("\"", startIndex);

        if (endIndex == -1){
            return "Not Found";
        }

        return json.substring(startIndex, endIndex);
    }

    public static String extractNumberValue(String json, String key){
        int currentIndex = json.indexOf("\"current\":{");

        if (currentIndex == -1){
            return "Not Found";
        }
        String searchText = "\"" + key + "\":";
        //String searchText = "\"" + key + "\":\"";
        int startIndex = json.indexOf(searchText, currentIndex);
        if (startIndex == -1){
            return "Not Found";
        }

        startIndex += searchText.length();

        int endIndex = startIndex;
        while (endIndex < json.length()){
            char currentChar = json.charAt(endIndex);

            if ((currentChar >= '0' && currentChar <= '9')
                    || currentChar == '.'
                    || currentChar == '-'){
                endIndex++;
            }else{
                break;
            }
        }

        //validate numeric
        if (startIndex == endIndex) {
            return "Not Found";
        }

        return json.substring(startIndex, endIndex);
    }

}
