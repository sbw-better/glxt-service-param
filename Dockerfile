FROM 10.23.114.51:3000/springcloud/java8:latest

MAINTAINER abc@citics.com

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

ADD target/*.jar glxt-service-param.jar

EXPOSE 15008

ENTRYPOINT ["java", "-jar", "/glxt-service-param.jar"]