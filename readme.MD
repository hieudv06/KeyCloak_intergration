# KeyCloak integration

## Prerequisites

### Install KeyCloak on Docker

`docker pull quay.io/keycloak/keycloak:25.0.0`

Run keyCloak on port 8180

`docker run -d --name keycloak-25.0.0 -p 8180:8080 -e KEYCLOAK_ADMIN=admin -e KEYCLOAK_ADMIN_PASSWORD=admin quay.io/keycloak/keycloak:25.0.0 start-dev`


### Start docker image KeyCloak
docker start keycloak-25.0.0

### setup mongoDB 
docker run -d --name mongodb -p 27017:27017 -e MONGO_INITDB_ROOT_USERNAME=admin -e MONGO_I
NITDB_ROOT_PASSWORD=admin mongo

### join mongoDB
docker exec -it mongodb mongosh -u admin -p admin
#### Creater DB : 
user profile-service
