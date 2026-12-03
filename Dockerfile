FROM gradle:8.14-jdk21
USER root
RUN ! command -v qpdf
WORKDIR /app
COPY . .
RUN gradle --no-daemon installDist
CMD ["sh", "test.sh"]
