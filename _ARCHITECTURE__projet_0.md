

Assignment:  Mobility Traffic Data API
## A.A 2025/2026
## Davide Guastella
## 1  Introduction
In  this  assignment,  you  will  implement  a  REST  API  that  queries  the  Brussels  Mobility
traffic  service.   Your  application  will  fetch  the  latest  JSON  snapshot  from  the  mobility
endpoint and expose simple data-access operations.
## 2  Project Setup
-  Create a Maven project with group org.example and artifact bxl-traffic-api.
-  Add the following dependencies:
- spring-boot-starter-web
- spring-boot-starter-json
- spring-boot-starter-validation (optional)
-  Suggested package structure: org.example.client, org.example.model,
org.example.service, org.example.controller
## 3  External Data Source
Your API must query the official Brussels Mobility traffic endpoint (code will be provided sepa-
rately on ametice).  The service returns a JSON snapshot containing traffic sensor information,
including:
-  sensor identifier
-  sensor name
-  timestamp of measurement
-  traffic count
Your application must retrieve the latest snapshot and extract relevant fields.
Note:  You may use any Java JSON-parsing library of your choice.
## 1

## 4  Required Features
Your REST API must expose three main queries:
-  Total traffic count across all sensors in the latest snapshot.
-  List of all sensor names present in the dataset.
-  Traffic count for a specific sensor, queried by sensor ID or name.
These operations must be implemented in the service layer and exposed through dedicated
endpoints.
## 5  Service Layer
Create a TrafficService responsible for:
-  Fetching the latest JSON snapshot from the BXL mobility API.
-  Parsing the JSON into internal model classes.
## •  Computing:
–  total traffic count
–  list of sensor names
–  count for a specific sensor
6  Controller Layer and REST Endpoints
Implement a TrafficController with the following endpoints:
- GET /api/traffic/total
Returns the total traffic count across all sensors.
- GET /api/traffic/sensors
Returns the list of sensor names.
- GET /api/traffic/sensor/{id}
Returns the traffic count for a specific sensor.
7  Example JSON Structure
The actual JSON may vary, but a typical entry resembles:
## {
"requestDate": "2026/01/22 07:03:08",
## "data": {
## "STE_TD3": {
## "results": {
## 2

## "1m": {
## "t1": {
## "count": 8,
## "speed": -1,
## "occupancy": 24,
## "start_time": "2025/10/16 14:55",
## "end_time": "2025/10/16 14:56"
## },
## "t2": {
## "count": 8,
## "speed": -1,
## "occupancy": 24,
## "start_time": "2025/10/16 14:55",
## "end_time": "2025/10/16 14:56"
## }
## },
## "5m": {
## "t1": {
## "count": 0,
## "speed": 0,
## "occupancy": 0,
## "start_time": "2025/10/16 13:55",
## "end_time": "2025/10/16 14:00"
## },
## "t2": {
## "count": 0,
## "speed": 0,
## "occupancy": 0,
## "start_time": "2025/10/16 13:50",
## "end_time": "2025/10/16 13:55"
## }
## },
## "15m": {
## "t1": {
## "count": 0,
## "speed": 0,
## "occupancy": 0,
## "start_time": "2025/10/16 13:45",
## "end_time": "2025/10/16 14:00"
## },
## "t2": {
## "count": 0,
## "speed": 0,
## "occupancy": 0,
## "start_time": "2025/10/16 13:30",
## "end_time": "2025/10/16 13:45"
## }
## },
## 3

## "60m": {
## "t1": {
## "count": 0,
## "speed": 0,
## "occupancy": 0,
## "start_time": "2025/10/16 12:00",
## "end_time": "2025/10/16 13:00"
## },
## "t2": {
## "count": 0,
## "speed": 0,
## "occupancy": 0,
## "start_time": "2025/10/16 11:00",
## "end_time": "2025/10/16 12:00"
## }
## }
## }
## },
where STE
TD3 is the name of the sensor, XXXm is the data collection frequency (choose
one). t1 and t2 are lane indications (choose one), count is the number of vehicles detected,
speed is the detected average speed of vehicles.
Your model classes should reflect the fields you need.
## 8  Assignment Steps
-  Set up the Maven project and dependencies.
-  Implement the HTTP client to query the BXL mobility service.
-  Create model classes to represent the JSON structure.
-  Implement TrafficController with the three REST endpoints.
-  Test your API using Postman or curl.
## Deliverables
Each group must submit:
-  The complete Maven project (including src and pom.xml).
-  A short report (MAX 5 pages) describing:
–  the architecture of the application
–  how the external data is fetched and processed
–  implementation choices and encountered difficulties
-  Screenshots or logs showing successful REST calls.
## 4

## 9  Troubleshooting
-  Ensure the mobility endpoint is reachable from your machine.
-  Validate the JSON structure before mapping it to model classes.
-  Use logs to inspect the raw API response if parsing fails.
## 5