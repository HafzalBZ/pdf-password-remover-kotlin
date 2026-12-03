FROM gradle:8.14-jdk21
USER root
RUN apt-get update && apt-get install -y --no-install-recommends qpdf && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY . .
RUN gradle --no-daemon installDist
CMD ["sh", "test.sh"]
