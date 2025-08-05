package de.apaschold.departuresapprestapigui.logic.rest;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import de.apaschold.departuresapprestapigui.model.Route;
import de.apaschold.departuresapprestapigui.model.SingleStop;

import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * <h2>RestRequestManager class</h2>
 * <li>Singleton class to manage REST requests to the server.</li>
 * <li>Handles requests for stop names, single stops, and routes.</li>
 */

public class RestRequestManager {
    //0.constants
    private static final String BASE_URL = "http://localhost:8080/api";
    private static final String ALL_STOP_NAMES_ENDPOINT = BASE_URL + "/stop-names";
    /*
    Singe stop and direct route endpoints contain boolean placeholders for departure/arrival times
    true for departure times, false for arrival times.
    */
    private static final String SINGLE_STOP_ENDPOINT = BASE_URL + "/single-stops/stop-name=%s&time=%s&departure=%b";
    private static final String DIRECT_ROUTE_ENDPOINT = BASE_URL + "/routes/departure-name=%s&arrival-name=%s&time=%s&departure=%b";
    //endregion

    //1.attributes
    private static RestRequestManager instance;
    private Gson gson;
    //endregion

    //2.constructor
    /**
     * <h2>RestRequestManager constructor</h2>
     * Initializes the Gson instance with a custom type adapter for LocalDateTime.
     */

    private RestRequestManager() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeTypeAdapter())
                .create();
    }
    //endregion

    //3. getInstance method
    public static synchronized RestRequestManager getInstance() {
        if (instance == null) {
            instance = new RestRequestManager();
        }
        return instance;
    }
    //endregion

    //4. request methods
    /**
     * <h2>checkServerConnection</h2>
     * Checks if the server is reachable by sending a GET request to the stop names endpoint.
     *
     * @return true if the server is reachable, false otherwise.
     */

    public boolean checkServerConnection() {
        boolean isConnected = false;

        try {
            URL serverUrl = new URI(ALL_STOP_NAMES_ENDPOINT).toURL();
            HttpURLConnection connection = (HttpURLConnection) serverUrl.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(2000);
            connection.connect();

            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                isConnected = true;
            }
        } catch (Exception e) {
            System.err.println("Error connecting to server!");
            e.printStackTrace();
        }

        return isConnected;
    }

    /**
     * <h2>getAllStops</h2>
     * Retrieves all stop names from the server.
     *
     * @return a list of stop names as strings.
     */
    public List<String> getAllStops() {
        List<String> stopNamesFromServer = null;

        try {
            URL stopNamesEndPoint = new URI(ALL_STOP_NAMES_ENDPOINT).toURL();
            HttpURLConnection connection = (HttpURLConnection) stopNamesEndPoint.openConnection();
            connection.setRequestMethod("GET");

            try (InputStreamReader reader = new InputStreamReader(connection.getInputStream())) {
                stopNamesFromServer = this.gson.fromJson(reader, ArrayList.class);
            } catch (Exception e) {
                System.err.println("Error reading response from endpoint: " + ALL_STOP_NAMES_ENDPOINT);
                e.printStackTrace();
            }
        } catch (Exception e) {
            System.err.println("Error connecting to endpoint: " + ALL_STOP_NAMES_ENDPOINT);
            e.printStackTrace();
        }

        return stopNamesFromServer;
    }

    /**
     * <h2>getAllDepartureTimes</h2>
     * Retrieves all departure times for a given stop name and time.
     *
     * @param stopName the name of the stop.
     * @param time     the time for which to retrieve departure times.
     * @return a list of SingleStop objects containing departure times.
     */
    public List<SingleStop> getAllDepartureTimes(String stopName, LocalDateTime time) {

        String finalEndpointUrl = String.format(
                SINGLE_STOP_ENDPOINT,
                stopName.replaceAll(" ", "%20"), // stopName with spaces replaced by %20 for URL encoding
                time.toString(), // time formatted as ISO string
                true); // true for departure times

        return getSingleStops(finalEndpointUrl);
    }

    /**
     * <h2>getAllArrivalTimes</h2>
     * Retrieves all arrival times for a given stop name and time.
     *
     * @param stopName the name of the stop.
     * @param time     the time for which to retrieve arrival times.
     * @return a list of SingleStop objects containing arrival times.
     */
    public List<SingleStop> getAllArrivalTimes(String stopName, LocalDateTime time) {

        String finalEndpointUrl = String.format(
                SINGLE_STOP_ENDPOINT,
                stopName.replaceAll(" ", "%20"), // stopName with spaces replaced by %20 for URL encoding
                time.toString(), // time formatted as ISO string
                false); // false for arrival times

        return getSingleStops(finalEndpointUrl);
    }

    /**
     * <h2>getSingleStops</h2>
     * Retrieves a list of SingleStop objects from the server based on the provided endpoint URL.
     *
     * @param finalEndpointUrl the URL of the endpoint to fetch SingleStop data from.
     * @return a list of SingleStop objects.
     */
    private List<SingleStop> getSingleStops(String finalEndpointUrl) {
        List<SingleStop> singleStopsFromServer = new ArrayList<>();

        try {
            URL stopNamesEndPoint = new URI(finalEndpointUrl).toURL();
            HttpURLConnection connection = (HttpURLConnection) stopNamesEndPoint.openConnection();
            connection.setRequestMethod("GET");

            try (InputStreamReader reader = new InputStreamReader(connection.getInputStream())) {

                //create a TypeToken for List<SingleStop> as Gson needs it to read JsonArray
                Type singleStopListType = new TypeToken<List<SingleStop>>() {}.getType();
                singleStopsFromServer = this.gson.fromJson(reader, singleStopListType);

            } catch (Exception e) {
                System.err.println("Error reading response from endpoint: " + finalEndpointUrl);
                e.printStackTrace();
            }
        } catch (Exception e) {
            System.err.println("Error connecting to endpoint: " + finalEndpointUrl);
            e.printStackTrace();
        }

        System.out.println(singleStopsFromServer);
        return singleStopsFromServer;
    }

    /**
     * <h2>findRoutes</h2>
     * Retrieves routes between two stops based on the specified departure and arrival names, and time.
     *
     * @param departureName the name of the departure stop.
     * @param arrivalName   the name of the arrival stop.
     * @param time          the time for which to find routes.
     * @param isDeparture   true if searching for departure times, false for arrival times.
     * @return a list of Route objects containing the routes found.
     */
    public List<Route> findRoutes(String departureName, String arrivalName, LocalDateTime time,
                                  boolean isDeparture) {
        List<Route> routesFromServer = null;

        String finalEndpointUrl = String.format(
                DIRECT_ROUTE_ENDPOINT,
                departureName.replaceAll(" ", "%20"), // departureName with spaces replaced by %20 for URL encoding
                arrivalName.replaceAll(" ", "%20"), // arrivalName with spaces replaced by %20 for URL encoding
                time.toString(), // time formatted as ISO string
                isDeparture); // true for departure, false for arrival

        try {
            URL stopNamesEndPoint = new URI(finalEndpointUrl).toURL();
            HttpURLConnection connection = (HttpURLConnection) stopNamesEndPoint.openConnection();
            connection.setRequestMethod("GET");

            try (InputStreamReader reader = new InputStreamReader(connection.getInputStream())) {

                //create a TypeToken for List<SingleStop> as Gson needs it to read JsonArray
                Type routeListType = new TypeToken<List<Route>>() {}.getType();
                routesFromServer = this.gson.fromJson(reader, routeListType);
            } catch (Exception e) {
                System.err.println("Error reading response from endpoint: " + finalEndpointUrl);
                e.printStackTrace();
            }
        } catch (Exception e) {
            System.err.println("Error connecting to endpoint: " + finalEndpointUrl);
            e.printStackTrace();
        }

        return routesFromServer;
    }
}
