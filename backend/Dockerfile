FROM python:3.12-alpine

WORKDIR /app

COPY backend_server.py run-backend.sh ./

RUN chmod +x /app/run-backend.sh

EXPOSE 8080

CMD ["/app/run-backend.sh"]
