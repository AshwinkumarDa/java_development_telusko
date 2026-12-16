## Run below commands
### It will clean and compile the code and then create `jar` or `war` files. skipping the Unit Tests
- `mvn clean package -DskipTests`

### turn off docker
- `docker-compose down`
#### to remove all volumes at the time of turn off use below command -`docker-compose down -v`


### Run the application from docker - 
- `docker-compose up --build`

### Open RestClient app and hit below URLs-
- HTTP GET localhost:8080/getStudents
- HTTP POST localhost:8080/addStudent
  -  {
     "name": "Harsh",
     "age": 33
     }