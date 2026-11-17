import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class RandomHexPrinter {
    public static void main(String[] args) {
        // Random.org API URL: 16 random bytes returned as hexadecimal
        String apiUrl = args.length > 0 ? args[0]
                : "https://www.random.org/cgi-bin/randbyte?nbytes=16&format=h";
        // Lab 08: optional test endpoint; without an argument use RANDOM.ORG.

        try {
            URL url = new URL(apiUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            // Lab 08: prevent an offline network from hanging indefinitely.
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(120000);

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Read the response from the API
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    // Print each line to stdout (the response is in hex format)
                    System.out.println(inputLine);
                }
                in.close();
            } else {
                System.err.println("GET request failed with response code: " + responseCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

