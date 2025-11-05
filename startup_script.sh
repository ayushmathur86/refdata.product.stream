
cd /home/bhaskar/Projects/network-topology/refdata.product.stream
./mvnw clean package


./mvnw clean spring-boot:run -Dspring-boot.run.arguments=--server.port=4001