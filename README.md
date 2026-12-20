1. run project from main project directory using this command:
     docker compuse up --build

2. To run API tests you have to install newman for automatic postman API tests:
    npm install -g newman

3. After installing open powershell, go to main project directory and run this command:
    newman run postman/TripAdvisor_API.postman_collection.json -e postman/TripAdvisor.postman_environment.json

4. After tests ends you will see table with tests statistics.


