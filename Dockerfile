FROM openjdk:21-jdk
WORKDIR /PostService
ENV home_path=/micro-postservice

COPY build/libs/micro-postservice-0.0.1.jar /micro-postservice/micro-postservice.jar
COPY build/resources/main/config/ /micro-postservice/config/
COPY build/resources/main/messages /micro-postservice/config/messages/
COPY build/resources/main/log4jdbc.log4j2.properties /micro-postservice/config/log4jdbc.log4j2.properties
COPY libs/ /micro-postservice/libs/

RUN chmod -R 755 /micro-postservice/config/messages/

EXPOSE 8080
#ENTRYPOINT ["java", "-Dhome_path=/micro-postservice", "-Dmessage.properties.path=file:/micro-postservice/config/messages/", "-cp", "/micro-postservice/libs/*:/micro-postservice/", "-jar", "/micro-postservice/micro-postservice.jar"]

#FROM micro-postservice:back
#
#COPY build/libs/micro-postservice-0.0.1.jar /micro-postservice/micro-postservice.jar
#
#RUN if [ -d "/micro-postservice/config/" ]; then \
#      echo "Directory exists, skipping copy..."; \
#    else \
#      echo "Directory does not exist, copying files..."; \
#      cp -r /build/resources/main/config/ /micro-postservice/config/; \
#    fi
#
##COPY build/resources/main/config/ /micro-postservice/config/
#COPY build/resources/main/messages /micro-postservice/config/messages/
#COPY build/resources/main/log4jdbc.log4j2.properties /micro-postservice/config/log4jdbc.log4j2.properties
#COPY libs/ /libs/
#
#RUN chmod -R 755 /micro-postservice/config/messages/
#EXPOSE 8080
