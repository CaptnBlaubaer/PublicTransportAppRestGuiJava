The application is a project that provides information about the public transport system in the MDV region (Mitteldeutscher Verkehrsbund). It uses publicly available data from: https://www.mdv.de/site/uploads/mdv_gtfs.zip.

The application is splitted into two parts:
- a JavaFx GUI that offers user interaction and sends REST Requests
- a Backend application which provides a REST API to communicate with and which is connected to a SQL database (https://github.com/CaptnBlaubaer/PublicTransportAppRestApiSpring)

This one is the JavaFx GUI, where the user can either search for the next stop times for a specific stop or search for the next connections between two stops.

A version of the application without a REST API is https://github.com/CaptnBlaubaer/PublicTransportAppGuiJava.


The public transport data is available as a .zip file and has to be unpacked into the project directory .../src/main/resources/en/apaschold/apabfahrteninfo/data. The data is stored in an SQL database using the following SQL statements to create the database:

CREATE TABLE agencies ( agency_id varchar(6) PRIMARY KEY, agency_name text NOT NULL, agency_url text NOT NULL, agency_timezone text NOT NULL, agency_phone text NOT NULL, agency_language text NOT NULL, agency_fare_url text NOT NULL )

CREATE TABLE calendar_dates ( service_id varchar(6) NOT NULL, date varchar(8) NOT NULL, exception_type int(11) NOT NULL )

CREATE TABLE routes ( route_id varchar(12) PRIMARY KEY, agency_id varchar(6) NOT NULL, route_short_name text NOT NULL, route_long_name text NOT NULL, route_type text NOT NULL )

CREATE TABLE stops ( stop_id varchar(18) PRIMARY KEY, stop_name text NOT NULL, stop_lat text NOT NULL, stop_lon text NOT NULL )

CREATE TABLE stop_times ( trip_id text NOT NULL, arrival_time text NOT NULL, departure_time text NOT NULL, stop_id varchar(18) NOT NULL, stop_sequence int(11) NOT NULL, pick_up_type int(11) NOT NULL, drop_off_type int(11) NOT NULL )

CREATE TABLE transfers ( from_stop_id varchar(18) NOT NULL, to_stop_id text NOT NULL, transfer_type int(11) NOT NULL, min_transfer_time_seconds int(11) NOT NULL )

CREATE TABLE trips ( route_id text NOT NULL, service_id text NOT NULL, trip_id int(11) PRIMARY KEY, trip_head_sign text NOT NULL, trip_short_name text NOT NULL, direction_id text DEFAULT NULL )
