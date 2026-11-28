# Imagen del servidor web: Ubuntu 24.04 + Apache + PHP (GA10-AA5)
FROM ubuntu:24.04
ENV DEBIAN_FRONTEND=noninteractive TZ=America/Bogota
RUN apt-get update \
 && apt-get install -y --no-install-recommends apache2 php libapache2-mod-php php-mysql curl tzdata \
 && rm -rf /var/lib/apt/lists/*
COPY comun/index.html comun/estado.php /var/www/html/
RUN rm -f /var/www/html/index.debian.html \
 && echo "ServerName plexplay-web" >> /etc/apache2/apache2.conf \
 && echo "PassEnv DB_HOST" >> /etc/apache2/apache2.conf
EXPOSE 80
HEALTHCHECK --interval=10s --timeout=3s CMD curl -fs http://localhost/ || exit 1
CMD ["apache2ctl", "-D", "FOREGROUND"]
