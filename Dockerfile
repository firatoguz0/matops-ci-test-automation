# Paket burada derlenmez: pipeline'ın Build aşamasında üretilen ve testlerden geçen jar kullanılır.
# Aynı klasörde matops.jar bulunmalıdır.
FROM eclipse-temurin:21-jre

RUN useradd --system matops
WORKDIR /app
COPY matops.jar .
USER matops

# Uygulama varsayılan olarak yalnız localhost'u dinler. Kutunun dışından erişilmesi için açılır.
ENV SERVER_ADDRESS=0.0.0.0
# Site HTTPS'tir ama istek uygulamaya vekil sunucudan HTTP olarak gelir. Bu ayar asıl adresi tanıtır,
# yoksa Spring canlı yayın bağlantısını başka siteden gelmiş sanıp reddeder.
ENV SERVER_FORWARD_HEADERS_STRATEGY=framework

# Barındırma servisi portu PORT ile bildirir. exec, durdurma sinyalinin Java'ya ulaşmasını sağlar.
CMD ["sh", "-c", "exec java -XX:MaxRAMPercentage=50 -jar matops.jar --server.port=${PORT:-8080}"]
